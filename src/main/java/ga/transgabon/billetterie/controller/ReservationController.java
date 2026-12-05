package ga.transgabon.billetterie.controller;

import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping("/mes-reservations")
    public String historique(Principal principal, Model model) {
        model.addAttribute("reservations", reservationService.mesReservations(principal.getName()));
        return "mes-reservations";
    }

    @GetMapping("/reservations/{id}")
    public String detail(@PathVariable Long id, Principal principal, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("reservation", reservationService.trouverPourUtilisateur(id, principal.getName()));
            return "reservation";
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/mes-reservations";
        }
    }

    @PostMapping("/reservations/{id}/annuler")
    public String annuler(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            reservationService.annuler(id, principal.getName());
            ra.addFlashAttribute("succes", "Réservation annulée et remboursée intégralement.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/reservations/" + id;
    }
}
