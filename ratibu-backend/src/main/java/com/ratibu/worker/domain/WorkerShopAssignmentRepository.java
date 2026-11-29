package com.ratibu.worker.domain;

import com.ratibu.common.domain.StableId;

import java.util.List;
import java.util.Optional;

public interface WorkerShopAssignmentRepository {

    WorkerShopAssignment save(WorkerShopAssignment assignment);

    Optional<WorkerShopAssignment> findById(StableId id);

    Optional<WorkerShopAssignment> findByWorkerIdAndShopId(StableId workerId, StableId shopId);

    List<WorkerShopAssignment> findByWorkerId(StableId workerId);

    List<WorkerShopAssignment> findByShopId(StableId shopId);
}
