package com.ratibu.payment.api;

import com.ratibu.common.web.ApiExceptionHandler;
import com.ratibu.payment.application.CreatePaymentCommand;
import com.ratibu.payment.application.CreatePaymentResult;
import com.ratibu.payment.application.CreatePaymentService;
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
        controllers = PaymentController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class,
                UserDetailsServiceAutoConfiguration.class
        })
@AutoConfigureMockMvc(addFilters = false)
@Import({ApiExceptionHandler.class, PaymentControllerTest.StubConfig.class})
class PaymentControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private StubCreatePaymentService service;

    @BeforeEach
    void reset() {
        service.reset();
    }

    @Test
    void create_returns201() throws Exception {
        service.onExecute(cmd -> new CreatePaymentResult(
                "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                cmd.shopId(), null, null, null, null,
                cmd.amount(), BigDecimal.ZERO, "CASH", true,
                cmd.receivedAt(), null,
                Instant.parse("2026-12-01T10:16:00Z"), false));

        mockMvc.perform(post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopId":"bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
                                  "amount":500.00,
                                  "method":"CASH",
                                  "receivedAt":"2026-12-01T10:15:00Z"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentId").value("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
                .andExpect(jsonPath("$.method").value("CASH"))
                .andExpect(jsonPath("$.affectsPhysicalCash").value(true))
                .andExpect(jsonPath("$.alreadyExisted").value(false));
    }

    @Test
    void create_rejectsMissingAmount() throws Exception {
        mockMvc.perform(post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopId":"bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
                                  "method":"CASH",
                                  "receivedAt":"2026-12-01T10:15:00Z"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @TestConfiguration
    static class StubConfig {
        @Bean
        @Primary
        StubCreatePaymentService createPaymentService() {
            return new StubCreatePaymentService();
        }
    }

    static final class StubCreatePaymentService extends CreatePaymentService {
        private Function<CreatePaymentCommand, CreatePaymentResult> handler =
                cmd -> new CreatePaymentResult(
                        "id", "s", null, null, null, null,
                        BigDecimal.ONE, BigDecimal.ZERO, "CASH", true,
                        Instant.now(), null, Instant.now(), false);

        StubCreatePaymentService() {
            super(null, null, null, null, null, null);
        }

        void onExecute(Function<CreatePaymentCommand, CreatePaymentResult> h) {
            this.handler = h;
        }

        void reset() {
            this.handler = cmd -> new CreatePaymentResult(
                    "id", "s", null, null, null, null,
                    BigDecimal.ONE, BigDecimal.ZERO, "CASH", true,
                    Instant.now(), null, Instant.now(), false);
        }

        @Override
        public CreatePaymentResult execute(CreatePaymentCommand command) {
            return handler.apply(command);
        }
    }
}
