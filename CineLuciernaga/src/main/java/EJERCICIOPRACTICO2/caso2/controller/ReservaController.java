package EJERCICIOPRACTICO2.caso2.controller;

import EJERCICIOPRACTICO2.caso2.service.ReservaService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// "Mis reservas": todo se filtra por el usuario de la sesión (principal.getName() = correo)
@Controller
@RequestMapping("/reserva")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping("/listado")
    public String listado(Principal principal, Model model) {
        model.addAttribute("reservas", reservaService.getMisReservas(principal.getName()));
        return "reserva/listado";
    }

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Principal principal, Model model,
            RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("reserva", reservaService.getReservaPropia(id, principal.getName()));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/reserva/listado";
        }
        return "reserva/detalle";
    }

    @PostMapping("/reservar")
    public String reservar(@RequestParam Long funcionId,
            @RequestParam(required = false) Integer cantidad,
            Principal principal, RedirectAttributes redirectAttributes) {
        try {
            reservaService.reservar(funcionId, cantidad, principal.getName());
            redirectAttributes.addFlashAttribute("todoOk", "reserva.ok");
            return "redirect:/reserva/listado";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cartelera";
        }
    }

    @PostMapping("/cancelar")
    public String cancelar(@RequestParam Long id, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            reservaService.cancelar(id, principal.getName());
            redirectAttributes.addFlashAttribute("todoOk", "reserva.cancelada");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reserva/listado";
    }
}
