package EJERCICIOPRACTICO2.caso2.controller;

import EJERCICIOPRACTICO2.caso2.domain.Funcion;
import EJERCICIOPRACTICO2.caso2.service.FuncionService;
import EJERCICIOPRACTICO2.caso2.service.PeliculaService;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CarteleraController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;

    public CarteleraController(FuncionService funcionService, PeliculaService peliculaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
    }

    @GetMapping("/cartelera")
    public String cartelera(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) String titulo,
            Model model) {
        var funciones = funcionService.getCartelera(desde, hasta, genero, titulo);
        Map<Long, Long> disponibles = new HashMap<>();
        for (Funcion f : funciones) {
            disponibles.put(f.getId(), funcionService.getDisponibles(f));
        }
        model.addAttribute("funciones", funciones);
        model.addAttribute("disponibles", disponibles);
        model.addAttribute("generos", peliculaService.getGeneros());
        // Para que el formulario de filtros conserve lo que se buscó
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("genero", genero);
        model.addAttribute("titulo", titulo);
        return "cartelera";
    }
}
