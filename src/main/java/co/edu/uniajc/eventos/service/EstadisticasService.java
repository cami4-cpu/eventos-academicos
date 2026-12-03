package co.edu.uniajc.eventos.service;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import co.edu.uniajc.eventos.dto.EstadisticasResponse;
import co.edu.uniajc.eventos.dto.EstadisticasResponse.EventoInscritos;
import co.edu.uniajc.eventos.entity.EstadoAsistencia;
import co.edu.uniajc.eventos.entity.EstadoEvento;
import co.edu.uniajc.eventos.entity.EstadoInscripcion;
import co.edu.uniajc.eventos.entity.Evento;
import co.edu.uniajc.eventos.entity.Inscripcion;
import co.edu.uniajc.eventos.repository.EventoRepository;
import co.edu.uniajc.eventos.repository.InscripcionRepository;

@Service
public class EstadisticasService {

    private static final int MAX_EVENTOS_EN_GRAFICO = 8;

    private final EventoRepository eventoRepository;
    private final InscripcionRepository inscripcionRepository;

    public EstadisticasService(EventoRepository eventoRepository,
                               InscripcionRepository inscripcionRepository) {
        this.eventoRepository = eventoRepository;
        this.inscripcionRepository = inscripcionRepository;
    }

    /**
     * Administrador: todo el sistema. Organizador: solo sus eventos.
     * Participante o visitante (auth puede ser null): todos los eventos que no sean borrador.
     */
    @Transactional(readOnly = true)
    public EstadisticasResponse obtener(Authentication auth) {
        boolean esAdmin = tieneRol(auth, "ROLE_ADMINISTRADOR");
        boolean esOrganizador = tieneRol(auth, "ROLE_ORGANIZADOR");

        List<Evento> eventos = eventoRepository.findAll().stream()
                .filter(e -> {
                    if (esAdmin) return true;
                    if (esOrganizador) return e.getOrganizador().getEmail().equalsIgnoreCase(auth.getName());
                    return e.getEstado() != EstadoEvento.BORRADOR;
                })
                .toList();
        Set<Long> ids = eventos.stream().map(Evento::getId).collect(Collectors.toSet());

        List<Inscripcion> activas = inscripcionRepository.findAll().stream()
                .filter(i -> i.getEstado() == EstadoInscripcion.ACTIVA)
                .filter(i -> ids.contains(i.getEvento().getId()))
                .toList();

        long asistieron = activas.stream().filter(i -> i.getAsistencia() == EstadoAsistencia.ASISTIO).count();
        long noAsistieron = activas.stream().filter(i -> i.getAsistencia() == EstadoAsistencia.NO_ASISTIO).count();
        long pendientes = activas.size() - asistieron - noAsistieron;
        double porcentaje = activas.isEmpty() ? 0 : Math.round(asistieron * 1000.0 / activas.size()) / 10.0;

        Map<EstadoEvento, Long> conteoEstado = new EnumMap<>(EstadoEvento.class);
        for (EstadoEvento s : EstadoEvento.values()) conteoEstado.put(s, 0L);
        eventos.forEach(e -> conteoEstado.merge(e.getEstado(), 1L, Long::sum));
        Map<String, Long> porEstado = new LinkedHashMap<>();
        conteoEstado.forEach((k, v) -> porEstado.put(k.name(), v));

        Map<String, Long> porCategoria = eventos.stream()
                .collect(Collectors.groupingBy(e -> e.getCategoria().getNombre(),
                        LinkedHashMap::new, Collectors.counting()));

        List<EventoInscritos> porEvento = eventos.stream()
                .map(e -> {
                    List<Inscripcion> deEvento = activas.stream()
                            .filter(i -> i.getEvento().getId().equals(e.getId()))
                            .toList();
                    long asistio = deEvento.stream()
                            .filter(i -> i.getAsistencia() == EstadoAsistencia.ASISTIO).count();
                    return new EventoInscritos(e.getTitulo(), e.getCupo(), deEvento.size(), asistio);
                })
                .sorted(Comparator.comparingLong(EventoInscritos::inscritos).reversed())
                .limit(MAX_EVENTOS_EN_GRAFICO)
                .toList();

        return new EstadisticasResponse(eventos.size(), activas.size(), asistieron, noAsistieron,
                pendientes, porcentaje, porEstado, porCategoria, porEvento);
    }

    private boolean tieneRol(Authentication auth, String rol) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(rol));
    }
}