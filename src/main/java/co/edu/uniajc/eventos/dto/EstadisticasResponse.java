package co.edu.uniajc.eventos.dto;

import java.util.List;
import java.util.Map;

public record EstadisticasResponse(
        long totalEventos,
        long inscripcionesActivas,
        long asistieron,
        long noAsistieron,
        long pendientes,
        double porcentajeAsistencia,
        Map<String, Long> eventosPorEstado,
        Map<String, Long> eventosPorCategoria,
        List<EventoInscritos> inscritosPorEvento) {

    public record EventoInscritos(String titulo, int cupo, long inscritos, long asistieron) {
    }
}