package mx.edu.backendacademico.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; // <-- Nueva importación
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class SaludoController {

    @GetMapping("/saludo")
    public Map<String, String> saludar(@RequestParam(defaultValue = "Mundo") String nombre) {
        // Se construye el saludo dinámico usando el parámetro 'nombre'
        String mensaje = "Hola, " + nombre;

        // Jackson serializa este Map a formato JSON automáticamente
        return Map.of("mensaje", mensaje);
    }
}