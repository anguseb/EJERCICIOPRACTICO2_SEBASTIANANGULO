package EJERCICIOPRACTICO2.caso2.controller;

import EJERCICIOPRACTICO2.caso2.domain.Funcion;
import EJERCICIOPRACTICO2.caso2.service.FuncionService;
import EJERCICIOPRACTICO2.caso2.service.PeliculaService;
import EJERCICIOPRACTICO2.caso2.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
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
@RequestMapping("/admin/funcion")
public class FuncionController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;
    private final ReservaService reservaService;

    public FuncionController(FuncionService funcionService, PeliculaService peliculaService,
            ReservaService reservaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
        this.reservaService = reservaService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var funciones = funcionService.getFunciones();
        model.addAttribute("funciones", funciones);
        model.addAttribute("totalFunciones", funciones.size());
        model.addAttribute("peliculas", peliculaService.getPeliculasActivas());
        model.addAttribute("funcion", new Funcion());
        return "funcion/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Funcion funcion, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        String volver = funcion.getId() == null ? "redirect:/admin/funcion/listado"
                : "redirect:/admin/funcion/modificar/" + funcion.getId();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "mensaje.error.formulario");
            return volver;
        }
        try {
            funcionService.save(funcion);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return volver;
        } catch (DataIntegrityViolationException e) {
            // UNIQUE (sala, fecha_hora)
            redirectAttributes.addFlashAttribute("error", "funcion.error.sala");
            return volver;
        }
        redirectAttributes.addFlashAttribute("todoOk", "mensaje.actualizado");
        return "redirect:/admin/funcion/listado";
    }

    // Consultar (con sus reservas) y editar en la misma pantalla
    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        var funcion = funcionService.getFuncion(id);
        if (funcion.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "funcion.error.noexiste");
            return "redirect:/admin/funcion/listado";
        }
        model.addAttribute("funcion", funcion.get());
        model.addAttribute("peliculas", peliculaService.getPeliculas());
        model.addAttribute("vendidas", funcionService.getEntradasVendidas(id));
        model.addAttribute("reservas", reservaService.getReservasDeFuncion(id));
        return "funcion/modifica";
    }

    @PostMapping("/desactivar")
    public String desactivar(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        try {
            funcionService.desactivar(id);
            redirectAttributes.addFlashAttribute("todoOk", "mensaje.desactivado");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/funcion/listado";
    }
}
