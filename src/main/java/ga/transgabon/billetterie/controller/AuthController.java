package ga.transgabon.billetterie.controller;

import ga.transgabon.billetterie.dto.InscriptionForm;
import ga.transgabon.billetterie.dto.ProfilForm;
import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.Utilisateur;
import ga.transgabon.billetterie.service.UtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UtilisateurService utilisateurService;

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/inscription")
    public String inscription(Model model) {
        model.addAttribute("form", new InscriptionForm());
        return "inscription";
    }

    @PostMapping("/inscription")
    public String inscrire(@Valid @ModelAttribute("form") InscriptionForm form, BindingResult br,
                           RedirectAttributes ra) {
        if (br.hasErrors()) return "inscription";
        try {
            utilisateurService.inscrire(form);
        } catch (BusinessException e) {
            br.rejectValue("email", "email.existe", e.getMessage());
            return "inscription";
        }
        ra.addFlashAttribute("succes", "Compte créé. Vous pouvez vous connecter.");
        return "redirect:/login";
    }

    @GetMapping("/profil")
    public String profil(Principal principal, Model model) {
        Utilisateur u = utilisateurService.parEmail(principal.getName());
        ProfilForm form = new ProfilForm();
        form.setNom(u.getNom());
        form.setTelephone(u.getTelephone());
        model.addAttribute("form", form);
        model.addAttribute("email", u.getEmail());
        return "profil";
    }

    @PostMapping("/profil")
    public String modifierProfil(@Valid @ModelAttribute("form") ProfilForm form, BindingResult br,
                                 Principal principal, Model model, RedirectAttributes ra) {
        model.addAttribute("email", principal.getName());
        if (br.hasErrors()) return "profil";
        try {
            utilisateurService.modifierProfil(principal.getName(), form);
        } catch (BusinessException e) {
            br.rejectValue("nouveauMotDePasse", "mdp.court", e.getMessage());
            return "profil";
        }
        ra.addFlashAttribute("succes", "Profil mis à jour.");
        return "redirect:/profil";
    }
}
