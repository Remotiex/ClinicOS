package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.repository.ClinicRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link Clinic} entity.
 */
public interface ClinicSearchRepository extends ElasticsearchRepository<Clinic, Long>, ClinicSearchRepositoryInternal {}

interface ClinicSearchRepositoryInternal {
    Stream<Clinic> search(String query);

    Stream<Clinic> search(Query query);

    @Async
    void index(Clinic entity);

    @Async
    void deleteFromIndexById(Long id);
}

class ClinicSearchRepositoryInternalImpl implements ClinicSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final ClinicRepository repository;

    ClinicSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, ClinicRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<Clinic> search(String query) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery);
    }

    @Override
    public Stream<Clinic> search(Query query) {
        return elasticsearchTemplate.search(query, Clinic.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(Clinic entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Clinic.class);
    }
}
