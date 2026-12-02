package com.ratibu.expense.api;

import com.ratibu.common.web.ApiExceptionHandler;
import com.ratibu.expense.application.CreateExpenseCommand;
import com.ratibu.expense.application.CreateExpenseResult;
import com.ratibu.expense.application.CreateExpenseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.function.Function;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = ExpenseController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class,
                UserDetailsServiceAutoConfiguration.class
        })
@AutoConfigureMockMvc(addFilters = false)
@Import({ApiExceptionHandler.class, ExpenseControllerTest.StubConfig.class})
class ExpenseControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private StubCreateExpenseService service;

    @BeforeEach
    void reset() {
        service.reset();
    }

    @Test
    void create_returns201() throws Exception {
        service.onExecute(cmd -> new CreateExpenseResult(
                "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                cmd.shopId(), null, cmd.amount(), "SUPPLIES", "CASH", true,
                cmd.incurredAt(), null, Instant.parse("2026-12-02T09:01:00Z"), false));

        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopId":"bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
                                  "amount":2000.00,
                                  "category":"SUPPLIES",
                                  "method":"CASH",
                                  "incurredAt":"2026-12-02T09:00:00Z"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.expenseId").value("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
                .andExpect(jsonPath("$.category").value("SUPPLIES"))
                .andExpect(jsonPath("$.affectsPhysicalCash").value(true));
    }

    @Test
    void create_rejectsMissingAmount() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopId":"bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
                                  "category":"SUPPLIES",
                                  "method":"CASH",
                                  "incurredAt":"2026-12-02T09:00:00Z"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @TestConfiguration
    static class StubConfig {
        @Bean
        @Primary
        StubCreateExpenseService createExpenseService() {
            return new StubCreateExpenseService();
        }
    }

    static final class StubCreateExpenseService extends CreateExpenseService {
        private Function<CreateExpenseCommand, CreateExpenseResult> handler =
                cmd -> new CreateExpenseResult(
                        "id", "s", null, BigDecimal.ONE, "OTHER", "CASH", true,
                        Instant.now(), null, Instant.now(), false);

        StubCreateExpenseService() {
            super(null, null, null);
        }

        void onExecute(Function<CreateExpenseCommand, CreateExpenseResult> h) {
            this.handler = h;
        }

        void reset() {
            this.handler = cmd -> new CreateExpenseResult(
                    "id", "s", null, BigDecimal.ONE, "OTHER", "CASH", true,
                    Instant.now(), null, Instant.now(), false);
        }

        @Override
        public CreateExpenseResult execute(CreateExpenseCommand command) {
            return handler.apply(command);
        }
    }
}
