package com.tripledger.shared.application;

import com.tripledger.shared.error.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
public class CurrencyPolicy {
    public String requireInr(String currency) {
        String code = currency == null || currency.isBlank() ? "INR" : currency.toUpperCase(Locale.ROOT);
        if (!"INR".equals(code)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only INR claims are enabled until an exchange-rate source is configured.");
        }
        return code;
    }
}
