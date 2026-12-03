package EJERCICIOPRACTICO2.caso2.service;

import EJERCICIOPRACTICO2.caso2.domain.Rol;
import EJERCICIOPRACTICO2.caso2.domain.Usuario;
import EJERCICIOPRACTICO2.caso2.repository.RolRepository;
import EJERCICIOPRACTICO2.caso2.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Long id) {
        return usuarioRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    // Crear o editar desde administración. Los mensajes de error son llaves de messages.properties
    @Transactional
    public void save(Usuario usuario) {
        usuarioRepository.findByEmail(usuario.getEmail()).ifPresent(otro -> {
            if (!otro.getId().equals(usuario.getId())) {
                throw new IllegalArgumentException("usuario.error.correo");
            }
        });
        String clave = usuario.getPassword();
        if (usuario.getId() == null) {
            if (clave == null || clave.length() < 6) {
                throw new IllegalArgumentException("usuario.error.clave");
            }
            usuario.setPassword(passwordEncoder.encode(clave));
        } else {
            Usuario actual = usuarioRepository.findById(usuario.getId())
                    .orElseThrow(() -> new IllegalArgumentException("usuario.error.noexiste"));
            if (clave == null || clave.isBlank()) {
                usuario.setPassword(actual.getPassword()); // se conserva la contraseña
            } else if (clave.length() < 6) {
                throw new IllegalArgumentException("usuario.error.clave");
            } else {
                usuario.setPassword(passwordEncoder.encode(clave));
            }
        }
        usuarioRepository.save(usuario);
    }

    // Registro público: siempre con rol USUARIO
    @Transactional
    public void registrar(Usuario usuario) {
        usuario.setId(null);
        usuario.setActivo(true);
        usuario.setRol(rolRepository.findByNombre("USUARIO")
                .orElseThrow(() -> new IllegalStateException("No existe el rol USUARIO")));
        save(usuario);
    }

    @Transactional
    public void desactivar(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("usuario.error.noexiste"));
        usuario.setActivo(false);
    }
}
