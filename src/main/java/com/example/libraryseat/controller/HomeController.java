package com.example.libraryseat.controller;

import com.example.libraryseat.model.SeatStatus;
import com.example.libraryseat.service.SeatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final SeatService seatService;

    public HomeController(SeatService seatService) {
        this.seatService = seatService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("total", seatService.countAll());
        model.addAttribute("available", seatService.countByStatus(SeatStatus.AVAILABLE));
        model.addAttribute("reserved", seatService.countByStatus(SeatStatus.RESERVED));
        model.addAttribute("occupied", seatService.countByStatus(SeatStatus.OCCUPIED));
        model.addAttribute("maintenance", seatService.countByStatus(SeatStatus.MAINTENANCE));
        return "index";
    }
}
