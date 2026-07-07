package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.LedgerEntry;
import com.remotiex.clinicos.repository.LedgerEntryRepository;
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
 * Spring Data Elasticsearch repository for the {@link LedgerEntry} entity.
 */
public interface LedgerEntrySearchRepository extends ElasticsearchRepository<LedgerEntry, Long>, LedgerEntrySearchRepositoryInternal {}

interface LedgerEntrySearchRepositoryInternal {
    Page<LedgerEntry> search(String query, Pageable pageable);

    Page<LedgerEntry> search(Query query);

    @Async
    void index(LedgerEntry entity);

    @Async
    void deleteFromIndexById(Long id);
}

class LedgerEntrySearchRepositoryInternalImpl implements LedgerEntrySearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final LedgerEntryRepository repository;

    LedgerEntrySearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, LedgerEntryRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<LedgerEntry> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<LedgerEntry> search(Query query) {
        SearchHits<LedgerEntry> searchHits = elasticsearchTemplate.search(query, LedgerEntry.class);
        List<LedgerEntry> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(LedgerEntry entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), LedgerEntry.class);
    }
}
