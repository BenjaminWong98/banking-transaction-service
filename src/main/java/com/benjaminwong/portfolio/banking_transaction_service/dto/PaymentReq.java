package com.benjaminwong.portfolio.banking_transaction_service.dto;

import java.math.BigDecimal;

public record PaymentReq(String userId, BigDecimal amount) {
}
