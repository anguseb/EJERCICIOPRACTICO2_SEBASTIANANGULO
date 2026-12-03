package EJERCICIOPRACTICO2.caso2.service;

import EJERCICIOPRACTICO2.caso2.domain.Funcion;
import EJERCICIOPRACTICO2.caso2.repository.FuncionRepository;
import EJERCICIOPRACTICO2.caso2.repository.ReservaRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FuncionService {

    private final FuncionRepository funcionRepository;
    private final ReservaRepository reservaRepository;

    public FuncionService(FuncionRepository funcionRepository, ReservaRepository reservaRepository) {
        this.funcionRepository = funcionRepository;
        this.reservaRepository = reservaRepository;
    }

    @Transactional(readOnly = true)
    public List<Funcion> getFunciones() {
        return funcionRepository.findAllByOrderByFechaHoraDesc();
    }

    @Transactional(readOnly = true)
    public Optional<Funcion> getFuncion(Long id) {
        return funcionRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Funcion> getCartelera(LocalDate desde, LocalDate hasta, String genero, String titulo) {
        return funcionRepository.buscarCartelera(
                LocalDateTime.now(),
                desde == null ? null : desde.atStartOfDay(),
                hasta == null ? null : hasta.plusDays(1).atStartOfDay(), // incluye todo el día "hasta"
                vacioANull(genero),
                vacioANull(titulo));
    }

    @Transactional(readOnly = true)
    public long getEntradasVendidas(Long funcionId) {
        return reservaRepository.entradasConfirmadas(funcionId);
    }

    @Transactional(readOnly = true)
    public long getDisponibles(Funcion funcion) {
        return funcion.getCapacidad() - reservaRepository.entradasConfirmadas(funcion.getId());
    }

    // saveAndFlush para que el choque de sala + fecha/hora (UNIQUE) salga aquí
    @Transactional
    public void save(Funcion funcion) {
        if (funcion.getId() != null
                && funcion.getCapacidad() < reservaRepository.entradasConfirmadas(funcion.getId())) {
            throw new IllegalArgumentException("funcion.error.capacidad");
        }
        funcionRepository.saveAndFlush(funcion);
    }

    @Transactional
    public void desactivar(Long id) {
        Funcion funcion = funcionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("funcion.error.noexiste"));
        funcion.setActiva(false);
    }

    private String vacioANull(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
