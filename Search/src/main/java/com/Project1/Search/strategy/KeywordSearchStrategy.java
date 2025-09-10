package com.Project1.Search.strategy;

import com.Project1.Search.strategy.SearchStrategy;
import com.Project1.Search.dto.SearchRequest;
import com.Project1.Search.model.Message;
import com.Project1.Search.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@RequiredArgsConstructor
@Slf4j
public class KeywordSearchStrategy implements SearchStrategy {

    private final MessageRepository messageRepository;

    @Override
    public Page<Message> search(SearchRequest request) {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(),
                Sort.by(Sort.Direction.DESC, "timestamp"));
        log.info("KeywordSearchStrategy: tenant={}, keyword={}", request.getTenantId(), request.getKeyword());
        return messageRepository.fullTextSearch(request.getKeyword(), request.getTenantId(), pageable);
    }
}
