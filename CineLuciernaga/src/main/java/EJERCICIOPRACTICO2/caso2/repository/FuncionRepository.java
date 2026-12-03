package EJERCICIOPRACTICO2.caso2.repository;

import EJERCICIOPRACTICO2.caso2.domain.Funcion;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FuncionRepository extends JpaRepository<Funcion, Long> {

    List<Funcion> findAllByOrderByFechaHoraDesc();

    // Cartelera: funciones futuras y activas de películas activas, con filtros opcionales
    @Query("""
           SELECT f FROM Funcion f JOIN FETCH f.pelicula p
           WHERE f.activa = true AND p.activa = true AND f.fechaHora > :ahora
             AND (:desde IS NULL OR f.fechaHora >= :desde)
             AND (:hasta IS NULL OR f.fechaHora < :hasta)
             AND (:genero IS NULL OR p.genero = :genero)
             AND (:titulo IS NULL OR LOWER(p.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')))
           ORDER BY f.fechaHora
           """)
    List<Funcion> buscarCartelera(@Param("ahora") LocalDateTime ahora,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("genero") String genero,
            @Param("titulo") String titulo);

    // Bloquea la fila de la función mientras se reserva (evita sobrevender con solicitudes simultáneas)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Funcion f WHERE f.id = :id")
    Optional<Funcion> buscarParaReservar(@Param("id") Long id);
}
