package com.banking.seatservice.websocket;

import com.banking.seatservice.event.SeatChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.Serializable;
import java.net.URI;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class SeatWebSocketHandler extends TextWebSocketHandler {

    private final Map<String, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        // Logic to handle after connection is established
        String showId = extractShowIdFromSession(session);
        if (showId != null) {
            sessions.computeIfAbsent(showId, k -> ConcurrentHashMap.newKeySet()).add(session);
            log.info("WebSocket connection established for showId: {}", showId);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onSeatStatusChanged(SeatChangedEvent event) {
        String showId = event.getShowId();
        Set<WebSocketSession> webSocketSessionsForTheShow = sessions.get(showId);
        if (webSocketSessionsForTheShow == null || webSocketSessionsForTheShow.isEmpty()) {
            return;
        }
        try {
            Map<String, Object> eventType = Map.of(
                    "eventType", "SEAT_UPDATE",
                    "showId", event.getShowId(),
                    "seatNumber", event.getSeatNumber(),
                    "seatStatus", event.getStatus()
            );

            // Serialize the events
            String json = objectMapper.writeValueAsString(eventType);
            TextMessage textMessage = new TextMessage(json);

            for (WebSocketSession webSocketSession : webSocketSessionsForTheShow) {
                if (webSocketSession.isOpen()) {
                    try {
                        webSocketSession.sendMessage(textMessage);
                    } catch (Exception e) {
                        log.error("Failed to publish message through websocket connection");
                    }
                }
            }

            log.info("Broadcast seat update successful for showId: {} for seat id: {} is {}", showId, event.getSeatNumber(), event.getStatus());
        } catch (Exception e) {
            log.error("Failed to broadcast message through websocket connection");
        }
    }


    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String showId = extractShowIdFromSession(session);
        if (showId != null) {
            Set<WebSocketSession> webSocketSessions = sessions.get(showId);
            if (webSocketSessions != null && !webSocketSessions.isEmpty()) {
                webSocketSessions.remove(session);
                if (webSocketSessions.isEmpty()) {
                    sessions.remove(showId);
                }
            }
        }
        log.info("WebSocket connection closed for showId: {}", showId);
    }

    private String extractShowIdFromSession(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null) return null;

        String path = uri.getPath();
        // /ws/seats/{showId}
        String[] splitPaths = path.split("/");
        return splitPaths.length >= 4 ? splitPaths[3] : null;

    }
}
