package ga.transgabon.billetterie.controller;

import ga.transgabon.billetterie.dto.LigneForm;
import ga.transgabon.billetterie.dto.VoyageForm;
import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.Bus;
import ga.transgabon.billetterie.model.Ligne;
import ga.transgabon.billetterie.model.Ville;
import ga.transgabon.billetterie.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private static final String LIEN_EXISTANT = "Suppression impossible : cet élément est utilisé ailleurs.";

    private final StatistiqueService statistiqueService;
    private final VilleService villeService;
    private final LigneService ligneService;
    private final BusService busService;
    private final VoyageService voyageService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("d", statistiqueService.tableauDeBord());
        return "admin/dashboard";
    }

    // ---------- Villes ----------
    @GetMapping("/villes")
    public String villes(@RequestParam(required = false) Long edit, Model model) {
        model.addAttribute("villes", villeService.toutes());
        model.addAttribute("ville", edit != null ? villeService.trouver(edit) : new Ville());
        return "admin/villes";
    }

    @PostMapping("/villes")
    public String enregistrerVille(@Valid @ModelAttribute("ville") Ville ville, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("erreur", br.getAllErrors().get(0).getDefaultMessage());
        } else {
            try {
                villeService.enregistrer(ville);
                ra.addFlashAttribute("succes", "Ville enregistrée.");
            } catch (DataIntegrityViolationException e) {
                ra.addFlashAttribute("erreur", "Cette ville existe déjà.");
            }
        }
        return "redirect:/admin/villes";
    }

    @PostMapping("/villes/{id}/supprimer")
    public String supprimerVille(@PathVariable Long id, RedirectAttributes ra) {
        try {
            villeService.supprimer(id);
            ra.addFlashAttribute("succes", "Ville supprimée.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erreur", LIEN_EXISTANT);
        }
        return "redirect:/admin/villes";
    }

    // ---------- Lignes ----------
    @GetMapping("/lignes")
    public String lignes(@RequestParam(required = false) Long edit, Model model) {
        LigneForm form = new LigneForm();
        if (edit != null) {
            Ligne l = ligneService.trouver(edit);
            form.setId(l.getId());
            form.setVilleDepartId(l.getVilleDepart().getId());
            form.setVilleArriveeId(l.getVilleArrivee().getId());
            form.setPrix(l.getPrix());
            form.setDureeEstimee(l.getDureeEstimee());
        }
        model.addAttribute("form", form);
        model.addAttribute("lignes", ligneService.toutes());
        model.addAttribute("villes", villeService.toutes());
        return "admin/lignes";
    }

    @PostMapping("/lignes")
    public String enregistrerLigne(@Valid @ModelAttribute("form") LigneForm form, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("erreur", br.getAllErrors().get(0).getDefaultMessage());
        } else {
            try {
                ligneService.enregistrer(form);
                ra.addFlashAttribute("succes", "Ligne enregistrée.");
            } catch (BusinessException e) {
                ra.addFlashAttribute("erreur", e.getMessage());
            }
        }
        return "redirect:/admin/lignes";
    }

    @PostMapping("/lignes/{id}/supprimer")
    public String supprimerLigne(@PathVariable Long id, RedirectAttributes ra) {
        try {
            ligneService.supprimer(id);
            ra.addFlashAttribute("succes", "Ligne supprimée.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erreur", LIEN_EXISTANT);
        }
        return "redirect:/admin/lignes";
    }

    // ---------- Bus ----------
    @GetMapping("/bus")
    public String bus(@RequestParam(required = false) Long edit, Model model) {
        model.addAttribute("buses", busService.tous());
        model.addAttribute("bus", edit != null ? busService.trouver(edit) : new Bus());
        return "admin/bus";
    }

    @PostMapping("/bus")
    public String enregistrerBus(@Valid @ModelAttribute("bus") Bus bus, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("erreur", br.getAllErrors().get(0).getDefaultMessage());
        } else {
            try {
                busService.enregistrer(bus);
                ra.addFlashAttribute("succes", "Bus enregistré.");
            } catch (DataIntegrityViolationException e) {
                ra.addFlashAttribute("erreur", "Cette immatriculation existe déjà.");
            }
        }
        return "redirect:/admin/bus";
    }

    @PostMapping("/bus/{id}/supprimer")
    public String supprimerBus(@PathVariable Long id, RedirectAttributes ra) {
        try {
            busService.supprimer(id);
            ra.addFlashAttribute("succes", "Bus supprimé.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erreur", LIEN_EXISTANT);
        }
        return "redirect:/admin/bus";
    }

    // ---------- Voyages ----------
    @GetMapping("/voyages")
    public String voyages(Model model) {
        model.addAttribute("form", new VoyageForm());
        model.addAttribute("voyages", voyageService.tous());
        model.addAttribute("lignes", ligneService.toutes());
        model.addAttribute("buses", busService.actifs());
        return "admin/voyages";
    }

    @PostMapping("/voyages")
    public String creerVoyage(@Valid @ModelAttribute("form") VoyageForm form, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("erreur", br.getAllErrors().get(0).getDefaultMessage());
        } else {
            try {
                voyageService.creer(form);
                ra.addFlashAttribute("succes", "Voyage programmé.");
            } catch (BusinessException e) {
                ra.addFlashAttribute("erreur", e.getMessage());
            }
        }
        return "redirect:/admin/voyages";
    }

    @PostMapping("/voyages/{id}/annuler")
    public String annulerVoyage(@PathVariable Long id, RedirectAttributes ra) {
        try {
            voyageService.annuler(id);
            ra.addFlashAttribute("succes", "Voyage annulé ; les réservations ont été remboursées.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/voyages";
    }
}
