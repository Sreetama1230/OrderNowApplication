package com.app.ai.client;

import com.app.ai.dto.client.AccountDTO;
import com.app.ai.dto.client.PaymentDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name="PaymentProcessingService", url = "${services.payment.url}")
public interface PaymentClient {

    @GetMapping("/payment/user")
     List<PaymentDTO> getPaymentByUserId(@RequestHeader(HttpHeaders.AUTHORIZATION) String authentication);

    @GetMapping("/payment/order/{orderId}")
     List<PaymentDTO> getPaymentByUserIdAndOrderId(  @PathVariable("orderId") long orderId , @RequestHeader(HttpHeaders.AUTHORIZATION) String authentication );


    @GetMapping("/payment/id/{paymentId}")
    public PaymentDTO getPaymentById(
             @PathVariable("paymentId") long paymentId,   @RequestHeader(HttpHeaders.AUTHORIZATION) String authentication );

    @GetMapping("/payment/reference/{paymentRefNo}")
    PaymentDTO getPaymentByUniqueReferenceId(
              @PathVariable("paymentRefNo") String paymentRefNo , @RequestHeader(HttpHeaders.AUTHORIZATION) String authentication );

    @GetMapping("/account/{id}")
    AccountDTO getByIdAccount(@PathVariable("id") long id , @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization);
}
