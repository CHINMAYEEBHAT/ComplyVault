package com.project_1.normalizer.exception;

public class KafkaProducerException extends NormalizerException {
    public KafkaProducerException(String message, Throwable cause) {
        super("KAFKA_PRODUCER_ERROR", message, cause);
    }
}
