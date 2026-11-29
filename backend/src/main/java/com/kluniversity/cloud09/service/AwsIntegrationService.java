package com.kluniversity.cloud09.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

import java.nio.charset.StandardCharsets;

@Service
@Slf4j
@RequiredArgsConstructor
public class AwsIntegrationService {

    private final SqsClient sqsClient;
    private final S3Client s3Client;
    private final LambdaClient lambdaClient;

    @Value("${aws.sqs.queueUrl:}")
    private String queueUrl;

    @Value("${aws.s3.bucketName:}")
    private String bucketName;

    @Value("${aws.lambda.functionName:cloud09-transform-store-lambda}")
    private String lambdaFunctionName;

    @Value("${aws.pipelineMode:REAL_AWS}")
    private String pipelineMode;

    public boolean isRealAwsConfigured() {
        return queueUrl != null && !queueUrl.isBlank() &&
               bucketName != null && !bucketName.isBlank();
    }

    public String sendToSqs(String eventId, String correlationId, String messageBody) {
        log.info("[SQS] Sending message for eventId: {}, correlationId: {}", eventId, correlationId);
        if (isRealAwsConfigured() && !"SIMULATOR".equalsIgnoreCase(pipelineMode)) {
            try {
                SendMessageRequest sendMsgRequest = SendMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .messageBody(messageBody)
                        .build();
                SendMessageResponse response = sqsClient.sendMessage(sendMsgRequest);
                log.info("[SQS-AWS] Message published successfully. MessageId: {}", response.messageId());
                return response.messageId();
            } catch (Exception e) {
                log.error("[SQS-AWS Error] Failed to publish message to AWS SQS: {}", e.getMessage(), e);
                throw new RuntimeException("AWS SQS Error: " + e.getMessage(), e);
            }
        } else {
            log.info("[SQS-Simulator] Enqueued message locally (AWS credentials/queue pending).");
            return "sim-msg-" + eventId;
        }
    }

    public String putS3Object(String key, String content) {
        log.info("[S3] Storing object key: {}", key);
        if (isRealAwsConfigured() && !"SIMULATOR".equalsIgnoreCase(pipelineMode)) {
            try {
                PutObjectRequest putOb = PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .contentType("application/json")
                        .build();
                s3Client.putObject(putOb, software.amazon.awssdk.core.sync.RequestBody.fromString(content, StandardCharsets.UTF_8));
                String s3Uri = "s3://" + bucketName + "/" + key;
                log.info("[S3-AWS] Successfully uploaded object to {}", s3Uri);
                return s3Uri;
            } catch (Exception e) {
                log.error("[S3-AWS Error] Failed to put object into S3: {}", e.getMessage(), e);
                throw new RuntimeException("AWS S3 Error: " + e.getMessage(), e);
            }
        } else {
            String simUri = "s3://simulated-bucket/" + key;
            log.info("[S3-Simulator] Stored simulated object at {}", simUri);
            return simUri;
        }
    }

    public String invokeLambda(String payloadJson) {
        log.info("[Lambda] Invoking function: {}", lambdaFunctionName);
        if (isRealAwsConfigured() && !"SIMULATOR".equalsIgnoreCase(pipelineMode)) {
            try {
                InvokeRequest invokeRequest = InvokeRequest.builder()
                        .functionName(lambdaFunctionName)
                        .payload(SdkBytes.fromUtf8String(payloadJson))
                        .build();
                InvokeResponse invokeResponse = lambdaClient.invoke(invokeRequest);
                String responseStr = invokeResponse.payload().asUtf8String();
                log.info("[Lambda-AWS] Invocation finished with status code {}", invokeResponse.statusCode());
                return responseStr;
            } catch (Exception e) {
                log.error("[Lambda-AWS Error] Failed to invoke AWS Lambda: {}", e.getMessage(), e);
                throw new RuntimeException("AWS Lambda Error: " + e.getMessage(), e);
            }
        } else {
            log.info("[Lambda-Simulator] Execution complete.");
            return "{\"statusCode\": 200, \"body\": \"Processed by Lambda Simulator\"}";
        }
    }
}
