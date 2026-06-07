package com.example.libraryseat.service;

import com.example.libraryseat.model.Seat;
import com.example.libraryseat.model.SeatStatus;
import com.example.libraryseat.repository.SeatRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class SeatService {

    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    public List<Seat> search(Integer floor, String area, SeatStatus status) {
        return seatRepository.findAll().stream()
                .filter(seat -> floor == null || floor.equals(seat.getFloor()))
                .filter(seat -> !StringUtils.hasText(area)
                        || seat.getArea().toLowerCase().contains(area.trim().toLowerCase()))
                .filter(seat -> status == null || status == seat.getStatus())
                .toList();
    }

    public Seat get(Long id) {
        return seatRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("座位不存在"));
    }

    @Transactional
    public Seat save(Seat seat) {
        if (seat.getId() == null && seatRepository.existsByCode(seat.getCode())) {
            throw new IllegalArgumentException("座位编号已存在");
        }
        return seatRepository.save(seat);
    }

    public long countByStatus(SeatStatus status) {
        return seatRepository.countByStatus(status);
    }

    public long countAll() {
        return seatRepository.count();
    }
}
