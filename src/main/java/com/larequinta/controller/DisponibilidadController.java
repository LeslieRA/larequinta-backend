package com.larequinta.controller;

import com.larequinta.entity.ReservacionSalon;
import com.larequinta.repository.ReservacionRepository;
import com.larequinta.repository.ZonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/disponibilidad")
@RequiredArgsConstructor
public class DisponibilidadController {

    private final ReservacionRepository reservacionRepository;
    private final ZonaRepository        zonaRepository;

    @GetMapping("/zona")
    public ResponseEntity<Map<String, Object>> verificarZona(
            @RequestParam Integer idZona,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
            @RequestParam Integer duracionHoras) {

        LocalTime horaFin = horaInicio.plusHours(duracionHoras);

        List<ReservacionSalon> existentes =
            reservacionRepository.findSalonByZonaAndFecha(idZona, fecha);

        // Verificar límite de 2 reservaciones
        if (existentes.size() >= 2) {
            return ResponseEntity.ok(Map.of(
                "disponible", false,
                "mensaje",    "Lo sentimos, esta zona ya tiene 2 reservaciones para ese día.",
                "sugerencias", obtenerSugerencias(idZona, fecha)
            ));
        }

        // Verificar cruce de horarios
        for (ReservacionSalon r : existentes) {
            LocalTime inicioEx = r.getHoraInicio();
            LocalTime finEx    = r.getHoraFin();
            boolean seCruza    = horaInicio.isBefore(finEx) && horaFin.isAfter(inicioEx);

            if (seCruza) {
                // Sugerir horarios disponibles
                List<String> horariosLibres = new ArrayList<>();
                if (inicioEx.isAfter(LocalTime.of(8, 0))) {
                    LocalTime sugerido = inicioEx.minusHours(duracionHoras);
                    if (!sugerido.isBefore(LocalTime.of(8, 0))) {
                        horariosLibres.add("Antes de las " + inicioEx +
                            " (por ejemplo " + sugerido + ")");
                    }
                }
                if (finEx.plusHours(duracionHoras).isBefore(LocalTime.of(23, 0))) {
                    horariosLibres.add("Después de las " + finEx +
                        " (por ejemplo " + finEx + ")");
                }

                return ResponseEntity.ok(Map.of(
                    "disponible",     false,
                    "mensaje",        "Lo sentimos, el horario " + horaInicio +
                                      " - " + horaFin +
                                      " ya está ocupado en esta zona.",
                    "horariosLibres", horariosLibres,
                    "sugerencias",    obtenerSugerencias(idZona, fecha)
                ));
            }
        }

        return ResponseEntity.ok(Map.of(
            "disponible", true,
            "mensaje",    "¡Horario disponible!"
        ));
    }

    // Sugiere otras zonas disponibles para esa fecha y hora
    private List<Map<String, Object>> obtenerSugerencias(Integer idZonaOcupada, LocalDate fecha) {
        return zonaRepository.findByActivoTrue().stream()
            .filter(z -> !z.getIdZona().equals(idZonaOcupada)
                      && z.getTipo().name().equals("evento"))
            .filter(z -> {
                List<ReservacionSalon> res =
                    reservacionRepository.findSalonByZonaAndFecha(z.getIdZona(), fecha);
                return res.size() < 2;
            })
            .map(z -> Map.<String, Object>of(
                "idZona",    z.getIdZona(),
                "nombre",    z.getNombre(),
                "capacidad", z.getCapacidad()
            ))
            .toList();
    }
    
    @GetMapping("/zonas-dia")
    public ResponseEntity<List<Map<String, Object>>> zonasPorDia(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        List<Map<String, Object>> resultado = zonaRepository.findByActivoTrue()
            .stream()
            .filter(z -> z.getTipo().name().equals("evento"))
            .map(z -> {
                List<ReservacionSalon> reservaciones =
                    reservacionRepository.findSalonByZonaAndFecha(z.getIdZona(), fecha);

                List<Map<String, Object>> bloques = reservaciones.stream()
                    .map(r -> Map.<String, Object>of(
                        "idReservacion", r.getIdReservacion(),
                        "horaInicio",    r.getHoraInicio().toString(),
                        "horaFin",       r.getHoraFin().toString(),
                        "duracion",      r.getDuracionHoras(),
                        "estado",        r.getEstado().name()
                    ))
                    .toList();

                return Map.<String, Object>of(
                    "idZona",      z.getIdZona(),
                    "nombre",      z.getNombre(),
                    "capacidad",   z.getCapacidad(),
                    "precioRenta", z.getPrecioRenta(),
                    "imagen",      z.getImagen() != null ? z.getImagen() : "",
                    "ocupacion",   bloques.size(),      // 0, 1 o 2
                    "disponible",  bloques.size() < 2,
                    "reservaciones", bloques
                );
            })
            .toList();

        return ResponseEntity.ok(resultado);
    }
}