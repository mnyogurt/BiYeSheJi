package com.example.libraryseat.controller;

import com.example.libraryseat.model.Reservation;
import com.example.libraryseat.service.ReservationService;
import com.example.libraryseat.service.SeatService;
import com.example.libraryseat.web.LoginUser;
import com.example.libraryseat.web.SessionKeys;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final SeatService seatService;

    public ReservationController(ReservationService reservationService, SeatService seatService) {
        this.reservationService = reservationService;
        this.seatService = seatService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String studentNo, Model model, HttpSession session) {
        LoginUser currentUser = currentUser(session);
        String queryStudentNo = currentUser.isAdmin() ? studentNo : currentUser.getStudentNo();
        model.addAttribute("studentNo", queryStudentNo);
        model.addAttribute("reservations",
                queryStudentNo == null || queryStudentNo.isBlank()
                        ? reservationService.listAll()
                        : reservationService.findByStudentNo(queryStudentNo));
        return "reservations/list";
    }

    @GetMapping("/new/{seatId}")
    public String reserveForm(@PathVariable Long seatId,
                              Model model,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        if (!currentUser(session).isStudent()) {
            redirectAttributes.addFlashAttribute("error", "只有学生账号可以预约座位");
            return "redirect:/seats";
        }
        model.addAttribute("seat", seatService.get(seatId));
        model.addAttribute("startTime", LocalDateTime.now().withSecond(0).withNano(0));
        model.addAttribute("endTime", LocalDateTime.now().plusHours(2).withSecond(0).withNano(0));
        return "reservations/form";
    }

    @PostMapping
    public String reserve(@RequestParam Long seatId,
                          @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime startTime,
                          @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endTime,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        try {
            LoginUser currentUser = currentUser(session);
            if (!currentUser.isStudent()) {
                throw new IllegalArgumentException("只有学生账号可以预约座位");
            }
            reservationService.reserve(seatId, currentUser.getRealName(), currentUser.getStudentNo(), startTime, endTime);
            redirectAttributes.addFlashAttribute("success", "预约成功");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/reservations/new/" + seatId;
        }
        return "redirect:/reservations";
    }

    @PostMapping("/{id}/check-in")
    public String checkIn(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!canOperate(id, session, redirectAttributes)) {
            return "redirect:/reservations";
        }
        return runAction(() -> reservationService.checkIn(id), "签到成功", redirectAttributes);
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!canOperate(id, session, redirectAttributes)) {
            return "redirect:/reservations";
        }
        return runAction(() -> reservationService.cancel(id), "预约已取消", redirectAttributes);
    }

    @PostMapping("/{id}/finish")
    public String finish(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!canOperate(id, session, redirectAttributes)) {
            return "redirect:/reservations";
        }
        return runAction(() -> reservationService.finish(id), "退座成功", redirectAttributes);
    }

    private LoginUser currentUser(HttpSession session) {
        return (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
    }

    private boolean canOperate(Long reservationId, HttpSession session, RedirectAttributes redirectAttributes) {
        LoginUser currentUser = currentUser(session);
        if (currentUser.isAdmin()) {
            return true;
        }
        Reservation reservation = reservationService.get(reservationId);
        if (currentUser.getStudentNo() != null && currentUser.getStudentNo().equals(reservation.getStudentNo())) {
            return true;
        }
        redirectAttributes.addFlashAttribute("error", "只能操作自己的预约记录");
        return false;
    }

    private String runAction(Runnable action, String successMessage, RedirectAttributes redirectAttributes) {
        try {
            action.run();
            redirectAttributes.addFlashAttribute("success", successMessage);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/reservations";
    }
}
