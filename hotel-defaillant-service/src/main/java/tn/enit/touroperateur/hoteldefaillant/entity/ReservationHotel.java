package tn.enit.touroperateur.hoteldefaillant.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservation_hotel")
public class ReservationHotel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "hotel_id_generator")
    @SequenceGenerator(name = "hotel_id_generator", sequenceName = "hotel_seq", initialValue = 100, allocationSize = 1)
    private Long id;

    @Column(unique = true)
    private String reference;

    private String nomHotel;

    private int nombreChambres;

    @Enumerated(EnumType.STRING)
    private TypeChambre typeChambre;

    @JsonIgnore
    public Long getId() { return id; }

    @JsonIgnore
    public void setId(Long id) { this.id = id; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getNomHotel() { return nomHotel; }
    public void setNomHotel(String nomHotel) { this.nomHotel = nomHotel; }

    public int getNombreChambres() { return nombreChambres; }
    public void setNombreChambres(int nombreChambres) { this.nombreChambres = nombreChambres; }

    public TypeChambre getTypeChambre() { return typeChambre; }
    public void setTypeChambre(TypeChambre typeChambre) { this.typeChambre = typeChambre; }
}
