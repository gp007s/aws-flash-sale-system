package edu.umass.flashsale.controller;

import edu.umass.flashsale.model.OrderFulfillmentData;
import edu.umass.flashsale.service.OrderFulfillmentService;
import edu.umass.flashsale.service.S3Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order/fulfillment")
public class OrderFulfillmentController {

    private final OrderFulfillmentService service;

    public OrderFulfillmentController(OrderFulfillmentService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<OrderFulfillmentData>> getAllOrders() {
        try {
            System.out.println("## Get All the Orders: ");
            return ResponseEntity.ok().body(service.getAllOrderFulfillmentDetails());
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody OrderFulfillmentData orderFulfillmentData) {
        try {
            System.out.println("##  Order fulfillment started.");
            boolean fulfillmentStatus = service.processOrder(orderFulfillmentData);
            return ResponseEntity.ok().body(fulfillmentStatus?"Order fulfilled successfully.":"Order could not fulfilled.");
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }

    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderFulfillmentData> one(@PathVariable Long id) {
        try {
            System.out.println("## Get selected Order status.");
            return ResponseEntity.ok().body(service.orderFulfillmentDetails(id));
        } catch (Exception e) {
           return ResponseEntity.notFound().build();
        }
    }
}
