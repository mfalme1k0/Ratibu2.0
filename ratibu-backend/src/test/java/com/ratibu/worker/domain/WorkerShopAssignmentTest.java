package com.ratibu.worker.domain;

import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WorkerShopAssignmentTest {

    @Test
    void create_rejects_null_workerId() {
        assertThatThrownBy(() -> WorkerShopAssignment.create(null, StableId.generate()))
                .isInstanceOf(InvariantViolationException.class)
                .hasMessageContaining("workerId");
    }

    @Test
    void create_rejects_null_shopId() {
        assertThatThrownBy(() -> WorkerShopAssignment.create(StableId.generate(), null))
                .isInstanceOf(InvariantViolationException.class)
                .hasMessageContaining("shopId");
    }

    @Test
    void create_raises_event_with_ids() {
        StableId workerId = StableId.generate();
        StableId shopId = StableId.generate();
        WorkerShopAssignment assignment = WorkerShopAssignment.create(workerId, shopId);

        assertThat(assignment.getWorkerId()).isEqualTo(workerId);
        assertThat(assignment.getShopId()).isEqualTo(shopId);
        assertThat(assignment.getAssignedAt()).isNotNull();
        assertThat(assignment.pullDomainEvents())
                .hasSize(1)
                .first()
                .isInstanceOf(WorkerShopAssignmentCreated.class);
    }

    @Test
    void reconstitute_preserves_fields_and_has_no_events() {
        StableId id = StableId.generate();
        StableId workerId = StableId.generate();
        StableId shopId = StableId.generate();
        Instant when = Instant.now();

        WorkerShopAssignment assignment =
                WorkerShopAssignment.reconstitute(id, workerId, shopId, when);

        assertThat(assignment.getId()).isEqualTo(id);
        assertThat(assignment.getWorkerId()).isEqualTo(workerId);
        assertThat(assignment.getShopId()).isEqualTo(shopId);
        assertThat(assignment.getAssignedAt()).isEqualTo(when);
        assertThat(assignment.pullDomainEvents()).isEmpty();
    }
}
