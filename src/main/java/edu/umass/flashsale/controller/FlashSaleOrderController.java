package edu.umass.flashsale.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umass.flashsale.model.OrderFulfillmentDTO;
import edu.umass.flashsale.model.PurchaseRequest;
import edu.umass.flashsale.model.PurchaseResponse;
import edu.umass.flashsale.service.RedisService;
import edu.umass.flashsale.service.SqsService;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class FlashSaleOrderController {

    @Autowired
    RedisService redisService;
    @Autowired
    SqsService messageSender;
    private final ObjectMapper objectMapper = new ObjectMapper();


    @PostMapping("/order")
    public @ResponseBody PurchaseResponse orderItem(@RequestBody PurchaseRequest purchaseRequest) {
        System.out.println("#Customer Ordering : "+ purchaseRequest.getQuantity() +"  "+purchaseRequest.getItemName());

        PurchaseResponse purchaseResponse = new PurchaseResponse();
        String itemName = purchaseRequest.getItemName();
        int maxItemQuantityOnSale = purchaseRequest.getQuantity();
        try{
            String redisKey = "stock:"+itemName;
            long result = redisService.checkItemAvailabilityAndReserve(redisKey, maxItemQuantityOnSale);

            if(result<1){
                purchaseResponse.setOrderStatus("OUT-OF-STOCK");
                purchaseResponse.setError(null);
                System.out.println("#Item is out of stock: Not found in Inventory");
            } else {
                OrderFulfillmentDTO orderFulfillmentDTO = new OrderFulfillmentDTO();
                UUID uuid = UUID.randomUUID();
                String uuidAsString = uuid.toString();
                orderFulfillmentDTO.setOrderId("ORD"+uuidAsString);
                orderFulfillmentDTO.setItemId("ITM"+new Random().nextInt());
                orderFulfillmentDTO.setItemDetails(purchaseRequest.getItemName());
                orderFulfillmentDTO.setQuantity(purchaseRequest.getQuantity());
                orderFulfillmentDTO.setEmailAddress(purchaseRequest.getEmailAddress());
                orderFulfillmentDTO.setUserName(purchaseRequest.getUserName());
                orderFulfillmentDTO.setPaymentAmount(purchaseRequest.getPaymentAmount());
                //ASYNC CALL to start the fulfillment
                String orderInfoDto = objectMapper.writeValueAsString(orderFulfillmentDTO);
                System.out.println("#Item is found in the stock, Order Number is generated.");
                try {
                    String messageId = messageSender.sendMessage(orderInfoDto);
                    String responseBody = "Order placed & fulfillment initiated via SQS : Message sent. ID: " + messageId;
                    System.out.println(responseBody);
                } catch (Exception e) {
                    System.out.println("Order placement/fulfillment failed");
                }
                purchaseResponse.setOrderStatus("ORDER-COMPLETED");
                purchaseResponse.setFulfillmentStatus("PENDING");
                purchaseResponse.setOrderNumber(orderFulfillmentDTO.getOrderId());
                purchaseResponse.setError(null);
            }
        } catch (Exception e){
            String errorDetails = e.getMessage();
            purchaseResponse.setError(errorDetails);
            purchaseResponse.setOrderStatus("ORDER-FAILED");
        }
       return purchaseResponse;
    }
}
