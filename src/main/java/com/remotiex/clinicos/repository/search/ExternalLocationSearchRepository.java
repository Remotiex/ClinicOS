package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.ExternalLocation;
import com.remotiex.clinicos.repository.ExternalLocationRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link ExternalLocation} entity.
 */
public interface ExternalLocationSearchRepository
    extends ElasticsearchRepository<ExternalLocation, Long>, ExternalLocationSearchRepositoryInternal {}

interface ExternalLocationSearchRepositoryInternal {
    Stream<ExternalLocation> search(String query);

    Stream<ExternalLocation> search(Query query);

    @Async
    void index(ExternalLocation entity);

    @Async
    void deleteFromIndexById(Long id);
}

class ExternalLocationSearchRepositoryInternalImpl implements ExternalLocationSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final ExternalLocationRepository repository;

    ExternalLocationSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, ExternalLocationRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<ExternalLocation> search(String query) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery);
    }

    @Override
    public Stream<ExternalLocation> search(Query query) {
        return elasticsearchTemplate.search(query, ExternalLocation.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(ExternalLocation entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), ExternalLocation.class);
    }
}
