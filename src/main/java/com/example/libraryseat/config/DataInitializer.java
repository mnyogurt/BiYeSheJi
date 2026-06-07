package com.example.libraryseat.config;

import com.example.libraryseat.model.AppUser;
import com.example.libraryseat.model.Seat;
import com.example.libraryseat.model.SeatStatus;
import com.example.libraryseat.model.UserRole;
import com.example.libraryseat.repository.AppUserRepository;
import com.example.libraryseat.repository.SeatRepository;
import com.example.libraryseat.service.AuthService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SeatRepository seatRepository;
    private final AppUserRepository appUserRepository;
    private final AuthService authService;

    public DataInitializer(SeatRepository seatRepository, AppUserRepository appUserRepository, AuthService authService) {
        this.seatRepository = seatRepository;
        this.appUserRepository = appUserRepository;
        this.authService = authService;
    }

    @Override
    public void run(String... args) {
        initUsers();
        initSeats();
    }

    private void initUsers() {
        if (!appUserRepository.existsByUsername("admin")) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setRealName("系统管理员");
            admin.setPasswordHash(authService.hashPassword("admin123"));
            admin.setRole(UserRole.ADMIN);
            appUserRepository.save(admin);
        }

        if (!appUserRepository.existsByUsername("student")) {
            AppUser student = new AppUser();
            student.setUsername("student");
            student.setRealName("学生用户");
            student.setStudentNo("20240001");
            student.setPasswordHash(authService.hashPassword("123456"));
            student.setRole(UserRole.STUDENT);
            appUserRepository.save(student);
        }
    }

    private void initSeats() {
        if (seatRepository.count() > 0) {
            return;
        }

        List<Seat> seats = new ArrayList<>();
        String[] areas = {"安静自习区", "电子阅览区", "小组讨论区"};
        for (int floor = 1; floor <= 3; floor++) {
            for (int i = 1; i <= 12; i++) {
                Seat seat = new Seat();
                seat.setCode(String.format("%dF-%02d", floor, i));
                seat.setFloor(floor);
                seat.setArea(areas[floor - 1]);
                seat.setStatus(SeatStatus.AVAILABLE);
                seats.add(seat);
            }
        }
        seatRepository.saveAll(seats);
    }
}
