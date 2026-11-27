package com.tripledger.expense.application;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class ExpensePolicyService {
    private static final Map<String, BigDecimal> LIMITS = Map.of(
            "lodging", new BigDecimal("25000"),
            "airfare", new BigDecimal("40000"),
            "meals", new BigDecimal("2500"),
            "local transport", new BigDecimal("5000"),
            "ground transport", new BigDecimal("5000"),
            "other", new BigDecimal("10000")
    );

    public BigDecimal limitFor(String category) {
        return LIMITS.getOrDefault(category.trim().toLowerCase(), LIMITS.get("other"));
    }

    public List<Map<String, Object>> policies() {
        return LIMITS.entrySet().stream().map(entry -> Map.<String, Object>of(
                "category", entry.getKey(), "limit", entry.getValue(), "currency", "INR",
                "rule", "Manager approval required above this amount per expense."
        )).toList();
    }
}
