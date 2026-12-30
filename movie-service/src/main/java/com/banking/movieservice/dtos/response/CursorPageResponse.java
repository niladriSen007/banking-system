package com.banking.movieservice.dtos.response;

import java.util.List;

public record CursorPageResponse<T>(
        List<T> items,
        String nextCursor,
        boolean hasNext,
        int limit
) {
}
