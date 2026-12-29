package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.NoticeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class NoticeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Notice.class);
        Notice notice1 = getNoticeSample1();
        Notice notice2 = new Notice();
        assertThat(notice1).isNotEqualTo(notice2);

        notice2.setId(notice1.getId());
        assertThat(notice1).isEqualTo(notice2);

        notice2 = getNoticeSample2();
        assertThat(notice1).isNotEqualTo(notice2);
    }
}
