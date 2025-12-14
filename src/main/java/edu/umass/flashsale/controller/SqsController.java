package edu.umass.flashsale.controller;

import edu.umass.flashsale.service.SqsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sqs")
public class SqsController {

    private final SqsService sqsService;

    public SqsController(SqsService sqsService) {
        this.sqsService = sqsService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> send(@RequestBody String message) {
        try {
            String id = sqsService.sendMessage(message);
            String responseBody = "Order placed & fulfillment initiated : Message sent. ID: " + id;
            return ResponseEntity.ok(responseBody);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Order placement/fulfillment failed");
        }

    }
}
