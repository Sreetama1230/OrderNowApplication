package com.app.ai.client;

import com.app.ai.dto.client.OrderCancellationRequest;
import com.app.ai.dto.client.OrderCancellationResponse;
import com.app.ai.dto.client.OrderDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name="OrderService" , url = "${services.order.url}")
public interface OrderClient {

    @GetMapping("/order")
     List<OrderDTO> getMyOrders(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization);

    @GetMapping("/order/{id}")
     OrderDTO getById(@PathVariable("id") long id,
                                      @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization   );

    @PostMapping("/order/cancel")
    OrderCancellationResponse cancelOrder(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestBody OrderCancellationRequest orderCancellationRequestion);
}
