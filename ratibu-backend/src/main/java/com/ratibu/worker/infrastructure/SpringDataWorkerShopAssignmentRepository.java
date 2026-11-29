package com.ratibu.worker.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface SpringDataWorkerShopAssignmentRepository
        extends JpaRepository<WorkerShopAssignmentJpaEntity, UUID> {

    Optional<WorkerShopAssignmentJpaEntity> findByWorkerIdAndShopId(UUID workerId, UUID shopId);
    List<WorkerShopAssignmentJpaEntity> findByWorkerId(UUID workerId);
    List<WorkerShopAssignmentJpaEntity> findByShopId(UUID shopId);
}
