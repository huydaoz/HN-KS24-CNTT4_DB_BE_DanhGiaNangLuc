package vn.rikkei.cinemabox.customer;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String memberLevel,
        LocalDateTime createdAt
) {}