package com.smarsh.compliance.models;

import lombok.Data;
import java.util.List;

@Data
public class PolicyRequest {
    private String tenantId;
    private List<String> network; // multiple networks
    private String name;
    private String description;
    private String regex;
    private String severity;
}


