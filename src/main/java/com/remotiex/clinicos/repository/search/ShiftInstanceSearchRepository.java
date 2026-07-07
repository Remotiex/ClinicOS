package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.repository.ShiftInstanceRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link ShiftInstance} entity.
 */
public interface ShiftInstanceSearchRepository
    extends ElasticsearchRepository<ShiftInstance, Long>, ShiftInstanceSearchRepositoryInternal {}

interface ShiftInstanceSearchRepositoryInternal {
    Stream<ShiftInstance> search(String query);

    Stream<ShiftInstance> search(Query query);

    @Async
    void index(ShiftInstance entity);

    @Async
    void deleteFromIndexById(Long id);
}

class ShiftInstanceSearchRepositoryInternalImpl implements ShiftInstanceSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final ShiftInstanceRepository repository;

    ShiftInstanceSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, ShiftInstanceRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<ShiftInstance> search(String query) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery);
    }

    @Override
    public Stream<ShiftInstance> search(Query query) {
        return elasticsearchTemplate.search(query, ShiftInstance.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(ShiftInstance entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), ShiftInstance.class);
    }
}
