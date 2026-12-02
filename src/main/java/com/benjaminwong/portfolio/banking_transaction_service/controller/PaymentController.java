package com.benjaminwong.portfolio.banking_transaction_service.controller;

import com.benjaminwong.portfolio.banking_transaction_service.dto.PaymentBatchReq;
import com.benjaminwong.portfolio.banking_transaction_service.dto.PaymentBatchResp;
import com.benjaminwong.portfolio.banking_transaction_service.dto.PaymentReq;
import com.benjaminwong.portfolio.banking_transaction_service.dto.PaymentResp;
import com.benjaminwong.portfolio.banking_transaction_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @PostMapping
    public Mono<PaymentResp> pay(@RequestBody PaymentReq request) {
        return service.processPayment(request);
    }

    @PostMapping("by-users")
    public Mono<List<PaymentBatchResp>> getByUsers(
            @RequestBody PaymentBatchReq request) {

        return service.getPaymentsByUsers(request.userIds());
    }
}
