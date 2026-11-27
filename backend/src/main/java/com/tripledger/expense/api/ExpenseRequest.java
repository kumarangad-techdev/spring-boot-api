package com.tripledger.expense.api;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseRequest(
        Long tripId,
        @NotBlank @Size(max = 40) String category,
        @NotBlank @Size(max = 120) String merchant,
        @NotBlank @Size(max = 500) String description,
        @NotNull LocalDate expenseDate,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @Pattern(regexp = "[A-Z]{3}") String currency,
        @Size(max = 1000) String receiptUrl
) {}
