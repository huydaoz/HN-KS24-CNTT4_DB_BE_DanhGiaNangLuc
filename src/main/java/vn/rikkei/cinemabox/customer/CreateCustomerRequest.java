package vn.rikkei.cinemabox.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
        @NotBlank(message = "fullName không được để trống")
        @Size(max = 100, message = "fullName không được vượt quá 100 ký tự")
        String fullName,

        @NotBlank(message = "email không được để trống")
        @Size(max = 150, message = "email không được vượt quá 150 ký tự")
        @Email(message = "email không đúng định dạng")
        String email,

        @Pattern(regexp = "^(03|05|07|08|09)\\d{8}$", message = "phone không hợp lệ")
        String phone,

        @Pattern(regexp = "^(STANDARD|GOLD)$", message = "memberLevel phải là STANDARD hoặc GOLD")
        String memberLevel
) {}
