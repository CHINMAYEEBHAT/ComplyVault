package com.smarsh.compliance.controller;

import com.smarsh.compliance.models.CompliancePolicy;
import com.smarsh.compliance.models.PolicyRequest;
import com.smarsh.compliance.service.TenantSetUpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tenant")
@RequiredArgsConstructor
public class TenantController {

    private final TenantSetUpService tenantSetupService;

    @PostMapping("/addPolicy")
    public ResponseEntity<?> addPolicy(@RequestBody PolicyRequest request) {
        try {
            CompliancePolicy savedPolicy = tenantSetupService.addTenantPolicy(
                    request.getTenantId(),
                    request.getNetwork(),
                    request.getName(),
                    request.getDescription(),
                    request.getRegex(),
                    request.getSeverity()
            );
            return ResponseEntity.ok(savedPolicy);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        }
    }
}
