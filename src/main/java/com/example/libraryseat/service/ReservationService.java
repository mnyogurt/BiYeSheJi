package com.example.libraryseat.service;

import com.example.libraryseat.model.Reservation;
import com.example.libraryseat.model.ReservationStatus;
import com.example.libraryseat.model.Seat;
import com.example.libraryseat.model.SeatStatus;
import com.example.libraryseat.repository.ReservationRepository;
import com.example.libraryseat.repository.SeatRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private static final List<ReservationStatus> ACTIVE_STATUSES = List.of(
            ReservationStatus.RESERVED,
            ReservationStatus.CHECKED_IN
    );

    private final ReservationRepository reservationRepository;
    private final SeatRepository seatRepository;

    public ReservationService(ReservationRepository reservationRepository, SeatRepository seatRepository) {
        this.reservationRepository = reservationRepository;
        this.seatRepository = seatRepository;
    }

    public List<Reservation> listAll() {
        return reservationRepository.findAllByOrderByIdDesc();
    }

    public List<Reservation> findByStudentNo(String studentNo) {
        return reservationRepository.findByStudentNoOrderByIdDesc(studentNo);
    }

    public Reservation get(Long reservationId) {
        return getReservation(reservationId);
    }

    @Transactional
    public Reservation reserve(Long seatId, String studentName, String studentNo,
                               LocalDateTime startTime, LocalDateTime endTime) {
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new IllegalArgumentException("座位不存在"));
        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new IllegalArgumentException("该座位当前不可预约");
        }
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("结束时间必须晚于开始时间");
        }
        if (reservationRepository.existsBySeatIdAndStatusIn(seatId, ACTIVE_STATUSES)) {
            throw new IllegalArgumentException("该座位已有未完成预约");
        }

        Reservation reservation = new Reservation();
        reservation.setSeat(seat);
        reservation.setStudentName(studentName);
        reservation.setStudentNo(studentNo);
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setStatus(ReservationStatus.RESERVED);

        seat.setStatus(SeatStatus.RESERVED);
        seatRepository.save(seat);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void checkIn(Long reservationId) {
        Reservation reservation = getReservation(reservationId);
        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new IllegalArgumentException("只有已预约记录可以签到");
        }
        reservation.setStatus(ReservationStatus.CHECKED_IN);
        reservation.setCheckInTime(LocalDateTime.now());
        reservation.getSeat().setStatus(SeatStatus.OCCUPIED);
        reservationRepository.save(reservation);
    }

    @Transactional
    public void cancel(Long reservationId) {
        Reservation reservation = getReservation(reservationId);
        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new IllegalArgumentException("只有未签到预约可以取消");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setFinishTime(LocalDateTime.now());
        reservation.getSeat().setStatus(SeatStatus.AVAILABLE);
        reservationRepository.save(reservation);
    }

    @Transactional
    public void finish(Long reservationId) {
        Reservation reservation = getReservation(reservationId);
        if (reservation.getStatus() != ReservationStatus.CHECKED_IN) {
            throw new IllegalArgumentException("只有使用中的预约可以退座");
        }
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setFinishTime(LocalDateTime.now());
        reservation.getSeat().setStatus(SeatStatus.AVAILABLE);
        reservationRepository.save(reservation);
    }

    private Reservation getReservation(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("预约记录不存在"));
    }
}
