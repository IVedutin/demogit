package vedutin.dev.reservation_system.reservations.availability;

import org.springframework.stereotype.Service;
import vedutin.dev.reservation_system.reservations.ReservationEntity;
import vedutin.dev.reservation_system.reservations.ReservationRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationAvailabilityService {

    private ReservationRepository reservationRepository;

    public ReservationAvailabilityService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }
    public boolean isReservationAvailable(Long roomId,
                                          LocalDate startDate,
                                          LocalDate endDate){
        if(!endDate.isAfter(startDate)){
            throw new IllegalArgumentException("start date cannot be before end date or equal");
        }
        List<ReservationEntity> reservationEntityList = reservationRepository.findAll();
        List<Long> idsOfConflicted = reservationRepository.findConflictReservationIds(roomId,startDate,endDate);
        return !idsOfConflicted.isEmpty();
    }
}
