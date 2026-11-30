package mx.edu.utez.parkalertapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/** Estacionamiento o espacio publicado (cochera privada o lugar en calle). */
@Entity
@Table(name = "estacionamientos")
public class Parking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 120)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "parking_type", nullable = false, length = 10)
    private ParkingType parkingType;

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_type", nullable = false, length = 15)
    private BillingType billingType;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "total_spots", nullable = false)
    private int totalSpots;

    @Column(name = "available_spots", nullable = false)
    private int availableSpots;

    @Column(name = "is_open", nullable = false)
    private boolean open = true;

    @Column(nullable = false)
    private double lat;

    @Column(nullable = false)
    private double lng;

    @Column(name = "reference_note", length = 400)
    private String reference;

    /** "Libre ahora", "En 3 min"... (lugares en calle) */
    @Column(name = "availability_label", length = 40)
    private String availabilityLabel;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = Instant.now();
    }

    public boolean isStreet() {
        return parkingType == ParkingType.CALLE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public ParkingType getParkingType() { return parkingType; }
    public void setParkingType(ParkingType parkingType) { this.parkingType = parkingType; }
    public BillingType getBillingType() { return billingType; }
    public void setBillingType(BillingType billingType) { this.billingType = billingType; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getTotalSpots() { return totalSpots; }
    public void setTotalSpots(int totalSpots) { this.totalSpots = totalSpots; }
    public int getAvailableSpots() { return availableSpots; }
    public void setAvailableSpots(int availableSpots) { this.availableSpots = availableSpots; }
    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }
    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getAvailabilityLabel() { return availabilityLabel; }
    public void setAvailabilityLabel(String availabilityLabel) { this.availabilityLabel = availabilityLabel; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
