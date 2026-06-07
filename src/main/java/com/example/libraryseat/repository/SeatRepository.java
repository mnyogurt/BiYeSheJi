package com.example.libraryseat.repository;

import com.example.libraryseat.model.Seat;
import com.example.libraryseat.model.SeatStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByFloor(Integer floor);

    List<Seat> findByAreaContainingIgnoreCase(String area);

    List<Seat> findByStatus(SeatStatus status);

    long countByStatus(SeatStatus status);

    boolean existsByCode(String code);
}
