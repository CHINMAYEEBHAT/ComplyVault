package com.Project1.Search.search;

import com.Project1.Search.dto.SearchRequest;
import com.Project1.Search.model.Message;
import com.Project1.Search.repository.MessageCustomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Component
@RequiredArgsConstructor
public class AdvancedSearchStrategy implements SearchStrategy {

    private final MessageCustomRepository customRepo;

    @Override
    public boolean supports(SearchRequest request) {
        // fallback when not keyword
        return request.getKeyword() == null || request.getKeyword().trim().isEmpty();
    }

    @Override
    public Page<Message> search(SearchRequest request) {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(Sort.Direction.DESC,"timestamp"));
        return customRepo.advancedSearch(request, pageable);
    }
}
