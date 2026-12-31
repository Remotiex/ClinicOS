package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A AuditLog.
 */
@Entity
@Table(name = "audit_log")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AuditLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 60)
    @Column(name = "entity_name", length = 60, nullable = false)
    private String entityName;

    @NotNull
    @Size(max = 40)
    @Column(name = "entity_id", length = 40, nullable = false)
    private String entityId;

    @NotNull
    @Size(max = 40)
    @Column(name = "action", length = 40, nullable = false)
    private String action;

    @Lob
    @Column(name = "before_json")
    private String beforeJson;

    @Lob
    @Column(name = "after_json")
    private String afterJson;

    @NotNull
    @Column(name = "at", nullable = false)
    private Instant at;

    /**
     * Who was signed in. Platform staff have no UserProfile, so actorUser can't name them.
     */
    @Schema(description = "Who was signed in. Platform staff have no UserProfile, so actorUser can't name them.", required = true)
    @NotNull
    @Size(max = 50)
    @Column(name = "actor_login", length = 50, nullable = false)
    private String actorLogin;

    @ManyToOne(fetch = FetchType.LAZY)
    private Clinic clinic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "internalUser" }, allowSetters = true)
    private UserProfile actorUser;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public AuditLog id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEntityName() {
        return this.entityName;
    }

    public AuditLog entityName(String entityName) {
        this.setEntityName(entityName);
        return this;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getEntityId() {
        return this.entityId;
    }

    public AuditLog entityId(String entityId) {
        this.setEntityId(entityId);
        return this;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getAction() {
        return this.action;
    }

    public AuditLog action(String action) {
        this.setAction(action);
        return this;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getBeforeJson() {
        return this.beforeJson;
    }

    public AuditLog beforeJson(String beforeJson) {
        this.setBeforeJson(beforeJson);
        return this;
    }

    public void setBeforeJson(String beforeJson) {
        this.beforeJson = beforeJson;
    }

    public String getAfterJson() {
        return this.afterJson;
    }

    public AuditLog afterJson(String afterJson) {
        this.setAfterJson(afterJson);
        return this;
    }

    public void setAfterJson(String afterJson) {
        this.afterJson = afterJson;
    }

    public Instant getAt() {
        return this.at;
    }

    public AuditLog at(Instant at) {
        this.setAt(at);
        return this;
    }

    public void setAt(Instant at) {
        this.at = at;
    }

    public String getActorLogin() {
        return this.actorLogin;
    }

    public AuditLog actorLogin(String actorLogin) {
        this.setActorLogin(actorLogin);
        return this;
    }

    public void setActorLogin(String actorLogin) {
        this.actorLogin = actorLogin;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public AuditLog clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public UserProfile getActorUser() {
        return this.actorUser;
    }

    public void setActorUser(UserProfile userProfile) {
        this.actorUser = userProfile;
    }

    public AuditLog actorUser(UserProfile userProfile) {
        this.setActorUser(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AuditLog)) {
            return false;
        }
        return getId() != null && getId().equals(((AuditLog) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AuditLog{" +
            "id=" + getId() +
            ", entityName='" + getEntityName() + "'" +
            ", entityId='" + getEntityId() + "'" +
            ", action='" + getAction() + "'" +
            ", beforeJson='" + getBeforeJson() + "'" +
            ", afterJson='" + getAfterJson() + "'" +
            ", at='" + getAt() + "'" +
            ", actorLogin='" + getActorLogin() + "'" +
            "}";
    }
}
