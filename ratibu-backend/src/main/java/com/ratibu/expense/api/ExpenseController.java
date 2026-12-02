package com.ratibu.expense.api;

import com.ratibu.expense.application.CreateExpenseCommand;
import com.ratibu.expense.application.CreateExpenseResult;
import com.ratibu.expense.application.CreateExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/expenses")
public class ExpenseController {

    private final CreateExpenseService createExpenseService;

    public ExpenseController(CreateExpenseService createExpenseService) {
        this.createExpenseService = createExpenseService;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> create(@Valid @RequestBody CreateExpenseRequest request) {
        CreateExpenseCommand command = new CreateExpenseCommand(
                Optional.ofNullable(request.expenseId()).filter(id -> !id.isBlank()),
                request.shopId(),
                Optional.ofNullable(request.workerId()).filter(id -> !id.isBlank()),
                request.amount(),
                request.category(),
                request.method(),
                request.incurredAt(),
                Optional.ofNullable(request.note()).filter(n -> !n.isBlank()));

        CreateExpenseResult result = createExpenseService.execute(command);
        ExpenseResponse body = ExpenseResponse.from(result);
        HttpStatus status = result.alreadyExisted() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(body);
    }
}
