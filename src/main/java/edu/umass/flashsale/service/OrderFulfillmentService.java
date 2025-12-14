package edu.umass.flashsale.service;

import edu.umass.flashsale.model.OrderFulfillmentData;
import edu.umass.flashsale.repository.OrderFulfillmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

@Service
public class OrderFulfillmentService {

    @Autowired
    OrderFulfillmentRepository orderfulfillmentRepository;
    @Autowired
    RedisService redisService;



    public Boolean processOrder(OrderFulfillmentData orderfulfillmentData) {
       boolean fulfillmentBackendSuccess;
       try{
           System.out.println("## Processing the order fulfillment.");
           orderfulfillmentData.setFulfillmentStatus("COMPLETED");
            orderfulfillmentRepository.save(orderfulfillmentData);
           fulfillmentBackendSuccess = true;
           System.out.println("## Order fulfilled");
       } catch (Exception exp){
           System.out.println("## Order fulfillment failed, restoring the stock in Redis cache");
           String redisKey = "stock:"+orderfulfillmentData.getItemDetails();
           redisService.decrement(redisKey,orderfulfillmentData.getQuantity());
           System.out.println("DB Exception : "+ exp.getMessage());
           fulfillmentBackendSuccess= false;
       }
        System.out.println("SQL Server Insertion Success : "+ fulfillmentBackendSuccess);
        return fulfillmentBackendSuccess;
    }

    public List<OrderFulfillmentData> getAllOrderFulfillmentDetails() {
        return orderfulfillmentRepository.findAll();
    }

    public OrderFulfillmentData orderFulfillmentDetails(@PathVariable Long id) throws Exception {
       try{
           return orderfulfillmentRepository.findById(id).get();
       } catch (Exception e){
          throw new Exception("NOT FOUND");
       }
    }
}
