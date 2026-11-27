package com.tripledger.travel.api;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TripRequest(
        @NotBlank @Size(max = 100) String origin,
        @NotBlank @Size(max = 100) String destination,
        @NotBlank @Size(max = 500) String purpose,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull @DecimalMin("1.00") @Digits(integer = 10, fraction = 2) BigDecimal budget,
        @Pattern(regexp = "[A-Z]{3}") String currency
) {}
