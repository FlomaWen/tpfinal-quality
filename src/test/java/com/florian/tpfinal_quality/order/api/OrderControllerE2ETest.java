package com.florian.tpfinal_quality.order.api;

import com.florian.tpfinal_quality.common.AbstractRestControllerTest;
import com.florian.tpfinal_quality.order.api.dto.CreateOrderRequest;
import com.florian.tpfinal_quality.order.api.dto.OrderLineRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;

import static com.florian.tpfinal_quality.order.domain.OrderFakes.createOrderLineRequest;
import static com.florian.tpfinal_quality.order.domain.OrderFakes.createOrderRequest;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderControllerE2ETest extends AbstractRestControllerTest {
    @Override
    protected String getEndpoint() {
        return "/api/orders";
    }

    @Test
    void createAndGetOrder_shouldReturnOrder() throws Exception {
        OrderLineRequest line = createOrderLineRequest(1L, 1);
        CreateOrderRequest request = createOrderRequest(List.of(line));
        String json = objectMapper.writeValueAsString(request);

        String location = mockMvc.perform(post(getEndpoint())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        Assertions.assertNotNull(location);
        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[0].productId").value(1L));
    }
}
