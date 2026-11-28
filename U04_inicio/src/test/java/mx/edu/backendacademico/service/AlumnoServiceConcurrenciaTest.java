package mx.edu.backendacademico.service;

import mx.edu.backendacademico.domain.Alumno;
import mx.edu.backendacademico.domain.EstatusAlumno;
import mx.edu.backendacademico.exception.MatriculaDuplicadaException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class AlumnoServiceConcurrenciaTest {

    @Autowired
    private AlumnoService alumnoService;

    @Test
    void testGuardarMatriculaConcurrenteDemuestraConflicto() throws InterruptedException {
        String matriculaCompartida = "MAT-12345";

        // CountDownLatch para sincronizar el disparo simultáneo de ambos hilos
        CountDownLatch startLatch = new CountDownLatch(1);
        // CountDownLatch para esperar a que ambos hilos terminen sin usar Thread.sleep()
        CountDownLatch finishLatch = new CountDownLatch(2);

        AtomicInteger exitos = new AtomicInteger(0);
        AtomicInteger conflictos = new AtomicInteger(0);

        Runnable tareaGuardar = () -> {
            try {
                // Espera a que el hilo principal dé la señal de inicio
                startLatch.await();
                new Alumno(1L, " a001 ", "Ada", "ada@u.mx", EstatusAlumno.ACTIVO);

                alumnoService.crear(1L, matriculaCompartida, "Estudiante Concurrente", "ada@u.mx");


                exitos.incrementAndGet();
            } catch (MatriculaDuplicadaException e) {
                conflictos.incrementAndGet();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                finishLatch.countDown();
            }
        };

        // Crear dos hilos (tareas Java)
        Thread hilo1 = new Thread(tareaGuardar);
        Thread hilo2 = new Thread(tareaGuardar);

        hilo1.start();
        hilo2.start();

        // Libera ambos hilos al mismo tiempo para maximizar la concurrencia
        startLatch.countDown();

        // Espera de forma determinista la finalización de ambos hilos
        finishLatch.await();

        // Evidencia solicitada: exactamente 1 registro exitoso y 1 conflicto/excepción
        assertEquals(1, exitos.get(), "Debe haber exactamente un registro exitoso");
        assertEquals(1, conflictos.get(), "Debe haber exactamente un conflicto (MatriculaDuplicadaException)");
    }
}