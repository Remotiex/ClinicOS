package com.remotiex.clinicos.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.remotiex.clinicos.domain.PaymentComplaint;
import com.remotiex.clinicos.repository.PaymentComplaintRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link PaymentComplaint} entity.
 */
public interface PaymentComplaintSearchRepository
    extends ElasticsearchRepository<PaymentComplaint, Long>, PaymentComplaintSearchRepositoryInternal {}

interface PaymentComplaintSearchRepositoryInternal {
    Stream<PaymentComplaint> search(String query);

    Stream<PaymentComplaint> search(Query query);

    @Async
    void index(PaymentComplaint entity);

    @Async
    void deleteFromIndexById(Long id);
}

class PaymentComplaintSearchRepositoryInternalImpl implements PaymentComplaintSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final PaymentComplaintRepository repository;

    PaymentComplaintSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, PaymentComplaintRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<PaymentComplaint> search(String query) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery);
    }

    @Override
    public Stream<PaymentComplaint> search(Query query) {
        return elasticsearchTemplate.search(query, PaymentComplaint.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(PaymentComplaint entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), PaymentComplaint.class);
    }
}
