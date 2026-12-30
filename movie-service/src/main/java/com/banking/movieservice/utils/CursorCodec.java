package com.banking.movieservice.utils;

import com.banking.movieservice.dtos.requests.MovieCursor;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.Base64;

@Component
@RequiredArgsConstructor
public class CursorCodec {
    private final ObjectMapper objectMapper;

    public String encode(MovieCursor cursor) {
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(cursor);
            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(bytes);
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Unable to encode cursor", ex
            );
        }
    }

    public MovieCursor decode(String encodedCursor) {
        try {
            byte[] bytes = Base64.getUrlDecoder()
                    .decode(encodedCursor);

            MovieCursor cursor =
                    objectMapper.readValue(
                            bytes,
                            MovieCursor.class
                    );

            if (cursor.createdAt() == null ||
                    cursor.id() == null ||
                    cursor.id() <= 0) {
                throw new IllegalArgumentException("Invalid cursor");
            }

            return cursor;

        } catch (Exception ex) {
            throw new IllegalArgumentException(
                    "Invalid pagination cursor"
            );
        }
    }
}
