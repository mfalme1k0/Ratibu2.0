package com.ratibu.worker.application;

import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;
import com.ratibu.common.exception.NotFoundException;
import com.ratibu.shop.domain.Shop;
import com.ratibu.shop.domain.ShopName;
import com.ratibu.shop.domain.ShopRepository;
import com.ratibu.worker.domain.Worker;
import com.ratibu.worker.domain.WorkerName;
import com.ratibu.worker.domain.WorkerRepository;
import com.ratibu.worker.domain.WorkerShopAssignment;
import com.ratibu.worker.domain.WorkerShopAssignmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AssignWorkerToShopServiceTest {

    @Mock WorkerRepository workerRepository;
    @Mock ShopRepository shopRepository;
    @Mock WorkerShopAssignmentRepository assignmentRepository;

    @InjectMocks AssignWorkerToShopService service;

    @Test
    void assigns_when_worker_and_shop_share_business_and_both_active() {
        StableId businessId = StableId.generate();
        Worker worker = activeWorker(businessId);
        Shop shop = activeShop(businessId);

        given(workerRepository.findById(worker.getId())).willReturn(Optional.of(worker));
        given(shopRepository.findById(shop.getId())).willReturn(Optional.of(shop));
        given(assignmentRepository.findByWorkerIdAndShopId(worker.getId(), shop.getId()))
                .willReturn(Optional.empty());
        given(assignmentRepository.save(any(WorkerShopAssignment.class)))
                .willAnswer(inv -> inv.getArgument(0));

        AssignWorkerToShopResult result = service.execute(
                new AssignWorkerToShopCommand(
                        businessId.toString(),
                        worker.getId().toString(),
                        shop.getId().toString()));

        assertThat(result.alreadyExisted()).isFalse();
        assertThat(result.workerId()).isEqualTo(worker.getId().toString());
        assertThat(result.shopId()).isEqualTo(shop.getId().toString());
        verify(assignmentRepository).save(any(WorkerShopAssignment.class));
    }

    @Test
    void returns_existing_assignment_on_repeat() {
        StableId businessId = StableId.generate();
        Worker worker = activeWorker(businessId);
        Shop shop = activeShop(businessId);
        WorkerShopAssignment existing = WorkerShopAssignment.reconstitute(
                StableId.generate(), worker.getId(), shop.getId(), Instant.now());

        given(workerRepository.findById(worker.getId())).willReturn(Optional.of(worker));
        given(shopRepository.findById(shop.getId())).willReturn(Optional.of(shop));
        given(assignmentRepository.findByWorkerIdAndShopId(worker.getId(), shop.getId()))
                .willReturn(Optional.of(existing));

        AssignWorkerToShopResult result = service.execute(
                new AssignWorkerToShopCommand(
                        businessId.toString(),
                        worker.getId().toString(),
                        shop.getId().toString()));

        assertThat(result.alreadyExisted()).isTrue();
        verify(assignmentRepository, never()).save(any());
    }

    @Test
    void rejects_worker_from_different_business() {
        StableId businessId = StableId.generate();
        StableId otherBusiness = StableId.generate();
        Worker worker = activeWorker(otherBusiness);
        Shop shop = activeShop(businessId);

        given(workerRepository.findById(worker.getId())).willReturn(Optional.of(worker));

        assertThatThrownBy(() -> service.execute(
                new AssignWorkerToShopCommand(
                        businessId.toString(),
                        worker.getId().toString(),
                        shop.getId().toString())))
                .isInstanceOf(InvariantViolationException.class)
                .hasMessageContaining("Worker does not belong to the business");
    }

    @Test
    void rejects_shop_from_different_business() {
        StableId businessId = StableId.generate();
        StableId otherBusiness = StableId.generate();
        Worker worker = activeWorker(businessId);
        Shop shop = activeShop(otherBusiness);

        given(workerRepository.findById(worker.getId())).willReturn(Optional.of(worker));
        given(shopRepository.findById(shop.getId())).willReturn(Optional.of(shop));

        assertThatThrownBy(() -> service.execute(
                new AssignWorkerToShopCommand(
                        businessId.toString(),
                        worker.getId().toString(),
                        shop.getId().toString())))
                .isInstanceOf(InvariantViolationException.class)
                .hasMessageContaining("Shop does not belong to the business");
    }

    @Test
    void rejects_missing_worker() {
        StableId businessId = StableId.generate();
        StableId workerId = StableId.generate();
        given(workerRepository.findById(workerId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(
                new AssignWorkerToShopCommand(
                        businessId.toString(), workerId.toString(), StableId.generate().toString())))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Worker not found");
    }

    @Test
    void rejects_inactive_worker() {
        StableId businessId = StableId.generate();
        Worker worker = Worker.create(
                StableId.generate(), businessId, WorkerName.of("Amina"), null, Instant.now());
        worker.deactivate();
        Shop shop = activeShop(businessId);

        given(workerRepository.findById(worker.getId())).willReturn(Optional.of(worker));

        assertThatThrownBy(() -> service.execute(
                new AssignWorkerToShopCommand(
                        businessId.toString(),
                        worker.getId().toString(),
                        shop.getId().toString())))
                .isInstanceOf(InvariantViolationException.class)
                .hasMessageContaining("inactive worker");
    }

    private static Worker activeWorker(StableId businessId) {
        Worker w = Worker.create(
                StableId.generate(), businessId, WorkerName.of("Amina"), null, Instant.now());
        w.pullDomainEvents();
        return w;
    }

    private static Shop activeShop(StableId businessId) {
        Shop s = Shop.create(
                StableId.generate(), businessId, ShopName.of("Main"), Instant.now());
        s.pullDomainEvents();
        return s;
    }
}
