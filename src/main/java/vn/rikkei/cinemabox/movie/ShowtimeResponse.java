package vn.rikkei.cinemabox.movie;

import java.time.LocalDateTime;

public record ShowtimeResponse(
        Long id,
        String roomName,
        LocalDateTime startTime,
        Long price,
        Integer availableSeats
){}


