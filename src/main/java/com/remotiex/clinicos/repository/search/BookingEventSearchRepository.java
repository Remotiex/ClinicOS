package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.BookingEvent;
import com.remotiex.clinicos.repository.BookingEventRepository;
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
 * Spring Data Elasticsearch repository for the {@link BookingEvent} entity.
 */
public interface BookingEventSearchRepository extends ElasticsearchRepository<BookingEvent, Long>, BookingEventSearchRepositoryInternal {}

interface BookingEventSearchRepositoryInternal {
    Page<BookingEvent> search(String query, Pageable pageable);

    Page<BookingEvent> search(Query query);

    @Async
    void index(BookingEvent entity);

    @Async
    void deleteFromIndexById(Long id);
}

class BookingEventSearchRepositoryInternalImpl implements BookingEventSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final BookingEventRepository repository;

    BookingEventSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, BookingEventRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<BookingEvent> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<BookingEvent> search(Query query) {
        SearchHits<BookingEvent> searchHits = elasticsearchTemplate.search(query, BookingEvent.class);
        List<BookingEvent> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(BookingEvent entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), BookingEvent.class);
    }
}
