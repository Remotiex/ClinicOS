package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.repository.PatientAccountRepository;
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
 * Spring Data Elasticsearch repository for the {@link PatientAccount} entity.
 */
public interface PatientAccountSearchRepository
    extends ElasticsearchRepository<PatientAccount, Long>, PatientAccountSearchRepositoryInternal {}

interface PatientAccountSearchRepositoryInternal {
    Page<PatientAccount> search(String query, Pageable pageable);

    Page<PatientAccount> search(Query query);

    @Async
    void index(PatientAccount entity);

    @Async
    void deleteFromIndexById(Long id);
}

class PatientAccountSearchRepositoryInternalImpl implements PatientAccountSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final PatientAccountRepository repository;

    PatientAccountSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, PatientAccountRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<PatientAccount> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<PatientAccount> search(Query query) {
        SearchHits<PatientAccount> searchHits = elasticsearchTemplate.search(query, PatientAccount.class);
        List<PatientAccount> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(PatientAccount entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), PatientAccount.class);
    }
}
