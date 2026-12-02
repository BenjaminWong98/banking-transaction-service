package com.benjaminwong.portfolio.banking_transaction_service.dto;

import java.util.List;

public record PaymentBatchReq(List<String> userIds) {
}
