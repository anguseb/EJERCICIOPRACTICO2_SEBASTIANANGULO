package EJERCICIOPRACTICO2.caso2.repository;

import EJERCICIOPRACTICO2.caso2.domain.EstadoReserva;
import EJERCICIOPRACTICO2.caso2.domain.Reserva;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Consulta derivada: reservas de un usuario, las más recientes primero
    List<Reserva> findByUsuarioEmailOrderByFechaCreacionDesc(String email);

    List<Reserva> findByFuncionIdOrderByFechaCreacionDesc(Long funcionId);

    long countByEstado(EstadoReserva estado);

    // Entradas confirmadas de una función (para validar la capacidad)
    @Query("""
           SELECT COALESCE(SUM(r.cantidad), 0) FROM Reserva r
           WHERE r.funcion.id = :funcionId AND r.estado = EJERCICIOPRACTICO2.caso2.domain.EstadoReserva.CONFIRMADA
           """)
    long entradasConfirmadas(@Param("funcionId") Long funcionId);
}
