package com.example.libraryseat.repository;

import com.example.libraryseat.model.Reservation;
import com.example.libraryseat.model.ReservationStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @EntityGraph(attributePaths = "seat")
    List<Reservation> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "seat")
    List<Reservation> findByStudentNoOrderByIdDesc(String studentNo);

    @Override
    @EntityGraph(attributePaths = "seat")
    Optional<Reservation> findById(Long id);

    boolean existsBySeatIdAndStatusIn(Long seatId, List<ReservationStatus> statuses);
}
