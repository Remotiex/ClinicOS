package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.BookingLine;
import com.remotiex.clinicos.repository.BookingLineRepository;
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
 * Spring Data Elasticsearch repository for the {@link BookingLine} entity.
 */
public interface BookingLineSearchRepository extends ElasticsearchRepository<BookingLine, Long>, BookingLineSearchRepositoryInternal {}

interface BookingLineSearchRepositoryInternal {
    Page<BookingLine> search(String query, Pageable pageable);

    Page<BookingLine> search(Query query);

    @Async
    void index(BookingLine entity);

    @Async
    void deleteFromIndexById(Long id);
}

class BookingLineSearchRepositoryInternalImpl implements BookingLineSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final BookingLineRepository repository;

    BookingLineSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, BookingLineRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<BookingLine> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<BookingLine> search(Query query) {
        SearchHits<BookingLine> searchHits = elasticsearchTemplate.search(query, BookingLine.class);
        List<BookingLine> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(BookingLine entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), BookingLine.class);
    }
}
