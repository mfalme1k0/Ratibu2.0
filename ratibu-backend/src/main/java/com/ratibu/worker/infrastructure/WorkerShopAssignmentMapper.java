package com.ratibu.worker.infrastructure;

import com.ratibu.common.domain.StableId;
import com.ratibu.worker.domain.WorkerShopAssignment;

final class WorkerShopAssignmentMapper {

    private WorkerShopAssignmentMapper() {
    }

    static WorkerShopAssignmentJpaEntity toEntity(WorkerShopAssignment assignment) {
        return new WorkerShopAssignmentJpaEntity(
                assignment.getId().asUuid(),
                assignment.getWorkerId().asUuid(),
                assignment.getShopId().asUuid(),
                assignment.getAssignedAt());
    }

    static WorkerShopAssignment toDomain(WorkerShopAssignmentJpaEntity entity) {
        return WorkerShopAssignment.reconstitute(
                StableId.fromUuid(entity.getId()),
                StableId.fromUuid(entity.getWorkerId()),
                StableId.fromUuid(entity.getShopId()),
                entity.getAssignedAt());
    }
}
