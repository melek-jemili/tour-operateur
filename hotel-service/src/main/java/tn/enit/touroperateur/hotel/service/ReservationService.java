package tn.enit.touroperateur.hotel.service;

import java.time.LocalDate;

import java.util.List;

import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import tn.enit.touroperateur.hotel.DTO.ReservationRequest;
import tn.enit.touroperateur.hotel.DTO.ReservationResponse;
import tn.enit.touroperateur.hotel.entity.Hotel;
import tn.enit.touroperateur.hotel.entity.Reservation;
import tn.enit.touroperateur.hotel.repository.HotelRepository;
import tn.enit.touroperateur.hotel.repository.ReservationRepository;

@ApplicationScoped
public class ReservationService {


    @Inject
    ReservationRepository reservationRepository;

    @Inject
    HotelRepository hotelRepository;

    @Transactional
    public ReservationResponse create(ReservationRequest request, String cle) {
        verifierPeriode(request.dateDebut(), request.dateFin());

        // Verrou sur la catégorie : les réservations concurrentes passent l'une après l'autre
        Hotel hotel = hotelRepository.findByReferenceForUpdate(request.hotelReference());
        if (hotel == null) {
            throw new NotFoundException("Hotel not found : " + request.hotelReference());
        }
        if (cle != null) {
            Reservation deja = reservationRepository.find("cle", cle).firstResult();
            if (deja != null) {
                return ReservationResponse.from(deja);
            }
        }
        if (hotel.getTypeChambre() != request.typeChambre()) {
            throw new BadRequestException(
                    "Room type " + request.typeChambre() + " does not match " + request.hotelReference());
        }       

        verifierCapacite(hotel.getCapacity(), request.nombreChambres());
        verifierDisponibilite(hotel, request.dateDebut(), request.dateFin(), request.nombreChambres(), null);

        Reservation reservation = request.toEntity(hotel);
        reservation.setCle(cle);
        reservationRepository.persist(reservation);
        reservation.setReference("RES-" + reservation.getId());
        return ReservationResponse.from(reservation);
    }

    @Transactional
    public void cancelByKey(String cle) {
        reservationRepository.delete("cle", cle);
    }

    public ReservationResponse find(String reference) {
        return ReservationResponse.from(findEntity(reference));
    }

    public List<ReservationResponse> listAll(int page, int size) {
        return reservationRepository.findAllSorted()
                .page(Page.of(page, size))
                .list()
                .stream()
                .map(ReservationResponse::from)
                .toList();
    }

    @Transactional 
    public ReservationResponse update(String reference, ReservationRequest request) {
        Reservation reservation = findEntity(reference);
        verifierPeriode(request.dateDebut(), request.dateFin());

        Hotel hotel = reservation.getHotel();
        verifierCapacite(hotel.getCapacity(), request.nombreChambres());
        verifierDisponibilite(hotel, request.dateDebut(), request.dateFin(), request.nombreChambres(), reservation);

        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setNombreChambres(request.nombreChambres());
        reservation.setTypeChambre(request.typeChambre());

        return ReservationResponse.from(reservation);
    }

    @Transactional
    public void delete(String reference) {
        reservationRepository.delete(findEntity(reference)); 
    }

    private Reservation findEntity(String reference) {
        Reservation reservation = reservationRepository.findByReference(reference);
        if (reservation == null) {
            throw new NotFoundException("Reservation not found : " + reference);
        }
        return reservation;
    }

    private void verifierPeriode(LocalDate debut, LocalDate fin) {
        if (!fin.isAfter(debut)) {
            throw new ClientErrorException(
            "End date must be after start date", Response.Status.CONFLICT);
        }
    }

    private void verifierCapacite(int chambresDisponibles, int chambresDemandees) {
        if (chambresDemandees > chambresDisponibles) {
            throw new ClientErrorException(
                    "Not enough rooms : requested " + chambresDemandees + ", only "
                            + chambresDisponibles + " room(s) available",
                    Response.Status.CONFLICT);
        }
    }

        private void verifierDisponibilite(Hotel hotel, LocalDate debut, LocalDate fin, int demandees,
            Reservation aIgnorer) {
    
        List<Reservation> existantes = reservationRepository.findOverlapping(hotel, debut, fin)
                .stream()
                .filter(e -> aIgnorer == null || !e.getId().equals(aIgnorer.getId()))
                .toList();

        for (LocalDate nuit = debut; nuit.isBefore(fin); nuit = nuit.plusDays(1)) {
            int reservees = 0;
            for (Reservation e : existantes) {
                boolean couvreLaNuit = !nuit.isBefore(e.getDateDebut()) && nuit.isBefore(e.getDateFin());
                if (couvreLaNuit) {
                    reservees += e.getNombreChambres();
                }
            }
            int disponibles = hotel.getNombreChambres() - reservees;
            if (demandees > disponibles) {
                throw new ClientErrorException(
                        "Not enough rooms on " + nuit + " : " + disponibles + " available, " + demandees + " requested",
                        Response.Status.CONFLICT);
            }
        }
    }
}