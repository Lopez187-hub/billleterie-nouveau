package ga.transgabon.billetterie.controller;

import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.Billet;
import ga.transgabon.billetterie.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/agent")
@RequiredArgsConstructor
public class AgentController {

    private final ReservationService reservationService;

    @GetMapping("/embarquement")
    public String page() { return "agent-embarquement"; }

    @PostMapping("/embarquement")
    public String valider(@RequestParam String reference, RedirectAttributes ra) {
        try {
            Billet b = reservationService.embarquer(reference);
            ra.addFlashAttribute("succes", "Embarquement validé : " + b.getNomPassager()
                    + " (siège " + b.getNumeroSiege() + ", " + b.getReference() + ").");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/agent/embarquement";
    }
}
