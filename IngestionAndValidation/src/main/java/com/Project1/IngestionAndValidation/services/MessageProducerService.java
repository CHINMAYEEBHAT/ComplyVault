package com.Project1.IngestionAndValidation.services;

import com.Project1.IngestionAndValidation.kafka.MessageProducer;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MessageProducerService {

    private final MessageProducer messageProducer;

    // Spring will automatically inject the dependency
    @Autowired
    public MessageProducerService(MessageProducer messageProducer) {
        this.messageProducer = messageProducer;
    }

    public void produceMessage(ObjectNode message) {
        // Change this line to use the public method from MessageProducer
        // This will send the message to the "normalizer-topic"
        messageProducer.sendToNormalizer(message);
    }
}