package com.Project1.Search.search;

import com.Project1.Search.dto.SearchRequest;
import com.Project1.Search.model.Message;
import com.Project1.Search.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KeywordSearchStrategy implements SearchStrategy {

    private final MessageRepository messageRepository;

    @Override
    public boolean supports(SearchRequest request) {
        return request.getKeyword() != null && !request.getKeyword().trim().isEmpty();
    }

    @Override
    public Page<Message> search(SearchRequest request) {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(Sort.Direction.DESC,"timestamp"));
        return messageRepository.fullTextSearch(request.getKeyword(), request.getTenantId(), pageable);
    }
}
