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

        var status = request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0
                ? StatusEnum.FAIL : StatusEnum.SUCCESS;
        var entity = new PaymentEntity(null, UUID.randomUUID().toString(), request.userId(), request.amount(),
                status.name(), LocalDateTime.now());

        return repository.save(entity)
                .map(saved -> {
                    log.info("Payment saved successfully transactionId={}", saved.transactionId());

                    return new PaymentResp(
                            saved.transactionId(),
                            saved.status()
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
                                            PaymentEntity::userId,
                                            Collectors.mapping(
                                                    p -> new PaymentResp(
                                                            p.transactionId(),
                                                            p.status()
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
