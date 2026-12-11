package vedutin.dev.reservation_system.reservations;

import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {
    Reservation toDomainReservation(ReservationEntity entity){
        return new Reservation(entity.getId(), entity.getUserId(), entity.getRoomId(),
                entity.getStartDate(),entity.getEndDate(),entity.getStatus());
    }

    ReservationEntity toEntityReservation(Reservation reservation){
        return new ReservationEntity(reservation.id(), reservation.userId(), reservation.roomId(),
                reservation.startDate(),reservation.endDate(),reservation.status());
    }
}
