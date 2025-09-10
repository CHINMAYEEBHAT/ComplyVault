package com.smarsh.compliance.models;

import lombok.Data;

import java.util.List;

@Data
public class MessageRequest {
    private String tenantId;
    private String network;
    private String messageId;
    private Payload payload;

    public void setContent(String content) {
        if (this.payload == null) {
            this.payload = new Payload();
        }
        this.payload.setBody(content);
    }

    public void setSubject(String subject) {
        if (this.payload == null) {
            this.payload = new Payload();
        }
        this.payload.setSubject(subject);
    }

    public String getContent() {
        return this.payload != null ? this.payload.getBody() : null;
    }

    public String getSubject() {
        return this.payload != null ? this.payload.getSubject() : null;
    }

    public String getPayloadRaw() {
        return this.payload != null ? this.payload.toString() : null;
    }

    public String getCanonicalId() {
        return this.tenantId + "-" + this.network + "-" + this.messageId;
    }

    @Data
    public static class Payload {
        private String from;
        private List<String> to;
        private String subject;
        private String body;
        private String timestamp;
    }
}



