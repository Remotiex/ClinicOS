package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.ShiftTemplate;
import com.remotiex.clinicos.repository.ShiftTemplateRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link ShiftTemplate} entity.
 */
public interface ShiftTemplateSearchRepository
    extends ElasticsearchRepository<ShiftTemplate, Long>, ShiftTemplateSearchRepositoryInternal {}

interface ShiftTemplateSearchRepositoryInternal {
    Stream<ShiftTemplate> search(String query);

    Stream<ShiftTemplate> search(Query query);

    @Async
    void index(ShiftTemplate entity);

    @Async
    void deleteFromIndexById(Long id);
}

class ShiftTemplateSearchRepositoryInternalImpl implements ShiftTemplateSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final ShiftTemplateRepository repository;

    ShiftTemplateSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, ShiftTemplateRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<ShiftTemplate> search(String query) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery);
    }

    @Override
    public Stream<ShiftTemplate> search(Query query) {
        return elasticsearchTemplate.search(query, ShiftTemplate.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(ShiftTemplate entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), ShiftTemplate.class);
    }
}
