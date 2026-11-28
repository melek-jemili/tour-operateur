package tn.enit.touroperateur.hotel.entity;


import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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


@Entity
@Table(name = "hotel_db")
public class ReservationHotel {

    @Id 
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "hotel_id_generator")
    @SequenceGenerator(name = "hotel_id_generator", sequenceName = "hotel_id_seq", allocationSize = 1)
    private Long hotel_id;

    @Column(unique = true)  
    private String reference;

    @NotBlank(message = "Hotel name required")
    private String nomHotel;

    @NotNull(message = "Room type required")
    @Enumerated(EnumType.STRING)
    private TypeChambre chambre;

    @Min(value = 1, message = "Number of rooms must be a positive integer")
    private int nombreChambres;
    

    // Getters and Setters
    public Long getId() { return hotel_id; }
    public void setId(Long id) { this.hotel_id = id; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getNomHotel() { return nomHotel; }
    public void setNomHotel(String nomHotel) { this.nomHotel = nomHotel; }

    public Integer getNombreChambres() { return nombreChambres; }
    public void setNombreChambres(Integer nombreChambres) { this.nombreChambres = nombreChambres; }

    public TypeChambre getTypeChambre() { return chambre; }
    public void setTypeChambre(TypeChambre typeChambre) { this.chambre = typeChambre; }
}