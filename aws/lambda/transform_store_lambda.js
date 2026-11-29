/**
 * KL University CLOUD-09 — AWS Lambda Transform & Store Handler
 *
 * Triggered by: Amazon SQS Queue (cloud09-event-queue)
 * Integrates with: Amazon S3 (Raw & Processed buckets) and MySQL Database
 */

const { S3Client, PutObjectCommand } = require("@aws-sdk/client-s3");
const mysql = require("mysql2/promise");

const s3Client = new S3Client({ region: process.env.AWS_REGION || "us-east-1" });

exports.handler = async (event, context) => {
    console.log(`[Lambda-Cloud09] Received ${event.Records ? event.Records.length : 0} SQS event records.`);

    const s3Bucket = process.env.AWS_S3_BUCKET_NAME;
    const dbConfig = {
        host: process.env.DB_HOST || "localhost",
        port: parseInt(process.env.DB_PORT || "3306"),
        database: process.env.DB_NAME || "cloud09_pipeline",
        user: process.env.DB_USERNAME || "root",
        password: process.env.DB_PASSWORD || "root",
    };

    let connection;
    try {
        if (process.env.DB_HOST) {
            connection = await mysql.createConnection(dbConfig);
        }
    } catch (err) {
        console.warn("[Lambda] Could not connect directly to MySQL from Lambda runtime, continuing S3 pipeline execution:", err.message);
    }

    const results = [];

    for (const record of event.Records || []) {
        const startTime = Date.now();
        try {
            const body = JSON.parse(record.body);
            const { eventId, correlationId, eventType, sourceSystem, rawS3Uri } = body;

            console.log(`[Lambda] Processing EventId: ${eventId}, CorrelationId: ${correlationId}`);

            // 1. Enrich & Transform Payload
            const transformedPayload = {
                stage: "LAMBDA_TRANSFORMED",
                eventId: eventId,
                correlationId: correlationId,
                eventType: eventType,
                sourceSystem: sourceSystem,
                processedAt: new Date().toISOString(),
                awsRequestId: context.awsRequestId,
                memoryLimitMB: context.memoryLimitInMB,
                remainingTimeMS: context.getRemainingTimeInMillis(),
                rawPayloadUri: rawS3Uri,
                status: "VALIDATED"
            };

            // 2. Persist Processed Payload to S3
            const dateFolder = new Date().toISOString().split("T")[0].replace(/-/g, "/");
            const processedKey = `events/processed/${dateFolder}/${eventId}.json`;

            if (s3Bucket) {
                await s3Client.send(new PutObjectCommand({
                    Bucket: s3Bucket,
                    Key: processedKey,
                    Body: JSON.stringify(transformedPayload),
                    ContentType: "application/json"
                }));
            }

            const durationMs = Date.now() - startTime;
            const processedS3Uri = s3Bucket ? `s3://${s3Bucket}/${processedKey}` : `s3://simulated-bucket/${processedKey}`;

            // 3. Update MySQL Database State
            if (connection) {
                await connection.execute(
                    `UPDATE events SET status = 'PROCESSED', transformed_payload = ?, s3_processed_uri = ?, processing_time_ms = ? WHERE correlation_id = ?`,
                    [JSON.stringify(transformedPayload), processedS3Uri, durationMs, correlationId]
                );

                await connection.execute(
                    `INSERT INTO event_processing_telemetry (event_id, stage_name, execution_time_ms, cold_start, memory_used_mb, cost_estimate_usd) VALUES (?, ?, ?, ?, ?, ?)`,
                    [eventId, "AWS_LAMBDA_TRANSFORM", durationMs, durationMs > 300, context.memoryLimitInMB || 128, 0.0000002]
                );
            }

            results.push({ eventId, status: "PROCESSED", durationMs, processedS3Uri });
        } catch (err) {
            console.error("[Lambda Error] Failed record processing:", err);
            results.push({ error: err.message, recordBody: record.body });
        }
    }

    if (connection) await connection.end();

    return {
        statusCode: 200,
        body: JSON.stringify({ message: "Processed records successfully", results })
    };
};
