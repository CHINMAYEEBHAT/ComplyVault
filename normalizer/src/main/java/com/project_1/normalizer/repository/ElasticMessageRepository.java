package com.project_1.normalizer.repository;

import com.project_1.normalizer.model.CanonicalMessage;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ElasticMessageRepository extends ElasticsearchRepository<CanonicalMessage, String> {
    // You can add custom query methods here if needed, e.g.:
    // List<CanonicalMessage> findByTenantId(String tenantId);
    List<CanonicalMessage> findByTenantIdAndNetwork(String tenantId, String network);
}
