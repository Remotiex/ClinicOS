package com.remotiex.clinicos.domain;

import com.remotiex.clinicos.domain.enumeration.NoticeAudience;
import com.remotiex.clinicos.domain.enumeration.NoticeKind;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * What the ClinicOS team tells clinics inside the app. Never edited: withdraw it and publish another.
 */
@Schema(description = "What the ClinicOS team tells clinics inside the app. Never edited: withdraw it and publish another.")
@Entity
@Table(name = "notice")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Notice implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false)
    private NoticeKind kind;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "audience", nullable = false)
    private NoticeAudience audience;

    @NotNull
    @Size(max = 120)
    @Column(name = "title_ar", length = 120, nullable = false)
    private String titleAr;

    @NotNull
    @Size(max = 120)
    @Column(name = "title_en", length = 120, nullable = false)
    private String titleEn;

    @NotNull
    @Size(max = 1500)
    @Column(name = "body_ar", length = 1500, nullable = false)
    private String bodyAr;

    @NotNull
    @Size(max = 1500)
    @Column(name = "body_en", length = 1500, nullable = false)
    private String bodyEn;

    @NotNull
    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;

    @NotNull
    @Size(max = 50)
    @Column(name = "published_by", length = 50, nullable = false)
    private String publishedBy;

    /**
     * The last day it is shown. Empty: until withdrawn.
     */
    @Schema(description = "The last day it is shown. Empty: until withdrawn.")
    @Column(name = "last_day")
    private LocalDate lastDay;

    @Column(name = "withdrawn_at")
    private Instant withdrawnAt;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Notice id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public NoticeKind getKind() {
        return this.kind;
    }

    public Notice kind(NoticeKind kind) {
        this.setKind(kind);
        return this;
    }

    public void setKind(NoticeKind kind) {
        this.kind = kind;
    }

    public NoticeAudience getAudience() {
        return this.audience;
    }

    public Notice audience(NoticeAudience audience) {
        this.setAudience(audience);
        return this;
    }

    public void setAudience(NoticeAudience audience) {
        this.audience = audience;
    }

    public String getTitleAr() {
        return this.titleAr;
    }

    public Notice titleAr(String titleAr) {
        this.setTitleAr(titleAr);
        return this;
    }

    public void setTitleAr(String titleAr) {
        this.titleAr = titleAr;
    }

    public String getTitleEn() {
        return this.titleEn;
    }

    public Notice titleEn(String titleEn) {
        this.setTitleEn(titleEn);
        return this;
    }

    public void setTitleEn(String titleEn) {
        this.titleEn = titleEn;
    }

    public String getBodyAr() {
        return this.bodyAr;
    }

    public Notice bodyAr(String bodyAr) {
        this.setBodyAr(bodyAr);
        return this;
    }

    public void setBodyAr(String bodyAr) {
        this.bodyAr = bodyAr;
    }

    public String getBodyEn() {
        return this.bodyEn;
    }

    public Notice bodyEn(String bodyEn) {
        this.setBodyEn(bodyEn);
        return this;
    }

    public void setBodyEn(String bodyEn) {
        this.bodyEn = bodyEn;
    }

    public Instant getPublishedAt() {
        return this.publishedAt;
    }

    public Notice publishedAt(Instant publishedAt) {
        this.setPublishedAt(publishedAt);
        return this;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getPublishedBy() {
        return this.publishedBy;
    }

    public Notice publishedBy(String publishedBy) {
        this.setPublishedBy(publishedBy);
        return this;
    }

    public void setPublishedBy(String publishedBy) {
        this.publishedBy = publishedBy;
    }

    public LocalDate getLastDay() {
        return this.lastDay;
    }

    public Notice lastDay(LocalDate lastDay) {
        this.setLastDay(lastDay);
        return this;
    }

    public void setLastDay(LocalDate lastDay) {
        this.lastDay = lastDay;
    }

    public Instant getWithdrawnAt() {
        return this.withdrawnAt;
    }

    public Notice withdrawnAt(Instant withdrawnAt) {
        this.setWithdrawnAt(withdrawnAt);
        return this;
    }

    public void setWithdrawnAt(Instant withdrawnAt) {
        this.withdrawnAt = withdrawnAt;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Notice)) {
            return false;
        }
        return getId() != null && getId().equals(((Notice) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Notice{" +
            "id=" + getId() +
            ", kind='" + getKind() + "'" +
            ", audience='" + getAudience() + "'" +
            ", titleAr='" + getTitleAr() + "'" +
            ", titleEn='" + getTitleEn() + "'" +
            ", bodyAr='" + getBodyAr() + "'" +
            ", bodyEn='" + getBodyEn() + "'" +
            ", publishedAt='" + getPublishedAt() + "'" +
            ", publishedBy='" + getPublishedBy() + "'" +
            ", lastDay='" + getLastDay() + "'" +
            ", withdrawnAt='" + getWithdrawnAt() + "'" +
            "}";
    }
}
