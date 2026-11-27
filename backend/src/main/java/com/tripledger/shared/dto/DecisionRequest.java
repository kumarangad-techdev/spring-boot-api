package com.tripledger.shared.dto;

import jakarta.validation.constraints.Size;

public record DecisionRequest(@Size(max = 500) String note) {}
