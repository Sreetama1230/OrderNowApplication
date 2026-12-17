package com.app.ai.tool;

import com.app.ai.client.OrderClient;
import com.app.ai.dto.client.OrderCancellationRequest;
import com.app.ai.dto.client.OrderCancellationResponse;
import com.app.ai.dto.client.OrderDTO;

import feign.FeignException;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class OrderTool {

    private final String authorization;
    private final OrderClient orderClient;
    public OrderTool(String authorization, OrderClient orderClient) {
        this.authorization = authorization;
        this.orderClient = orderClient;

    }

    @Tool(description = "to get a particular order's status")
    public String getOrderStatus(@ToolParam( description = "The order number")
                                 long orderId){
        try{
            OrderDTO orderDTO = orderClient.getById(orderId , authorization);
            return "Order "+orderDTO.getOrderId()+" is "+
                    orderDTO.getOrderStatus()+", total Rs "+orderDTO.getTotalAmount();

        }catch (FeignException e){
            if(e.status() == 404 || e.status() == 400){
                return "No order "+orderId+" was found for this user.";
            }
            if(e.status() == 403) {
                return "This user is not allowed to view that order.";
            }
            return "The order service is not available right now.";
        }
    }

    @Tool(description = "to list down all user's orders")
    public String listMyOrders(){
        try{
            List<OrderDTO> orderDTOList = orderClient.getMyOrders(authorization);
            if (orderDTOList == null || orderDTOList.isEmpty()){
                return "The user has no orders.";
            }
            return orderDTOList.stream().limit(10).
                    map(o ->
                    "Order "+o.getOrderId()+": "+o.getOrderStatus()+", Rs "+
                            o.getTotalAmount()).collect(Collectors.joining("\n"));
        }catch (FeignException e){
            return "The order service is not available right now.";
        }
    }

    @Tool(description = "To cancel an order")
    public String cancelOrder(@ToolParam(description = "the order id which user is requesting for cancellation") long orderId){
        try{
            OrderCancellationRequest request = new OrderCancellationRequest();
            request.setOrderId(orderId);
            request.setPlacedAt(LocalDateTime.now());
            OrderCancellationResponse orderCancellationResponse = orderClient.cancelOrder(authorization,request);
            if (orderCancellationResponse == null ){
                return "Not able to cancel the order.";
            }
            return "Order cancellation request has been placed for orderId: "+request.getOrderId();

        }catch (FeignException e){
            if (e.status() >= 400 && e.status() < 500) {
                return "Order " + orderId + " could not be cancelled. It may not exist, may not belong "
                        + "to this user, or may no longer be cancellable.";
            }
            return "The order service is not available right now.";
        }
    }


}
