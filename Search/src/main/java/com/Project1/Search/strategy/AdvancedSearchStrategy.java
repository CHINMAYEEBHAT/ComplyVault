package com.Project1.Search.strategy;

import com.Project1.Search.dto.SearchRequest;
import com.Project1.Search.model.Message;
import com.Project1.Search.repository.MessageCustomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@RequiredArgsConstructor
@Slf4j
public class AdvancedSearchStrategy implements SearchStrategy {

    private final MessageCustomRepository messageCustomRepository;

    @Override
    public Page<Message> search(SearchRequest request) {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(),
                Sort.by(Sort.Direction.DESC, "timestamp"));
        log.info("AdvancedSearchStrategy: tenant={}", request.getTenantId());
        return messageCustomRepository.advancedSearch(request, pageable);
    }
}
