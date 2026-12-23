package tn.enit.touroperateur.booking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;


@Entity
@Table(name = "bookings")
public class Booking {

    private static final int REASON_MAX = 2000;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "booking_id_generator")
    @SequenceGenerator(name = "booking_id_generator", sequenceName = "booking_id_seq", allocationSize = 1)
    private Long booking_id;

    @NotNull(message = "Hotel id required")
    private String hotelId;

    @NotNull(message = "Flight id required")
    private String flightId;

    @NotNull(message = "Amount required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be positive")
    private BigDecimal amount;

    @NotNull(message = "Status required")
    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.PENDING;

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Integer nombreChambres;
    private Integer nombrePersonnes;
    private String typeChambre;
    private Integer nombreSieges;
    private String compte;

    
    private String hotelReservationId;
    private String flightReservationId;
    private String paymentId;

    @Column(length = REASON_MAX)
    private String failureReason;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    
    @Version
    private long version;


    // Getters and Setters
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate v) { this.dateDebut = v; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate v) { this.dateFin = v; }
    public Integer getNombreChambres() { return nombreChambres; }
    public void setNombreChambres(Integer v) { this.nombreChambres = v; }
    public Integer getNombrePersonnes() { return nombrePersonnes; }
    public void setNombrePersonnes(Integer v) { this.nombrePersonnes = v; }
    public String getTypeChambre() { return typeChambre; }
    public void setTypeChambre(String v) { this.typeChambre = v; }
    public Integer getNombreSieges() { return nombreSieges; }
    public void setNombreSieges(Integer v) { this.nombreSieges = v; }
    public String getCompte() { return compte; }
    public void setCompte(String v) { this.compte = v; }
    public Long getId() { return booking_id; }
    public void setId(Long id) { this.booking_id = id; }

    public String getHotelId() { return hotelId; }
    public void setHotelId(String hotelId) { this.hotelId = hotelId; }

    public String getFlightId() { return flightId; }
    public void setFlightId(String flightId) { this.flightId = flightId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public String getHotelReservationId() { return hotelReservationId; }
    public void setHotelReservationId(String hotelReservationId) { this.hotelReservationId = hotelReservationId; }

    public String getFlightReservationId() { return flightReservationId; }
    public void setFlightReservationId(String flightReservationId) { this.flightReservationId = flightReservationId; }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) {
        this.failureReason = (failureReason == null || failureReason.length() <= REASON_MAX)
                ? failureReason : failureReason.substring(0, REASON_MAX);
    }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
}