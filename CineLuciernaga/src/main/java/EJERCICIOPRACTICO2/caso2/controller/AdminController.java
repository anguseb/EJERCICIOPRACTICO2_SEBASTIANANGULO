package EJERCICIOPRACTICO2.caso2.controller;

import EJERCICIOPRACTICO2.caso2.service.FuncionService;
import EJERCICIOPRACTICO2.caso2.service.PeliculaService;
import EJERCICIOPRACTICO2.caso2.service.ReservaService;
import EJERCICIOPRACTICO2.caso2.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final PeliculaService peliculaService;
    private final FuncionService funcionService;
    private final UsuarioService usuarioService;
    private final ReservaService reservaService;

    public AdminController(PeliculaService peliculaService, FuncionService funcionService,
            UsuarioService usuarioService, ReservaService reservaService) {
        this.peliculaService = peliculaService;
        this.funcionService = funcionService;
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
    }

    @GetMapping("/admin")
    public String panel(Model model) {
        model.addAttribute("totalPeliculas", peliculaService.getPeliculas().size());
        model.addAttribute("totalFunciones", funcionService.getFunciones().size());
        model.addAttribute("totalUsuarios", usuarioService.getUsuarios().size());
        model.addAttribute("totalReservas", reservaService.getTotalConfirmadas());
        return "admin/panel";
    }
}
