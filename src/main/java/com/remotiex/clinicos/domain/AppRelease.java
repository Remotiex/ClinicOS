package com.remotiex.clinicos.domain;

import com.remotiex.clinicos.domain.enumeration.AppPlatform;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Which versions of the app may still be used on one platform. No row, or an empty version: no limit.
 */
@Schema(description = "Which versions of the app may still be used on one platform. No row, or an empty version: no limit.")
@Entity
@Table(name = "app_release")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AppRelease implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "platform", nullable = false, unique = true)
    private AppPlatform platform;

    /**
     * Anything older must be updated before it can be used.
     */
    @Schema(description = "Anything older must be updated before it can be used.")
    @Size(max = 20)
    @Column(name = "oldest_version", length = 20)
    private String oldestVersion;

    /**
     * Anything older is told about it.
     */
    @Schema(description = "Anything older is told about it.")
    @Size(max = 20)
    @Column(name = "newest_version", length = 20)
    private String newestVersion;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public AppRelease id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AppPlatform getPlatform() {
        return this.platform;
    }

    public AppRelease platform(AppPlatform platform) {
        this.setPlatform(platform);
        return this;
    }

    public void setPlatform(AppPlatform platform) {
        this.platform = platform;
    }

    public String getOldestVersion() {
        return this.oldestVersion;
    }

    public AppRelease oldestVersion(String oldestVersion) {
        this.setOldestVersion(oldestVersion);
        return this;
    }

    public void setOldestVersion(String oldestVersion) {
        this.oldestVersion = oldestVersion;
    }

    public String getNewestVersion() {
        return this.newestVersion;
    }

    public AppRelease newestVersion(String newestVersion) {
        this.setNewestVersion(newestVersion);
        return this;
    }

    public void setNewestVersion(String newestVersion) {
        this.newestVersion = newestVersion;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AppRelease)) {
            return false;
        }
        return getId() != null && getId().equals(((AppRelease) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AppRelease{" +
            "id=" + getId() +
            ", platform='" + getPlatform() + "'" +
            ", oldestVersion='" + getOldestVersion() + "'" +
            ", newestVersion='" + getNewestVersion() + "'" +
            "}";
    }
}
