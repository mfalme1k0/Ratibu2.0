package com.ratibu.worker.application;

import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;
import com.ratibu.common.exception.NotFoundException;
import com.ratibu.shop.domain.Shop;
import com.ratibu.shop.domain.ShopRepository;
import com.ratibu.worker.domain.Worker;
import com.ratibu.worker.domain.WorkerRepository;
import com.ratibu.worker.domain.WorkerShopAssignment;
import com.ratibu.worker.domain.WorkerShopAssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Assigns a Worker to a Shop within the same Business (ADR-004 §8, ADR-013 §8.6).
 *
 * <p>Cross-aggregate invariants live here, not in the aggregates: Worker
 * and Shop must exist, belong to the same Business, and both be active.
 * Idempotent — re-assigning the same (worker, shop) pair returns the
 * existing assignment with {@code alreadyExisted = true}, mirroring
 * {@code CreateBookingService}'s idempotency contract.
 */
@Service
public class AssignWorkerToShopService {

    private final WorkerRepository workerRepository;
    private final ShopRepository shopRepository;
    private final WorkerShopAssignmentRepository assignmentRepository;

    public AssignWorkerToShopService(
            WorkerRepository workerRepository,
            ShopRepository shopRepository,
            WorkerShopAssignmentRepository assignmentRepository) {
        this.workerRepository = workerRepository;
        this.shopRepository = shopRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional
    public AssignWorkerToShopResult execute(AssignWorkerToShopCommand command) {
        StableId businessId = StableId.fromString(command.businessId());
        StableId workerId = StableId.fromString(command.workerId());
        StableId shopId = StableId.fromString(command.shopId());

        Worker worker = workerRepository.findById(workerId)
                .orElseThrow(() -> new NotFoundException(
                        "Worker not found: " + command.workerId()));
        if (!worker.getBusinessId().equals(businessId)) {
            throw new InvariantViolationException("Worker does not belong to the business");
        }
        if (!worker.isActive()) {
            throw new InvariantViolationException("Cannot assign an inactive worker");
        }

        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException(
                        "Shop not found: " + command.shopId()));
        if (!shop.getBusinessId().equals(businessId)) {
            throw new InvariantViolationException("Shop does not belong to the business");
        }
        if (!shop.isActive()) {
            throw new InvariantViolationException("Cannot assign a worker to a closed shop");
        }

        Optional<WorkerShopAssignment> existing =
                assignmentRepository.findByWorkerIdAndShopId(workerId, shopId);
        if (existing.isPresent()) {
            return toResult(existing.get(), true);
        }

        WorkerShopAssignment saved =
                assignmentRepository.save(WorkerShopAssignment.create(workerId, shopId));
        saved.pullDomainEvents();
        return toResult(saved, false);
    }

    private static AssignWorkerToShopResult toResult(
            WorkerShopAssignment assignment, boolean alreadyExisted) {
        return new AssignWorkerToShopResult(
                assignment.getId().toString(),
                assignment.getWorkerId().toString(),
                assignment.getShopId().toString(),
                assignment.getAssignedAt(),
                alreadyExisted);
    }
}
