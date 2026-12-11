package vedutin.dev.reservation_system.reservations;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;


@RestController
@RequestMapping("/reservation")
public class ReservationController {
    private static final Logger log = LoggerFactory.getLogger(ReservationController.class);

    private final ReservationService reservationService;

    @Autowired
    public ReservationController(ReservationRepository reservationRepository, ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable("id") Long id) {
        log.info("called getReservationById id=" + id);
        try {
            return ResponseEntity.status(HttpStatus.OK).body(reservationService.getReservationById(id));
        } catch (NoSuchElementException e) {
            log.error("We have no reservation with id {}", id);
            throw new EntityNotFoundException("Reservation with id "+ id +" not found");
        }
    }

    //@GetMapping("/{roomId}/{userId}/{pageSize}/{pageNumber}")
    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations(
            @RequestParam(name = "roomId",required = false) Long roomId,
            @RequestParam(name = "userId",required = false) Long userId,
            @RequestParam(name = "pageSize", required = false) Integer pageSize,
            @RequestParam(name = "pageNumber",required = false) Integer pageNumber
    ) {
        log.info("called getAllReservations");
        //return reservationService.getAllReservations();
        //return ResponseEntity.ok(reservationService.getAllReservations(roomId,userId,pageSize,pageNumber));
        ReservationSearchFilter filter = new ReservationSearchFilter(roomId,userId, pageSize,pageNumber);
        return ResponseEntity.ok(reservationService.getAllReservations(filter));
    }

    @PostMapping
    public ResponseEntity<Reservation> createReservation(@RequestBody @Valid Reservation reservation) {
        log.info("called createReservation");
        return ResponseEntity.status(201)
                .body(reservationService.createReservation(reservation));
        //return reservationService.createReservation(reservation);
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        log.info("called deleteReservation method id = {}", id);
        reservationService.cancelReservation(id);
        return ResponseEntity.ok().build();


    }

    @PutMapping("/{id}")
    public ResponseEntity<Reservation> updateReservation(@PathVariable Long id,
                                                         @RequestBody @Valid Reservation reservationForUpdate) {
        log.info("called updateReservation method id = {} reservationForUpdate = {}", id, reservationForUpdate);
        Reservation updated = reservationService.updateReservation(id, reservationForUpdate);
        return ResponseEntity.ok(updated);

    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Reservation> approveReservation(@PathVariable Long id) {
        log.info("called approveReservation method id = {} ", id);
        var reservation = reservationService.approveReservation(id);
        return ResponseEntity.ok(reservation);

    }

}
