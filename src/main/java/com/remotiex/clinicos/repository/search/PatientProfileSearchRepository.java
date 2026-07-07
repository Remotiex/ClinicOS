package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.repository.PatientProfileRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link PatientProfile} entity.
 */
public interface PatientProfileSearchRepository
    extends ElasticsearchRepository<PatientProfile, Long>, PatientProfileSearchRepositoryInternal {}

interface PatientProfileSearchRepositoryInternal {
    Page<PatientProfile> search(String query, Pageable pageable);

    Page<PatientProfile> search(Query query);

    @Async
    void index(PatientProfile entity);

    @Async
    void deleteFromIndexById(Long id);
}

class PatientProfileSearchRepositoryInternalImpl implements PatientProfileSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final PatientProfileRepository repository;

    PatientProfileSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, PatientProfileRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<PatientProfile> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<PatientProfile> search(Query query) {
        SearchHits<PatientProfile> searchHits = elasticsearchTemplate.search(query, PatientProfile.class);
        List<PatientProfile> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(PatientProfile entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), PatientProfile.class);
    }
}
