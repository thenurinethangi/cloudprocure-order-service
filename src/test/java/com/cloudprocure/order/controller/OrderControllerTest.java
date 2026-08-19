package com.cloudprocure.order.controller;

import com.cloudprocure.order.dto.OrderCreationResult;
import com.cloudprocure.order.exception.GlobalExceptionHandler;
import com.cloudprocure.order.service.OrderApplicationService;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderControllerTest {
    private OrderApplicationService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(OrderApplicationService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(new SpringValidatorAdapter(
                        Validation.buildDefaultValidatorFactory().getValidator()))
                .build();
    }

    @Test
    void persistedNewOrderReturnsCreatedEvenWhenSynchronizationIsPending() throws Exception {
        when(service.create(any())).thenReturn(new OrderCreationResult(null, true));
        String body = """
                {
                  "purchaseRequestId": "11111111-1111-1111-1111-111111111111",
                  "supplierId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                  "expectedDeliveryDate": "2027-01-31"
                }
                """;

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    @Test
    void createValidatesRequiredSupplier() throws Exception {
        String body = """
                {
                  "purchaseRequestId": "11111111-1111-1111-1111-111111111111",
                  "expectedDeliveryDate": "2027-01-31"
                }
                """;

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.supplierId").exists());
    }
}
