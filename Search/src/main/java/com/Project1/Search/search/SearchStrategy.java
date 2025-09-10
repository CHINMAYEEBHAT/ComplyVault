package com.Project1.Search.search;

import com.Project1.Search.dto.SearchRequest;
import com.Project1.Search.model.Message;
import org.springframework.data.domain.Page;

public interface SearchStrategy {
    Page<Message> search(SearchRequest request);
    boolean supports(SearchRequest request);
}
