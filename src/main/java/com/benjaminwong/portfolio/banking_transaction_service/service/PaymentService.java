package com.benjaminwong.portfolio.banking_transaction_service.service;

import com.benjaminwong.portfolio.banking_transaction_service.constant.StatusEnum;
import com.benjaminwong.portfolio.banking_transaction_service.dto.PaymentBatchResp;
import com.benjaminwong.portfolio.banking_transaction_service.dto.PaymentReq;
import com.benjaminwong.portfolio.banking_transaction_service.dto.PaymentResp;
import com.benjaminwong.portfolio.banking_transaction_service.repository.PaymentRepository;
import com.benjaminwong.portfolio.entity.PaymentEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;

    public Mono<PaymentResp> processPayment(PaymentReq request) {

        log.info("Processing payment for userId={}, amount={}", request.userId(), request.amount());

        PaymentEntity entity = new PaymentEntity();
        entity.setTransactionId(UUID.randomUUID().toString());
        entity.setUserId(request.userId());
        entity.setAmount(request.amount());
        entity.setCreatedAt(LocalDateTime.now());

        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            entity.setStatus(StatusEnum.FAIL.name());
        } else {
            entity.setStatus(StatusEnum.SUCCESS.name());
        }

        return repository.save(entity)
                .map(saved -> {
                    log.info("Payment saved successfully transactionId={}", saved.getTransactionId());

                    return new PaymentResp(
                            saved.getTransactionId(),
                            saved.getStatus()
                    );
                });
    }

    public Mono<List<PaymentBatchResp>> getPaymentsByUsers(List<String> userIds) {

        log.info("Fetching payments for userIds={}", userIds);

        return repository.findByUserIdIn(userIds)
                .collectList()
                .map(payments -> {

                    Map<String, List<PaymentResp>> grouped =
                            payments.stream()
                                    .collect(Collectors.groupingBy(
                                            Payment::getUserId,
                                            Collectors.mapping(
                                                    p -> new PaymentResp(
                                                            p.getTransactionId(),
                                                            p.getStatus()
                                                    ),
                                                    Collectors.toList()
                                            )
                                    ));

                    log.info("Grouped payments for {} users", grouped.size());

                    return userIds.stream()
                            .map(userId -> new PaymentBatchResp(
                                    userId,
                                    grouped.getOrDefault(userId, List.of())
                            ))
                            .toList();
                });
    }
}
