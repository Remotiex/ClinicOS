package com.remotiex.clinicos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A line on a visit (FR-44 mid-visit additions). Price frozen at add time.
 */
@Schema(description = "A line on a visit (FR-44 mid-visit additions). Price frozen at add time.")
@Entity
@Table(name = "booking_line")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BookingLine implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "price_at_time", precision = 21, scale = 2, nullable = false)
    private BigDecimal priceAtTime;

    @DecimalMin(value = "0")
    @Column(name = "discount", precision = 21, scale = 2)
    private BigDecimal discount;

    @Size(max = 255)
    @Column(name = "discount_reason", length = 255)
    private String discountReason;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "client_id", length = 36, unique = true)
    private UUID clientId;

    /**
     * The price-list price, when the owner or the doctor charged another one. Empty otherwise.
     */
    @Schema(description = "The price-list price, when the owner or the doctor charged another one. Empty otherwise.")
    @DecimalMin(value = "0")
    @Column(name = "list_price", precision = 21, scale = 2)
    private BigDecimal listPrice;

    @Size(max = 255)
    @Column(name = "price_reason", length = 255)
    private String priceReason;

    @ManyToOne(optional = false)
    @NotNull
    private Clinic clinic;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(
        value = { "clinic", "shiftInstance", "profile", "account", "visitTypeService", "parentBooking", "policyVersion" },
        allowSetters = true
    )
    private Booking booking;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "clinic", "doctorMember" }, allowSetters = true)
    private ServiceItem serviceItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "internalUser" }, allowSetters = true)
    private UserProfile addedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public BookingLine id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPriceAtTime() {
        return this.priceAtTime;
    }

    public BookingLine priceAtTime(BigDecimal priceAtTime) {
        this.setPriceAtTime(priceAtTime);
        return this;
    }

    public void setPriceAtTime(BigDecimal priceAtTime) {
        this.priceAtTime = priceAtTime;
    }

    public BigDecimal getDiscount() {
        return this.discount;
    }

    public BookingLine discount(BigDecimal discount) {
        this.setDiscount(discount);
        return this;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public String getDiscountReason() {
        return this.discountReason;
    }

    public BookingLine discountReason(String discountReason) {
        this.setDiscountReason(discountReason);
        return this;
    }

    public void setDiscountReason(String discountReason) {
        this.discountReason = discountReason;
    }

    public UUID getClientId() {
        return this.clientId;
    }

    public BookingLine clientId(UUID clientId) {
        this.setClientId(clientId);
        return this;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public BigDecimal getListPrice() {
        return this.listPrice;
    }

    public BookingLine listPrice(BigDecimal listPrice) {
        this.setListPrice(listPrice);
        return this;
    }

    public void setListPrice(BigDecimal listPrice) {
        this.listPrice = listPrice;
    }

    public String getPriceReason() {
        return this.priceReason;
    }

    public BookingLine priceReason(String priceReason) {
        this.setPriceReason(priceReason);
        return this;
    }

    public void setPriceReason(String priceReason) {
        this.priceReason = priceReason;
    }

    public Clinic getClinic() {
        return this.clinic;
    }

    public void setClinic(Clinic clinic) {
        this.clinic = clinic;
    }

    public BookingLine clinic(Clinic clinic) {
        this.setClinic(clinic);
        return this;
    }

    public Booking getBooking() {
        return this.booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public BookingLine booking(Booking booking) {
        this.setBooking(booking);
        return this;
    }

    public ServiceItem getServiceItem() {
        return this.serviceItem;
    }

    public void setServiceItem(ServiceItem serviceItem) {
        this.serviceItem = serviceItem;
    }

    public BookingLine serviceItem(ServiceItem serviceItem) {
        this.setServiceItem(serviceItem);
        return this;
    }

    public UserProfile getAddedBy() {
        return this.addedBy;
    }

    public void setAddedBy(UserProfile userProfile) {
        this.addedBy = userProfile;
    }

    public BookingLine addedBy(UserProfile userProfile) {
        this.setAddedBy(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BookingLine)) {
            return false;
        }
        return getId() != null && getId().equals(((BookingLine) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BookingLine{" +
            "id=" + getId() +
            ", priceAtTime=" + getPriceAtTime() +
            ", discount=" + getDiscount() +
            ", discountReason='" + getDiscountReason() + "'" +
            ", clientId='" + getClientId() + "'" +
            ", listPrice=" + getListPrice() +
            ", priceReason='" + getPriceReason() + "'" +
            "}";
    }
}
