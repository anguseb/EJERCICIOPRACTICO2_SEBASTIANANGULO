package EJERCICIOPRACTICO2.caso2.repository;

import EJERCICIOPRACTICO2.caso2.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Consulta derivada: solo cuentas activas pueden iniciar sesión
    Optional<Usuario> findByEmailAndActivoTrue(String email);

    Optional<Usuario> findByEmail(String email);

    List<Usuario> findAllByOrderByNombreAsc();
}
