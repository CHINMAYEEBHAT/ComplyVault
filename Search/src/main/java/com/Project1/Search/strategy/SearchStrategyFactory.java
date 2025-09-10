package com.Project1.Search.strategy;

import com.Project1.Search.dto.SearchRequest;
import com.Project1.Search.repository.MessageCustomRepository;
import com.Project1.Search.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SearchStrategyFactory {

    private final MessageRepository messageRepository;
    private final MessageCustomRepository messageCustomRepository;

    public SearchStrategy select(SearchRequest request) {
        if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
            return new KeywordSearchStrategy(messageRepository);
        }
        return new AdvancedSearchStrategy(messageCustomRepository);
    }
}

