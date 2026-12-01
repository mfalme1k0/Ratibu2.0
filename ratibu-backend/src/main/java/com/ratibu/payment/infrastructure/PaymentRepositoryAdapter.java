package com.ratibu.payment.infrastructure;

import com.ratibu.common.domain.StableId;
import com.ratibu.payment.domain.Payment;
import com.ratibu.payment.domain.PaymentRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class PaymentRepositoryAdapter implements PaymentRepository {

    private final SpringDataPaymentRepository springData;

    public PaymentRepositoryAdapter(SpringDataPaymentRepository springData) {
        this.springData = springData;
    }

    @Override
    public Payment save(Payment payment) {
        Optional<PaymentJpaEntity> existing = springData.findById(payment.getId().asUuid());
        PaymentJpaEntity entity;
        if (existing.isPresent()) {
            entity = existing.get();
        } else {
            entity = PaymentMapper.toEntity(payment);
        }
        return PaymentMapper.toDomain(springData.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> findById(StableId id) {
        return springData.findById(id.asUuid()).map(PaymentMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> findByShopId(StableId shopId) {
        return springData.findByShopId(shopId.asUuid()).stream()
                .map(PaymentMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> findByBookingId(StableId bookingId) {
        return springData.findByBookingId(bookingId.asUuid()).stream()
                .map(PaymentMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(StableId id) {
        return springData.existsById(id.asUuid());
    }
}
