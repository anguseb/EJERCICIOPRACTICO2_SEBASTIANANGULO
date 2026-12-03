package EJERCICIOPRACTICO2.caso2.controller;

import EJERCICIOPRACTICO2.caso2.domain.Contacto;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class IndexController {

    @GetMapping({"/", "/index"})
    public String inicio() {
        return "index";
    }

    // Acepta GET y POST: si se niega un POST (p. ej. cancelar una reserva ajena) también llega aquí
    @RequestMapping("/acceso_denegado")
    public String accesoDenegado() {
        return "acceso_denegado";
    }

    @GetMapping("/contacto")
    public String contacto(Model model) {
        model.addAttribute("contacto", new Contacto());
        return "contacto";
    }

    // Solo valida y confirma en pantalla
    @PostMapping("/contacto")
    public String enviarContacto(@Valid @ModelAttribute Contacto contacto,
            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "contacto";
        }
        model.addAttribute("enviado", true);
        model.addAttribute("nombreContacto", contacto.getNombre());
        model.addAttribute("contacto", new Contacto());
        return "contacto";
    }
}
