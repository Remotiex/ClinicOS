package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.ClinicMember;
import com.remotiex.clinicos.repository.ClinicMemberRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link ClinicMember} entity.
 */
public interface ClinicMemberSearchRepository extends ElasticsearchRepository<ClinicMember, Long>, ClinicMemberSearchRepositoryInternal {}

interface ClinicMemberSearchRepositoryInternal {
    Stream<ClinicMember> search(String query);

    Stream<ClinicMember> search(Query query);

    @Async
    void index(ClinicMember entity);

    @Async
    void deleteFromIndexById(Long id);
}

class ClinicMemberSearchRepositoryInternalImpl implements ClinicMemberSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final ClinicMemberRepository repository;

    ClinicMemberSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, ClinicMemberRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<ClinicMember> search(String query) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery);
    }

    @Override
    public Stream<ClinicMember> search(Query query) {
        return elasticsearchTemplate.search(query, ClinicMember.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(ClinicMember entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), ClinicMember.class);
    }
}
