package com.smarsh.compliance.repository;

import com.smarsh.compliance.models.MessageDocument;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageSearchRepository extends ElasticsearchRepository<MessageDocument, String> {
    List<MessageDocument> findByNetwork(String network);
//    @Query("{ \"match\": { \"network\": \"?0\" }}")
//    List<MessageDocument> searchByNetwork(String network);
}


