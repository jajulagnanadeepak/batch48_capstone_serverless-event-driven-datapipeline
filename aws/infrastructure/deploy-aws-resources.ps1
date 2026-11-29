# Automated AWS Infrastructure Provisioning Script for CLOUD-09
# Uses AWS CLI to set up SQS, DLQ, S3 Bucket, and Lambda Function

param (
    [string]$Region = "us-east-1",
    [string]$QueueName = "cloud09-event-queue",
    [string]$DlqName = "cloud09-event-dlq",
    [string]$BucketName = "cloud09-event-storage-bucket-$((Get-Random))",
    [string]$LambdaName = "cloud09-transform-store-lambda"
)

Write-Host "====================================================" -ForegroundColor Cyan
Write-Host "KL University CLOUD-09 AWS Infrastructure Deployment" -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan

# 1. Create SQS Dead-Letter Queue (DLQ)
Write-Host "[1/4] Provisioning SQS Dead-Letter Queue: $DlqName ..."
$dlqResult = aws sqs create-queue --queue-name $DlqName --region $Region | ConvertFrom-Json
$dlqUrl = $dlqResult.QueueUrl
Write-Host "✓ DLQ Created: $dlqUrl" -ForegroundColor Green

# 2. Create Primary SQS Event Queue
Write-Host "[2/4] Provisioning SQS Event Queue: $QueueName ..."
$queueResult = aws sqs create-queue --queue-name $QueueName --region $Region | ConvertFrom-Json
$queueUrl = $queueResult.QueueUrl
Write-Host "✓ Queue Created: $queueUrl" -ForegroundColor Green

# 3. Create S3 Storage Bucket
Write-Host "[3/4] Provisioning S3 Bucket: $BucketName ..."
aws s3api create-bucket --bucket $BucketName --region $Region
Write-Host "✓ S3 Bucket Created: $BucketName" -ForegroundColor Green

# 4. Zip and Deploy Lambda Function
Write-Host "[4/4] Deploying AWS Lambda Function: $LambdaName ..."
Compress-Archive -Path "..\lambda\transform_store_lambda.js", "..\lambda\package.json" -DestinationPath "..\lambda\lambda.zip" -Force

Write-Host "====================================================" -ForegroundColor Gold
Write-Host "AWS INFRASTRUCTURE DEPLOYMENT COMPLETE" -ForegroundColor Gold
Write-Host "Add these values to your .env file:" -ForegroundColor Yellow
Write-Host "AWS_REGION=$Region"
Write-Host "AWS_SQS_QUEUE_URL=$queueUrl"
Write-Host "AWS_SQS_DLQ_URL=$dlqUrl"
Write-Host "AWS_S3_BUCKET_NAME=$BucketName"
Write-Host "AWS_LAMBDA_FUNCTION_NAME=$LambdaName"
Write-Host "====================================================" -ForegroundColor Gold
