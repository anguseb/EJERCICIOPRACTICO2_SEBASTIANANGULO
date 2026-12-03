package EJERCICIOPRACTICO2.caso2.service;

import EJERCICIOPRACTICO2.caso2.domain.EstadoReserva;
import EJERCICIOPRACTICO2.caso2.domain.Funcion;
import EJERCICIOPRACTICO2.caso2.domain.Reserva;
import EJERCICIOPRACTICO2.caso2.domain.Usuario;
import EJERCICIOPRACTICO2.caso2.repository.FuncionRepository;
import EJERCICIOPRACTICO2.caso2.repository.ReservaRepository;
import EJERCICIOPRACTICO2.caso2.repository.UsuarioRepository;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final FuncionRepository funcionRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaService(ReservaRepository reservaRepository,
            FuncionRepository funcionRepository,
            UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.funcionRepository = funcionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Reserva> getMisReservas(String email) {
        return reservaRepository.findByUsuarioEmailOrderByFechaCreacionDesc(email);
    }

    @Transactional(readOnly = true)
    public List<Reserva> getReservasDeFuncion(Long funcionId) {
        return reservaRepository.findByFuncionIdOrderByFechaCreacionDesc(funcionId);
    }

    @Transactional(readOnly = true)
    public long getTotalConfirmadas() {
        return reservaRepository.countByEstado(EstadoReserva.CONFIRMADA);
    }

    // Devuelve la reserva solo si pertenece al usuario que la pide
    @Transactional(readOnly = true)
    public Reserva getReservaPropia(Long id, String email) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("reserva.error.noexiste"));
        if (!reserva.getUsuario().getEmail().equals(email)) {
            throw new AccessDeniedException("La reserva no pertenece al usuario");
        }
        return reserva;
    }

    @Transactional
    public Reserva reservar(Long funcionId, Integer cantidad, String email) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("reserva.error.cantidad");
        }
        // Bloqueo de la función: si dos personas reservan a la vez, la segunda espera a la primera
        Funcion funcion = funcionRepository.buscarParaReservar(funcionId)
                .orElseThrow(() -> new IllegalArgumentException("reserva.error.nodisponible"));
        if (!funcion.isActiva() || !funcion.getPelicula().isActiva() || funcion.isIniciada()) {
            throw new IllegalArgumentException("reserva.error.nodisponible");
        }
        long vendidas = reservaRepository.entradasConfirmadas(funcionId);
        if (vendidas + cantidad > funcion.getCapacidad()) {
            throw new IllegalArgumentException("reserva.error.capacidad");
        }
        Usuario usuario = usuarioRepository.findByEmailAndActivoTrue(email)
                .orElseThrow(() -> new AccessDeniedException("Usuario no válido"));

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setFuncion(funcion);
        reserva.setCantidad(cantidad);
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        return reservaRepository.save(reserva);
    }

    // Cancelar libera el cupo (deja de sumar) y la reserva se conserva como CANCELADA
    @Transactional
    public void cancelar(Long id, String email) {
        Reserva reserva = getReservaPropia(id, email);
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new IllegalArgumentException("reserva.error.yacancelada");
        }
        if (reserva.getFuncion().isIniciada()) {
            throw new IllegalArgumentException("reserva.error.iniciada");
        }
        reserva.setEstado(EstadoReserva.CANCELADA);
    }
}
