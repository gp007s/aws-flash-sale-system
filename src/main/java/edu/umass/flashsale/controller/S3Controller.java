package edu.umass.flashsale.controller;

import edu.umass.flashsale.service.S3Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/s3")
public class S3Controller {

    private final S3Service s3Service;

    public S3Controller(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam String key, @RequestBody String content) {
        s3Service.uploadText(key, content);
        return ResponseEntity.ok("Uploaded the form-data to S3 with key: " + key);
    }

    @PostMapping("/upload/pdf")
    public ResponseEntity<String> uploadPdf(@RequestParam String key, @RequestBody byte[] content) {
        s3Service.uploadPdf(key, content);
        return ResponseEntity.ok("Uploaded the PDF to S3 with key: " + key);
    }
    @GetMapping("/download")
    public ResponseEntity<String> download(@RequestParam String key) {
        String content = s3Service.downloadText(key);
        return ResponseEntity.ok(content);
    }
}
