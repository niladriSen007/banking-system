package com.banking.seatservice.service.impl;

import com.banking.seatservice.dto.requests.SeatRequest;
import com.banking.seatservice.dto.responses.SeatResponse;
import com.banking.seatservice.entity.SeatStatus;
import com.banking.seatservice.entity.Seats;
import com.banking.seatservice.event.SeatChangedEvent;
import com.banking.seatservice.exceptions.NoSeatsAvailableForThisShowException;
import com.banking.seatservice.exceptions.SeatAlreadyBookedException;
import com.banking.seatservice.exceptions.SeatAlreadyLockedBySomeOtherUserException;
import com.banking.seatservice.exceptions.SeatLockTimeExpiredException;
import com.banking.seatservice.repository.ISeatRepository;
import com.banking.seatservice.service.ISeatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.ApiException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeatServiceImpl implements ISeatService {

    private final ISeatRepository seatRepository;
    private final SeatLockServiceImpl seatLockService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<SeatResponse> getShowSeats(String showId) {
        List<Seats> seatDescription = seatRepository.findByShowIdOrderByIdAsc(showId);
        if (seatDescription.isEmpty()) {
            throw new NoSeatsAvailableForThisShowException("No Seats available for this show : " + showId);
        }
        List<String> seatKeyLists = seatDescription.stream().map(seat -> seatLockService.generateKey(showId, seat.getSeatNumber())).toList();
        List<String> ownersList = seatLockService.getOwnersList(seatKeyLists);

        List<SeatResponse> seatResponses = new ArrayList<>();
        for (int i = 0; i < seatKeyLists.size(); i++) {
            Seats seat = seatDescription.get(i);
            SeatStatus seatStatus = seat.getStatus() == SeatStatus.BOOKED ? SeatStatus.BOOKED :
                    (ownersList != null && ownersList.get(i) != null ? SeatStatus.LOCKED : SeatStatus.AVAILABLE);
            seatResponses.add(new SeatResponse(seat.getSeatNumber(), seatStatus));
        }
        return seatResponses;
    }

    @Override
    public Void holdSeats(SeatRequest seatRequest) {
        validateSeatNumbers(seatRequest);
        List<Seats> seatDetails = seatRepository.findByShowIdAndSeatNumbers(seatRequest.getShowId(), seatRequest.getSeatNumbers());
        if (seatDetails.size() != seatRequest.getSeatNumbers().size()) {
            throw new ApiException("Invalid seat numbers");
        }

        // Check the seats we fetched are already BOOKED or not
        // TODO: locked SEAT STATUS CHECK IS PENDING
        List<Seats> bookedSeats = seatDetails.stream().filter(seat -> seat.getStatus() == SeatStatus.BOOKED).toList();
        if (!bookedSeats.isEmpty()) {
            throw new SeatAlreadyBookedException
                    ("The seat/seats " + bookedSeats.stream().map(Seats::getId).toList().toString() + "you are trying to book has already been booked");
        }

        List<String> seatsToBeLockedForCurrentUser = new ArrayList<>();
        for (String seatNumber : seatRequest.getSeatNumbers()) {
            boolean isSeatLocked = seatLockService.tryToLockSeat(seatRequest.getShowId(), seatNumber, seatRequest.getUserId());
            if (isSeatLocked) {
                seatsToBeLockedForCurrentUser.add(seatNumber);
            } else {
                // We need to UNLOCK/RELEASE the HOLD for all the other seats for which we have HELD/LOCKED for the current user
                seatsToBeLockedForCurrentUser.forEach(seat -> seatLockService.tryReleaseSeatLockFromSeat(seatRequest.getShowId(),seatNumber, seatRequest.getUserId()));
                throw new SeatAlreadyLockedBySomeOtherUserException("Seat " + seatNumber + " is already been LOCKED by some other user");
            }
        }
        log.info("LOCKED seats {} for user {} for show{}", seatsToBeLockedForCurrentUser, seatRequest.getUserId(), seatRequest.getShowId());
        seatsToBeLockedForCurrentUser.forEach(seat -> eventPublisher.publishEvent(new SeatChangedEvent(seatRequest.getShowId().toString(), seat, SeatStatus.LOCKED)));
        return null;
    }

    @Override
    public Void confirmSeats(SeatRequest seatRequest) {
        validateSeatNumbers(seatRequest);

        for (String seatNumber : seatRequest.getSeatNumbers()) {
            if (seatLockService.isActualSeatOwner(seatRequest.getShowId(), seatNumber, seatRequest.getUserId())) {
                throw new SeatLockTimeExpiredException("Seat released from your bucket as the TTL expired");
            }

        }

        List<Seats> seatDetails = seatRepository.findByShowIdAndSeatNumbers(seatRequest.getShowId(), seatRequest.getSeatNumbers());
        if (seatDetails.size() != seatRequest.getSeatNumbers().size()) {
            throw new ApiException("Invalid seat numbers");
        }

        for (Seats seat : seatDetails) {
            if (seat.getStatus() == SeatStatus.BOOKED) {
                throw new SeatAlreadyBookedException("The seat " + seat + "you are trying to book has already been booked");
            }

            seat.setStatus(SeatStatus.BOOKED);
            seat.setBookedBy(seatRequest.getUserId());
        }
        seatRepository.saveAllAndFlush(seatDetails);

        seatRequest.getSeatNumbers().forEach(seat -> eventPublisher.publishEvent(new SeatChangedEvent(seatRequest.getShowId().toString(), seat, SeatStatus.BOOKED)));

        // Release REDIS Lock
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                seatRequest.getSeatNumbers().forEach(seatNumber -> {
                    try {
                        seatLockService.tryReleaseSeatLockFromSeat(seatRequest.getShowId(), seatNumber, seatRequest.getUserId());
                    } catch (Exception e) {
                        log.error("Unable to release lock after booking commit");
                    }
                });
            }
        });
        log.info("BOOKED seats {} for user {} for show{}", seatRequest.getUserId(), seatRequest.getUserId(), seatRequest.getShowId());
        return null;
    }

    @Override
    public Void releaseSeats(SeatRequest seatRequest) {
        validateSeatNumbers(seatRequest);

        for (String seatNumber : seatRequest.getSeatNumbers()) {
            if (seatLockService.isActualSeatOwner(seatRequest.getShowId(), seatNumber, seatRequest.getUserId())) {
                throw new SeatLockTimeExpiredException("Seat released from your bucket as the TTL expired");
            }

        }

        List<Seats> seatDetails = seatRepository.findByShowIdAndSeatNumbers(seatRequest.getShowId(), seatRequest.getSeatNumbers());
        if (seatDetails.size() != seatRequest.getSeatNumbers().size()) {
            throw new ApiException("Invalid seat numbers");
        }

        for (Seats seat : seatDetails) {
            if (seat.getStatus() == SeatStatus.BOOKED) {
                log.warn("Seat Already BOOKED, so RELEASE cannot be possible");
                continue;
            }
            boolean releaseSeat = seatLockService.tryReleaseSeatLockFromSeat(seatRequest.getShowId(), seat.getSeatNumber(), seatRequest.getUserId());
            if (releaseSeat) {
                eventPublisher.publishEvent(new SeatChangedEvent(seatRequest.getShowId().toString(), seat.getSeatNumber(), SeatStatus.AVAILABLE));
            }
        }
        log.info("Released seats {} for Show Id {}", seatRequest.getSeatNumbers(), seatRequest.getShowId());

        return null;
    }


    private void validateSeatNumbers(SeatRequest seatRequest) {
        HashSet<String> uniqueSeatNumbers = new HashSet<>(seatRequest.getSeatNumbers());
        if (uniqueSeatNumbers.size() != seatRequest.getSeatNumbers().size()) {
            throw new ApiException("Seat numbers must be unique");
        }
    }
}
