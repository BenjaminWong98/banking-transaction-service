package com.benjaminwong.portfolio.banking_transaction_service.repository;

import com.benjaminwong.portfolio.entity.PaymentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.List;

public interface PaymentRepository extends ReactiveCrudRepository<PaymentEntity, Long> {

    Flux<PaymentEntity> findByUserIdIn(List<String> userIds);

}
