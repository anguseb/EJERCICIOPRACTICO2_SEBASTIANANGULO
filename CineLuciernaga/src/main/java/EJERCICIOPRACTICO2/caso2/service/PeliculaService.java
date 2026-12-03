package EJERCICIOPRACTICO2.caso2.service;

import EJERCICIOPRACTICO2.caso2.domain.Pelicula;
import EJERCICIOPRACTICO2.caso2.repository.PeliculaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PeliculaService {

    private final PeliculaRepository peliculaRepository;

    public PeliculaService(PeliculaRepository peliculaRepository) {
        this.peliculaRepository = peliculaRepository;
    }

    @Transactional(readOnly = true)
    public List<Pelicula> getPeliculas() {
        return peliculaRepository.findAllByOrderByTituloAsc();
    }

    @Transactional(readOnly = true)
    public List<Pelicula> getPeliculasActivas() {
        return peliculaRepository.findByActivaTrueOrderByTituloAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Pelicula> getPelicula(Long id) {
        return peliculaRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<String> getGeneros() {
        return peliculaRepository.generosActivos();
    }

    @Transactional
    public void save(Pelicula pelicula) {
        peliculaRepository.save(pelicula);
    }

    // No se borra: se desactiva para conservar el historial
    @Transactional
    public void desactivar(Long id) {
        Pelicula pelicula = peliculaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("pelicula.error.noexiste"));
        pelicula.setActiva(false);
    }
}
