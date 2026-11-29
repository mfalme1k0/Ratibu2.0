package com.ratibu.worker.api;

import com.ratibu.worker.application.AssignWorkerToShopCommand;
import com.ratibu.worker.application.AssignWorkerToShopResult;
import com.ratibu.worker.application.AssignWorkerToShopService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Thin REST adapter for WorkerShopAssignment (ADR-005, ADR-012 §18).
 *
 * <p>Assigns a Worker to a Shop within a Business:
 * {@code POST /api/v1/businesses/{businessId}/workers/{workerId}/shops}.
 * 201 on first assignment; 200 on idempotent repeat (matches
 * {@code WorkerController} and {@code BookingController} semantics).
 */
@RestController
@RequestMapping("/api/v1/businesses/{businessId}/workers/{workerId}/shops")
public class WorkerShopAssignmentController {

    private final AssignWorkerToShopService assignService;

    public WorkerShopAssignmentController(AssignWorkerToShopService assignService) {
        this.assignService = assignService;
    }

    @PostMapping
    public ResponseEntity<WorkerShopAssignmentResponse> assign(
            @PathVariable String businessId,
            @PathVariable String workerId,
            @Valid @RequestBody AssignWorkerToShopRequest request) {

        AssignWorkerToShopCommand command =
                new AssignWorkerToShopCommand(businessId, workerId, request.shopId());
        AssignWorkerToShopResult result = assignService.execute(command);
        WorkerShopAssignmentResponse body = WorkerShopAssignmentResponse.from(result);
        HttpStatus status = result.alreadyExisted() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(body);
    }
}
