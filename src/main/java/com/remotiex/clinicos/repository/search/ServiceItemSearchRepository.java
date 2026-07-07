package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.repository.ServiceItemRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link ServiceItem} entity.
 */
public interface ServiceItemSearchRepository extends ElasticsearchRepository<ServiceItem, Long>, ServiceItemSearchRepositoryInternal {}

interface ServiceItemSearchRepositoryInternal {
    Stream<ServiceItem> search(String query);

    Stream<ServiceItem> search(Query query);

    @Async
    void index(ServiceItem entity);

    @Async
    void deleteFromIndexById(Long id);
}

class ServiceItemSearchRepositoryInternalImpl implements ServiceItemSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final ServiceItemRepository repository;

    ServiceItemSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, ServiceItemRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<ServiceItem> search(String query) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery);
    }

    @Override
    public Stream<ServiceItem> search(Query query) {
        return elasticsearchTemplate.search(query, ServiceItem.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(ServiceItem entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), ServiceItem.class);
    }
}
