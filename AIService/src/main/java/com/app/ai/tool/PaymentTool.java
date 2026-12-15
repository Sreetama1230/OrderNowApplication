package com.app.ai.tool;

import com.app.ai.client.PaymentClient;
import com.app.ai.dto.client.AccountDTO;
import com.app.ai.dto.client.PaymentDTO;
import feign.FeignException;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;
import java.util.stream.Collectors;

public class PaymentTool {

    private final String authentication;
    private final PaymentClient paymentClient;

    public PaymentTool(String authentication, PaymentClient paymentClient) {
        this.authentication = authentication;
        this.paymentClient = paymentClient;
    }

    @Tool(description = "get all the payments made by the buyer")
    public String getPaymentByUserId(){
      List<PaymentDTO> paymentDTOList=  paymentClient.getPaymentByUserId(authentication);
      if(paymentDTOList == null || paymentDTOList.isEmpty()){
          return "You have not made any payments for any orders";
      }
      return paymentDTOList.stream().map(p -> "PaymentId: "+ p.getPaymentId()+" PaymentReferenceNo: "+p.getUniqueKey() +" OrderId: "+p.getOrderId()+" Amount: "+p.getAmount()
              +" PaymentStatus: "+p.getStatus()+" PaymentType: "+p.getPaymentType()+" AccountName: "+p.getAccount().getName()).collect(Collectors.joining("\n"));

    }

    @Tool(description = "to get the details of the payments for a particular order")
    public String getPaymentByUserIdAndOrderId(@ToolParam (description = "the order number") long orderId){
     List<PaymentDTO> paymentDTOList =   paymentClient.getPaymentByUserIdAndOrderId(orderId, authentication);
        if(paymentDTOList == null || paymentDTOList.isEmpty()){
            return "You have not made any payments for the order id: "+orderId;
        }
        return paymentDTOList.stream().map(p -> "PaymentId: "+ p.getPaymentId()+" PaymentReferenceNo: "+p.getUniqueKey() +" OrderId: "+p.getOrderId()+" Amount: "+p.getAmount()
                +" PaymentStatus: "+p.getStatus()+" PaymentType: "+p.getPaymentType()+" AccountName: "+p.getAccount().getName()).collect(Collectors.joining("\n"));

    }

    @Tool(description = "to get the payment by an id")
    public String getPaymentById(@ToolParam(description = "the payment id") long paymentId){

     PaymentDTO p =   paymentClient.getPaymentById(paymentId, authentication);

     if(p == null){
         return "No payment record is found with the payment id";
     }else{
         return  "PaymentId: "+ p.getPaymentId()+" PaymentReferenceNo: "+p.getUniqueKey() +" OrderId: "+p.getOrderId()+" Amount: "+p.getAmount()
                 +" PaymentStatus: "+p.getStatus()+" PaymentType: "+p.getPaymentType()+" AccountName: "+p.getAccount().getName();
     }

    }

    @Tool(description = "to get the payment by the reference no")
    public String getPaymentByUniqueReferenceId(@ToolParam(description = "the payment's reference no or unique key")  String paymentRefNo){
        PaymentDTO p =   paymentClient.getPaymentByUniqueReferenceId (paymentRefNo , authentication);

        if(p == null){
            return "No payment record is found with the payment id";
        }else{
            return  "PaymentId: "+ p.getPaymentId()+" PaymentReferenceNo: "+p.getUniqueKey() +" OrderId: "+p.getOrderId()+" Amount: "+p.getAmount()
                    +" PaymentStatus: "+p.getStatus()+" PaymentType: "+p.getPaymentType()+" AccountName: "+p.getAccount().getName();
        }
    }


    @Tool(description = "to get the account by the id")
    public String getByIdAccount(@ToolParam(description = "the account id") long accountId){

        try{
            AccountDTO accountDTO = paymentClient.getByIdAccount(accountId , authentication);
            if(accountDTO == null){
                return "no account is present with the account id";
            }else{
                return "Name: "+accountDTO.getName()+" Balance: "+accountDTO.getAmount()+" Type: "+accountDTO.getAccountType();
            }
        }catch (FeignException e){
            if(e.status() == 404 || e.status() == 400){
                return "no account is present with the account id: "+accountId;
            }
            if(e.status() == 403) {
                return "This user is not allowed to view that account.";
            }
            return "The payment service is not available right now.";
        }



    }
}
