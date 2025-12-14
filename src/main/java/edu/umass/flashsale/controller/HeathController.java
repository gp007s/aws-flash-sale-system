package edu.umass.flashsale.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;

@RestController
@RequestMapping("/health")
public class HeathController {

    @GetMapping
    public ResponseEntity<String> checkHealth(){
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            System.out.println("Hostname: " + localHost.getHostName());
            System.out.println("IP Address: " + localHost.getHostAddress());
            return ResponseEntity.ok("FlashSaleSystem is running on the Host/IP : "+ localHost.getHostName()+"/"+localHost.getHostAddress());
        } catch (UnknownHostException e) {
            System.err.println("Could not determine local host information: " + e.getMessage());
        }
        return ResponseEntity.ok("FlashSaleSystem is healthy");
    }
}
