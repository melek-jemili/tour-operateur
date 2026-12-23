package tn.enit.touroperateur.vol.entity;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "reservation_vol")
public class ReservationVol {

    // Identifiant interne : il n'apparait pas dans le JSON.
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "vol_generator")
    @SequenceGenerator(name = "vol_generator", sequenceName = "vol_seq",
            initialValue = 100, allocationSize = 1)
    @JsonIgnore
    private Long id;

    // Le client peut lire la reference, mais ne peut pas la choisir.
    @Column(unique = true)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String reference;

    @NotBlank(message = "Le numero de vol est obligatoire")
    @Size(max = 255, message = "Le numero de vol ne doit pas depasser 255 caracteres")
    private String numeroVol;

    @NotNull(message = "Le nombre de sieges est obligatoire")
    @Min(value = 1, message = "Le nombre de sieges doit etre au moins egal a 1")
    private Integer nombreSieges;

    // Date du vol sans heure. Les anciennes reservations peuvent rester sans date.
    @Column(name = "date_vol")
    private LocalDate dateVol;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getNumeroVol() { return numeroVol; }
    public void setNumeroVol(String numeroVol) { this.numeroVol = numeroVol; }

    public Integer getNombreSieges() { return nombreSieges; }
    public void setNombreSieges(Integer nombreSieges) { this.nombreSieges = nombreSieges; }

    public LocalDate getDateVol() { return dateVol; }
    public void setDateVol(LocalDate dateVol) { this.dateVol = dateVol; }
}
