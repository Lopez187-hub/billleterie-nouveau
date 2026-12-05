package ga.transgabon.billetterie.controller;

import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.Reservation;
import ga.transgabon.billetterie.model.Voyage;
import ga.transgabon.billetterie.service.ReservationService;
import ga.transgabon.billetterie.service.VilleService;
import ga.transgabon.billetterie.service.VoyageService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@Controller
@RequiredArgsConstructor
public class VoyageController {

    private final VoyageService voyageService;
    private final VilleService villeService;
    private final ReservationService reservationService;

    @GetMapping({"/", "/voyages"})
    public String accueil(@RequestParam(required = false) Long depart,
                          @RequestParam(required = false) Long arrivee,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                          Model model) {
        model.addAttribute("villes", villeService.toutes());
        model.addAttribute("depart", depart);
        model.addAttribute("arrivee", arrivee);
        model.addAttribute("date", date != null ? date : LocalDate.now());
        if (depart != null && arrivee != null && date != null) {
            model.addAttribute("recherche", true);
            model.addAttribute("voyages", voyageService.rechercher(depart, arrivee, date));
        }
        return "index";
    }

    @GetMapping("/voyages/{id}/reserver")
    public String formulaire(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            Voyage v = voyageService.trouver(id);
            model.addAttribute("voyage", v);
            model.addAttribute("occupes", reservationService.siegesOccupes(id));
            model.addAttribute("sieges", IntStream.rangeClosed(1, v.getBus().getCapacite()).boxed().toList());
            return "reserver";
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/";
        }
    }

    @PostMapping("/voyages/{id}/reserver")
    public String reserver(@PathVariable Long id,
                           @RequestParam(required = false) List<Integer> sieges,
                           @RequestParam Map<String, String> params,
                           Principal principal, RedirectAttributes ra) {
        try {
            Map<Integer, String> passagers = new LinkedHashMap<>();
            if (sieges != null) {
                for (Integer s : sieges) {
                    passagers.put(s, params.getOrDefault("nom_" + s, "").trim());
                }
            }
            Reservation r = reservationService.reserver(principal.getName(), id, passagers);
            ra.addFlashAttribute("succes", "Réservation confirmée. Montant : " + r.getMontantTotal().intValue() + " FCFA.");
            return "redirect:/reservations/" + r.getId();
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/voyages/" + id + "/reserver";
        }
    }
}
