package com.remotiex.clinicos.service.dto;

import com.remotiex.clinicos.domain.enumeration.MessageChannel;
import com.remotiex.clinicos.domain.enumeration.MessageStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * A DTO for the {@link com.remotiex.clinicos.domain.ClinicMessage} entity.
 */
@Schema(description = "FR-31: every outbound message is a metered row.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClinicMessageDTO implements Serializable {

    private Long id;

    @NotNull
    private MessageChannel channel;

    @NotNull
    @Size(max = 40)
    private String purpose;

    @NotNull
    @Size(max = 20)
    private String toPhone;

    @Size(max = 60)
    private String templateKey;

    @Lob
    private String paramsJson;

    @NotNull
    private MessageStatus status;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal cost;

    @NotNull
    private ClinicDTO clinic;

    private BookingDTO booking;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MessageChannel getChannel() {
        return channel;
    }

    public void setChannel(MessageChannel channel) {
        this.channel = channel;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getToPhone() {
        return toPhone;
    }

    public void setToPhone(String toPhone) {
        this.toPhone = toPhone;
    }

    public String getTemplateKey() {
        return templateKey;
    }

    public void setTemplateKey(String templateKey) {
        this.templateKey = templateKey;
    }

    public String getParamsJson() {
        return paramsJson;
    }

    public void setParamsJson(String paramsJson) {
        this.paramsJson = paramsJson;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public ClinicDTO getClinic() {
        return clinic;
    }

    public void setClinic(ClinicDTO clinic) {
        this.clinic = clinic;
    }

    public BookingDTO getBooking() {
        return booking;
    }

    public void setBooking(BookingDTO booking) {
        this.booking = booking;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClinicMessageDTO)) {
            return false;
        }

        ClinicMessageDTO clinicMessageDTO = (ClinicMessageDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, clinicMessageDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClinicMessageDTO{" +
            "id=" + getId() +
            ", channel='" + getChannel() + "'" +
            ", purpose='" + getPurpose() + "'" +
            ", toPhone='" + getToPhone() + "'" +
            ", templateKey='" + getTemplateKey() + "'" +
            ", paramsJson='" + getParamsJson() + "'" +
            ", status='" + getStatus() + "'" +
            ", cost=" + getCost() +
            ", clinic=" + getClinic() +
            ", booking=" + getBooking() +
            "}";
    }
}
