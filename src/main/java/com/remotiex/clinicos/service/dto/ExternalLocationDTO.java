package com.remotiex.clinicos.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.ExternalLocation} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ExternalLocationDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 120)
    private String name;

    @Size(max = 120)
    private String area;

    @NotNull
    private UserProfileDTO ownerProfile;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public UserProfileDTO getOwnerProfile() {
        return ownerProfile;
    }

    public void setOwnerProfile(UserProfileDTO ownerProfile) {
        this.ownerProfile = ownerProfile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ExternalLocationDTO)) {
            return false;
        }

        ExternalLocationDTO externalLocationDTO = (ExternalLocationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, externalLocationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ExternalLocationDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", area='" + getArea() + "'" +
            ", ownerProfile=" + getOwnerProfile() +
            "}";
    }
}
