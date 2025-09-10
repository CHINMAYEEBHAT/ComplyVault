package com.Project1.Search.controller;

import com.Project1.Search.model.Message;
import com.Project1.Search.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class TenantController {

    private final MessageRepository messageRepository;

    @GetMapping()
    public Set<String> getAllTenants() {
        return StreamSupport.stream(messageRepository.findAll().spliterator(), false)
                .map(Message::getTenantId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }
}
