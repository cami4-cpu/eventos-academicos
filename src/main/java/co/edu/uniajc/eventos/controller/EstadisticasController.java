package co.edu.uniajc.eventos.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import co.edu.uniajc.eventos.dto.EstadisticasResponse;
import co.edu.uniajc.eventos.service.EstadisticasService;

@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticasController {

    private final EstadisticasService service;

    public EstadisticasController(EstadisticasService service) {
        this.service = service;
    }

    @GetMapping
    public EstadisticasResponse obtener(Authentication auth) {
        return service.obtener(auth);
    }
}