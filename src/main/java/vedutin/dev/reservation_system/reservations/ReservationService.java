package vedutin.dev.reservation_system.reservations;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;
import vedutin.dev.reservation_system.reservations.availability.ReservationAvailabilityService;

import java.time.LocalDate;
import java.util.*;

@Service
public class ReservationService {
    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);
    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final ReservationAvailabilityService reservationAvailabilityService;

    public ReservationService(ReservationRepository reservationRepository, ReservationMapper reservationMapper, ReservationAvailabilityService reservationAvailabilityService) {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
        this.reservationAvailabilityService = reservationAvailabilityService;
    }


    public Reservation getReservationById(Long id){
        if(!reservationRepository.existsById(id)){
            throw new NoSuchElementException("Not found reservation by id  "+ id);
        }
        else{
            ReservationEntity entity = reservationRepository.findById(id).orElseThrow(() ->
                    new EntityNotFoundException("Not found entity with id" + id));
            return reservationMapper.toDomainReservation(entity);
        }
    }
    public List<Reservation> getAllReservations(ReservationSearchFilter filter){
        int pageSize = filter.pageSize() != null ? filter.pageSize() : 10;
        int pageNumber = filter.pageNumber() != null ? filter.pageNumber() : 0;
        Pageable pageable = Pageable.ofSize(pageSize).withPage(pageNumber);
        List<ReservationEntity> allEntities = reservationRepository.searchAllByFilter(filter.roomId(),
                filter.userId(),
                pageable);
        return allEntities.stream().map(it -> reservationMapper.toDomainReservation(it)
        ).toList();

    }

    public Reservation createReservation(Reservation reservation){
        if(reservation.status() != null){
            throw new IllegalArgumentException("status should be empty ");
        }
        if(reservation.endDate().isBefore(reservation.startDate()) || reservation.startDate().isEqual(reservation.endDate())){
            throw new IllegalArgumentException("start date cannot be before end date or equal");
        }
//        ReservationEntity entityToSave = new ReservationEntity(
//                null,
//                reservation.userId(),
//                reservation.roomId(),
//                reservation.startDate(),
//                reservation.endDate(),
//                ReservationStatus.PENDING
//        );
        ReservationEntity entityToSave = reservationMapper.toEntityReservation(reservation);
        entityToSave.setStatus(ReservationStatus.PENDING);

        ReservationEntity newReservation = reservationRepository.save(entityToSave);
        return reservationMapper.toDomainReservation(newReservation);
    }

    @Transactional
    public void cancelReservation(Long id) {
        ReservationEntity reservationForDelete = reservationMapper.toEntityReservation(getReservationById(id));
        var reservation = reservationRepository.findById(id).orElseThrow(()
                -> new EntityNotFoundException("Reservation with this id does not exist"));
        if(reservation.getStatus().equals(ReservationStatus.APPROVED)){
            throw new IllegalArgumentException("cant cancel approved reservation, contact manager");
        }
        if(reservation.getStatus().equals(ReservationStatus.CANCELLED)){
            throw new IllegalArgumentException("already cancelled");
        }
        reservationRepository.setStatus(id, ReservationStatus.CANCELLED);
        log.info("cancelled successfully id = {}", id);

    }

    public Reservation updateReservation(Long id, Reservation reservationForUpdate) {
        ReservationEntity entityForUpdate = reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reservation with this id does not exist"));

        if(entityForUpdate.getStatus() != ReservationStatus.PENDING){
            throw new IllegalStateException("Cannot modify reservation: status"+entityForUpdate.getStatus());
        }
        if(reservationForUpdate.endDate().isBefore(reservationForUpdate.startDate()) || reservationForUpdate.startDate().isEqual(reservationForUpdate.endDate())){
            throw new IllegalArgumentException("start date cannot be before end date or equal");
        }
        ReservationEntity updatedReservation = reservationMapper.toEntityReservation(reservationForUpdate);
        updatedReservation.setId(entityForUpdate.getId());
        updatedReservation.setStatus(ReservationStatus.PENDING);
        reservationRepository.save(updatedReservation);
        return reservationMapper.toDomainReservation(updatedReservation);

    }

    public Reservation approveReservation(Long id) {
        ReservationEntity reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reservation with this id does not exist"));

        if(reservation.getStatus() != ReservationStatus.PENDING){
            throw new IllegalStateException("Cannot modify reservation: status "+reservation.getStatus());
        }
        boolean isConflict = reservationAvailabilityService.isReservationAvailable(reservation.getRoomId(), reservation.getStartDate(), reservation.getEndDate());
        if(isConflict){
            throw new IllegalStateException("Cannot approve reservation because of conflict ");
        }
        reservation.setStatus(ReservationStatus.APPROVED);
        reservationRepository.save(reservation);
        return reservationMapper.toDomainReservation(reservation);

    }



}
