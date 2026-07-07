package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.DayClose;
import com.remotiex.clinicos.repository.DayCloseRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link DayClose} entity.
 */
public interface DayCloseSearchRepository extends ElasticsearchRepository<DayClose, Long>, DayCloseSearchRepositoryInternal {}

interface DayCloseSearchRepositoryInternal {
    Stream<DayClose> search(String query);

    Stream<DayClose> search(Query query);

    @Async
    void index(DayClose entity);

    @Async
    void deleteFromIndexById(Long id);
}

class DayCloseSearchRepositoryInternalImpl implements DayCloseSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final DayCloseRepository repository;

    DayCloseSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, DayCloseRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<DayClose> search(String query) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery);
    }

    @Override
    public Stream<DayClose> search(Query query) {
        return elasticsearchTemplate.search(query, DayClose.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(DayClose entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), DayClose.class);
    }
}
