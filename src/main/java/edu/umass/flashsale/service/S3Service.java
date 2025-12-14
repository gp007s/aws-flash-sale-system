package edu.umass.flashsale.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.nio.charset.StandardCharsets;

@Service
public class S3Service {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public void uploadPdf(String key, byte[] content) {
        PutObjectRequest put = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType("application/pdf")
                .contentLength((long) content.length)
                .build();
        s3Client.putObject(put, RequestBody.fromBytes(content));
    }

    public String downloadText(String key) {
        GetObjectRequest get = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        try {
            return s3Client.getObjectAsBytes(get).asString(StandardCharsets.UTF_8);
        } catch (S3Exception e) {
            throw new RuntimeException("Failed to get object from S3", e);
        }
    }

    public void uploadText(String key, String content) {
        PutObjectRequest put = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        s3Client.putObject(put, RequestBody.fromBytes(content.getBytes(StandardCharsets.UTF_8)));
    }
}
