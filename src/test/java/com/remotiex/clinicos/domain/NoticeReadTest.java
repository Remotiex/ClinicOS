package com.remotiex.clinicos.domain;

import static com.remotiex.clinicos.domain.NoticeReadTestSamples.*;
import static com.remotiex.clinicos.domain.NoticeTestSamples.*;
import static com.remotiex.clinicos.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.remotiex.clinicos.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class NoticeReadTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(NoticeRead.class);
        NoticeRead noticeRead1 = getNoticeReadSample1();
        NoticeRead noticeRead2 = new NoticeRead();
        assertThat(noticeRead1).isNotEqualTo(noticeRead2);

        noticeRead2.setId(noticeRead1.getId());
        assertThat(noticeRead1).isEqualTo(noticeRead2);

        noticeRead2 = getNoticeReadSample2();
        assertThat(noticeRead1).isNotEqualTo(noticeRead2);
    }

    @Test
    void noticeTest() {
        NoticeRead noticeRead = getNoticeReadRandomSampleGenerator();
        Notice noticeBack = getNoticeRandomSampleGenerator();

        noticeRead.setNotice(noticeBack);
        assertThat(noticeRead.getNotice()).isEqualTo(noticeBack);

        noticeRead.notice(null);
        assertThat(noticeRead.getNotice()).isNull();
    }

    @Test
    void userProfileTest() {
        NoticeRead noticeRead = getNoticeReadRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        noticeRead.setUserProfile(userProfileBack);
        assertThat(noticeRead.getUserProfile()).isEqualTo(userProfileBack);

        noticeRead.userProfile(null);
        assertThat(noticeRead.getUserProfile()).isNull();
    }
}
