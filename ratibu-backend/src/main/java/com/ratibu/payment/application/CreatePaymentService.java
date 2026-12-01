package com.ratibu.payment.application;

import com.ratibu.booking.domain.Booking;
import com.ratibu.booking.domain.BookingRepository;
import com.ratibu.catalog.domain.CatalogService;
import com.ratibu.catalog.domain.CatalogServiceRepository;
import com.ratibu.client.domain.Client;
import com.ratibu.client.domain.ClientRepository;
import com.ratibu.common.domain.Money;
import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;
import com.ratibu.common.exception.NotFoundException;
import com.ratibu.payment.domain.Payment;
import com.ratibu.payment.domain.PaymentMethod;
import com.ratibu.payment.domain.PaymentRepository;
import com.ratibu.shop.domain.Shop;
import com.ratibu.shop.domain.ShopRepository;
import com.ratibu.worker.domain.Worker;
import com.ratibu.worker.domain.WorkerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Records money received (ADR-006 §5, ADR-011 §5–§13, ADR-013 §3).
 *
 * <p>Validates shop/optional booking/client/worker/service consistency.
 * Overpayment against a linked booking is recorded explicitly on the Payment;
 * it never creates client credit or silently adjusts the booking.
 */
@Service
public class CreatePaymentService {

    private final PaymentRepository paymentRepository;
    private final ShopRepository shopRepository;
    private final BookingRepository bookingRepository;
    private final ClientRepository clientRepository;
    private final WorkerRepository workerRepository;
    private final CatalogServiceRepository catalogServiceRepository;

    public CreatePaymentService(
            PaymentRepository paymentRepository,
            ShopRepository shopRepository,
            BookingRepository bookingRepository,
            ClientRepository clientRepository,
            WorkerRepository workerRepository,
            CatalogServiceRepository catalogServiceRepository) {
        this.paymentRepository = paymentRepository;
        this.shopRepository = shopRepository;
        this.bookingRepository = bookingRepository;
        this.clientRepository = clientRepository;
        this.workerRepository = workerRepository;
        this.catalogServiceRepository = catalogServiceRepository;
    }

    @Transactional
    public CreatePaymentResult execute(CreatePaymentCommand command) {
        if (command.amount() == null) {
            throw new InvariantViolationException("amount is required");
        }
        if (command.method() == null || command.method().isBlank()) {
            throw new InvariantViolationException("method is required");
        }
        if (command.receivedAt() == null) {
            throw new InvariantViolationException("receivedAt is required");
        }

        StableId shopId = StableId.fromString(command.shopId());
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Shop not found: " + command.shopId()));
        if (!shop.isActive()) {
            throw new InvariantViolationException("Cannot record payment at a closed shop");
        }

        PaymentMethod method = parseMethod(command.method());
        Money amount = Money.of(command.amount());

        Optional<StableId> clientPaymentId = command.paymentId().map(StableId::fromString);
        if (clientPaymentId.isPresent()) {
            Optional<Payment> existing = paymentRepository.findById(clientPaymentId.get());
            if (existing.isPresent()) {
                return toResult(existing.get(), true);
            }
        }

        StableId bookingId = resolveOptionalId(command.bookingId());
        Booking booking = null;
        if (bookingId != null) {
            booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() -> new NotFoundException(
                            "Booking not found: " + command.bookingId().orElse("")));
            if (!booking.getShopId().equals(shopId)) {
                throw new InvariantViolationException("Booking does not belong to the given shop");
            }
        }

        StableId clientId = resolveOptionalId(command.clientId());
        if (clientId != null) {
            Client client = clientRepository.findById(clientId)
                    .orElseThrow(() -> new NotFoundException(
                            "Client not found: " + command.clientId().orElse("")));
            if (!client.getBusinessId().equals(shop.getBusinessId())) {
                throw new InvariantViolationException("Client does not belong to the shop's business");
            }
        }

        StableId workerId = resolveOptionalId(command.workerId());
        if (workerId != null) {
            Worker worker = workerRepository.findById(workerId)
                    .orElseThrow(() -> new NotFoundException(
                            "Worker not found: " + command.workerId().orElse("")));
            if (!worker.getBusinessId().equals(shop.getBusinessId())) {
                throw new InvariantViolationException("Worker does not belong to the shop's business");
            }
        }

        StableId serviceId = resolveOptionalId(command.serviceId());
        if (serviceId != null) {
            CatalogService catalogService = catalogServiceRepository.findById(serviceId)
                    .orElseThrow(() -> new NotFoundException(
                            "Service not found: " + command.serviceId().orElse("")));
            if (!catalogService.getBusinessId().equals(shop.getBusinessId())) {
                throw new InvariantViolationException("Service does not belong to the shop's business");
            }
        }

        Money overpayment = computeOverpayment(booking, bookingId, amount);

        Instant createdAt = Instant.now();
        StableId paymentId = clientPaymentId.orElseGet(StableId::generate);
        String note = command.note().orElse(null);

        Payment payment = Payment.create(
                paymentId, shopId, bookingId, clientId, workerId, serviceId,
                amount, overpayment, method, command.receivedAt(), note, createdAt);

        Payment saved = paymentRepository.save(payment);
        return toResult(saved, false);
    }

    private Money computeOverpayment(Booking booking, StableId bookingId, Money thisAmount) {
        if (booking == null || bookingId == null) {
            return Money.zero();
        }
        Money amountDue = booking.amountDue();
        List<Payment> prior = paymentRepository.findByBookingId(bookingId);
        Money alreadyPaid = prior.stream()
                .map(Payment::getAmount)
                .reduce(Money.zero(), Money::add);
        Money totalAfter = alreadyPaid.add(thisAmount);
        if (totalAfter.isGreaterThan(amountDue)) {
            Money excess = totalAfter.subtract(amountDue);
            Money priorExcess = alreadyPaid.isGreaterThan(amountDue)
                    ? alreadyPaid.subtract(amountDue)
                    : Money.zero();
            Money attributable = excess.subtract(priorExcess);
            return attributable.isGreaterThan(thisAmount) ? thisAmount : attributable;
        }
        return Money.zero();
    }

    private static PaymentMethod parseMethod(String raw) {
        try {
            return PaymentMethod.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvariantViolationException(
                    "method must be one of: CASH, MOBILE_MONEY, CARD");
        }
    }

    private static StableId resolveOptionalId(Optional<String> raw) {
        if (raw.isEmpty() || raw.get().isBlank()) {
            return null;
        }
        return StableId.fromString(raw.get());
    }

    private static CreatePaymentResult toResult(Payment payment, boolean alreadyExisted) {
        return new CreatePaymentResult(
                payment.getId().toString(),
                payment.getShopId().toString(),
                payment.getBookingId().map(Object::toString).orElse(null),
                payment.getClientId().map(Object::toString).orElse(null),
                payment.getWorkerId().map(Object::toString).orElse(null),
                payment.getServiceId().map(Object::toString).orElse(null),
                payment.getAmount().asBigDecimal(),
                payment.getOverpaymentAmount().asBigDecimal(),
                payment.getMethod().name(),
                payment.affectsPhysicalCash(),
                payment.getReceivedAt(),
                payment.getNote().orElse(null),
                payment.getCreatedAt(),
                alreadyExisted);
    }
}
