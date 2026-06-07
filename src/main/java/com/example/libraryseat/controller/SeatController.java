package com.example.libraryseat.controller;

import com.example.libraryseat.model.Seat;
import com.example.libraryseat.model.SeatStatus;
import com.example.libraryseat.service.SeatService;
import com.example.libraryseat.web.LoginUser;
import com.example.libraryseat.web.SessionKeys;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/seats")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Integer floor,
                       @RequestParam(required = false) String area,
                       @RequestParam(required = false) SeatStatus status,
                       Model model) {
        model.addAttribute("seats", seatService.search(floor, area, status));
        model.addAttribute("statuses", SeatStatus.values());
        model.addAttribute("floor", floor);
        model.addAttribute("area", area);
        model.addAttribute("status", status);
        return "seats/list";
    }

    @GetMapping("/new")
    public String create(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:/seats";
        }
        model.addAttribute("seat", new Seat());
        model.addAttribute("statuses", SeatStatus.values());
        return "seats/form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:/seats";
        }
        model.addAttribute("seat", seatService.get(id));
        model.addAttribute("statuses", SeatStatus.values());
        return "seats/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Seat seat,
                       BindingResult bindingResult,
                       Model model,
                       HttpSession session,
                       RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:/seats";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", SeatStatus.values());
            return "seats/form";
        }
        try {
            seatService.save(seat);
            redirectAttributes.addFlashAttribute("success", "座位保存成功");
            return "redirect:/seats";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("statuses", SeatStatus.values());
            return "seats/form";
        }
    }

    private boolean requireAdmin(HttpSession session, RedirectAttributes redirectAttributes) {
        LoginUser currentUser = (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
        if (currentUser != null && currentUser.isAdmin()) {
            return true;
        }
        redirectAttributes.addFlashAttribute("error", "只有管理员可以维护座位");
        return false;
    }
}
