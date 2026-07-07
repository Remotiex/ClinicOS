package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.Receipt;
import com.remotiex.clinicos.repository.ReceiptRepository;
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
 * Spring Data Elasticsearch repository for the {@link Receipt} entity.
 */
public interface ReceiptSearchRepository extends ElasticsearchRepository<Receipt, Long>, ReceiptSearchRepositoryInternal {}

interface ReceiptSearchRepositoryInternal {
    Page<Receipt> search(String query, Pageable pageable);

    Page<Receipt> search(Query query);

    @Async
    void index(Receipt entity);

    @Async
    void deleteFromIndexById(Long id);
}

class ReceiptSearchRepositoryInternalImpl implements ReceiptSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final ReceiptRepository repository;

    ReceiptSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, ReceiptRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Receipt> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Receipt> search(Query query) {
        SearchHits<Receipt> searchHits = elasticsearchTemplate.search(query, Receipt.class);
        List<Receipt> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Receipt entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Receipt.class);
    }
}
