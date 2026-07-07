package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.repository.ClinicPolicyRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link ClinicPolicy} entity.
 */
public interface ClinicPolicySearchRepository extends ElasticsearchRepository<ClinicPolicy, Long>, ClinicPolicySearchRepositoryInternal {}

interface ClinicPolicySearchRepositoryInternal {
    Stream<ClinicPolicy> search(String query);

    Stream<ClinicPolicy> search(Query query);

    @Async
    void index(ClinicPolicy entity);

    @Async
    void deleteFromIndexById(Long id);
}

class ClinicPolicySearchRepositoryInternalImpl implements ClinicPolicySearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final ClinicPolicyRepository repository;

    ClinicPolicySearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, ClinicPolicyRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<ClinicPolicy> search(String query) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery);
    }

    @Override
    public Stream<ClinicPolicy> search(Query query) {
        return elasticsearchTemplate.search(query, ClinicPolicy.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(ClinicPolicy entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), ClinicPolicy.class);
    }
}
