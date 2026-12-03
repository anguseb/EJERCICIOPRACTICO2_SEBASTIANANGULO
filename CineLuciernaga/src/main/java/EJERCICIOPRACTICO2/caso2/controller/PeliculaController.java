package EJERCICIOPRACTICO2.caso2.controller;

import EJERCICIOPRACTICO2.caso2.domain.Pelicula;
import EJERCICIOPRACTICO2.caso2.service.PeliculaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/pelicula")
public class PeliculaController {

    private final PeliculaService peliculaService;

    public PeliculaController(PeliculaService peliculaService) {
        this.peliculaService = peliculaService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var peliculas = peliculaService.getPeliculas();
        model.addAttribute("peliculas", peliculas);
        model.addAttribute("totalPeliculas", peliculas.size());
        model.addAttribute("pelicula", new Pelicula());
        return "pelicula/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Pelicula pelicula, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "mensaje.error.formulario");
            return pelicula.getId() == null ? "redirect:/admin/pelicula/listado"
                    : "redirect:/admin/pelicula/modificar/" + pelicula.getId();
        }
        peliculaService.save(pelicula);
        redirectAttributes.addFlashAttribute("todoOk", "mensaje.actualizado");
        return "redirect:/admin/pelicula/listado";
    }

    // Consultar y editar en la misma pantalla
    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        var pelicula = peliculaService.getPelicula(id);
        if (pelicula.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "pelicula.error.noexiste");
            return "redirect:/admin/pelicula/listado";
        }
        model.addAttribute("pelicula", pelicula.get());
        return "pelicula/modifica";
    }

    @PostMapping("/desactivar")
    public String desactivar(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        try {
            peliculaService.desactivar(id);
            redirectAttributes.addFlashAttribute("todoOk", "mensaje.desactivado");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/pelicula/listado";
    }
}
