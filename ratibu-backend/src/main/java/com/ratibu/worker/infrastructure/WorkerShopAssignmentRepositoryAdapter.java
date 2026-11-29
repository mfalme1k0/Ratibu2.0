package com.ratibu.worker.infrastructure;

import com.ratibu.common.domain.StableId;
import com.ratibu.worker.domain.WorkerShopAssignment;
import com.ratibu.worker.domain.WorkerShopAssignmentRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class WorkerShopAssignmentRepositoryAdapter
        implements WorkerShopAssignmentRepository {

    private final SpringDataWorkerShopAssignmentRepository springData;

    public WorkerShopAssignmentRepositoryAdapter(
            SpringDataWorkerShopAssignmentRepository springData) {
        this.springData = springData;
    }

    @Override
    public WorkerShopAssignment save(WorkerShopAssignment assignment) {
        return WorkerShopAssignmentMapper.toDomain(
                springData.save(WorkerShopAssignmentMapper.toEntity(assignment)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<WorkerShopAssignment> findById(StableId id) {
        return springData.findById(id.asUuid())
                .map(WorkerShopAssignmentMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<WorkerShopAssignment> findByWorkerIdAndShopId(
            StableId workerId, StableId shopId) {
        return springData
                .findByWorkerIdAndShopId(workerId.asUuid(), shopId.asUuid())
                .map(WorkerShopAssignmentMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerShopAssignment> findByWorkerId(StableId workerId) {
        return springData.findByWorkerId(workerId.asUuid()).stream()
                .map(WorkerShopAssignmentMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerShopAssignment> findByShopId(StableId shopId) {
        return springData.findByShopId(shopId.asUuid()).stream()
                .map(WorkerShopAssignmentMapper::toDomain)
                .toList();
    }
}
