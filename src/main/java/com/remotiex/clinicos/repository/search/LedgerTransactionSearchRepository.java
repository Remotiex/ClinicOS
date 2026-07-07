package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.repository.LedgerTransactionRepository;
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
 * Spring Data Elasticsearch repository for the {@link LedgerTransaction} entity.
 */
public interface LedgerTransactionSearchRepository
    extends ElasticsearchRepository<LedgerTransaction, Long>, LedgerTransactionSearchRepositoryInternal {}

interface LedgerTransactionSearchRepositoryInternal {
    Page<LedgerTransaction> search(String query, Pageable pageable);

    Page<LedgerTransaction> search(Query query);

    @Async
    void index(LedgerTransaction entity);

    @Async
    void deleteFromIndexById(Long id);
}

class LedgerTransactionSearchRepositoryInternalImpl implements LedgerTransactionSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final LedgerTransactionRepository repository;

    LedgerTransactionSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, LedgerTransactionRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<LedgerTransaction> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<LedgerTransaction> search(Query query) {
        SearchHits<LedgerTransaction> searchHits = elasticsearchTemplate.search(query, LedgerTransaction.class);
        List<LedgerTransaction> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(LedgerTransaction entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), LedgerTransaction.class);
    }
}
