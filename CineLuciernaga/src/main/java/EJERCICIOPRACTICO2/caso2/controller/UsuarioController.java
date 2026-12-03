package EJERCICIOPRACTICO2.caso2.controller;

import EJERCICIOPRACTICO2.caso2.domain.Usuario;
import EJERCICIOPRACTICO2.caso2.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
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
@RequestMapping("/admin/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("roles", usuarioService.getRoles());
        model.addAttribute("usuario", new Usuario());
        return "usuario/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        String volver = usuario.getId() == null ? "redirect:/admin/usuario/listado"
                : "redirect:/admin/usuario/modificar/" + usuario.getId();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "mensaje.error.formulario");
            return volver;
        }
        try {
            usuarioService.save(usuario);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return volver;
        }
        redirectAttributes.addFlashAttribute("todoOk", "mensaje.actualizado");
        return "redirect:/admin/usuario/listado";
    }

    // Consultar y editar en la misma pantalla (la contraseña no se muestra)
    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        var usuario = usuarioService.getUsuario(id);
        if (usuario.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "usuario.error.noexiste");
            return "redirect:/admin/usuario/listado";
        }
        usuario.get().setPassword("");
        model.addAttribute("usuario", usuario.get());
        model.addAttribute("roles", usuarioService.getRoles());
        return "usuario/modifica";
    }

    @PostMapping("/desactivar")
    public String desactivar(@RequestParam Long id, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            var usuario = usuarioService.getUsuario(id)
                    .orElseThrow(() -> new IllegalArgumentException("usuario.error.noexiste"));
            if (usuario.getEmail().equals(principal.getName())) {
                throw new IllegalArgumentException("usuario.error.propio"); // no desactivarse a sí mismo
            }
            usuarioService.desactivar(id);
            redirectAttributes.addFlashAttribute("todoOk", "mensaje.desactivado");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuario/listado";
    }
}
