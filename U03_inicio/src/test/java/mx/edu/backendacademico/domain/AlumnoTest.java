package mx.edu.backendacademico.domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class AlumnoTest {
    @Test void bajaConservaIdentidadSinModificarElOriginal() {
        var alumno = new Alumno(1L, " a001 ", "Ada", "ada@u.mx", EstatusAlumno.ACTIVO);
        var baja = alumno.darDeBaja();
        // Comprueba tanto el resultado como la ausencia de efectos laterales.
        assertEquals("A001", baja.matricula());
        assertEquals(alumno.id(), baja.id());
        assertEquals(EstatusAlumno.BAJA, baja.estatus());
        assertEquals(EstatusAlumno.ACTIVO, alumno.estatus());
    }

    @Test void rechazaMatriculaVacia() {
        assertThrows(IllegalArgumentException.class, () ->
                new Alumno(null, " ", "Ada", "ada@u.mx", EstatusAlumno.ACTIVO));
    }

    @Test void materiaRechazaCreditosNoPositivos() {
        assertThrows(IllegalArgumentException.class, () -> new Materia(null, "M1", "Análisis", 0));
    }

    @Test void reactivarConservaIdentidadSinModificarElOriginal() {
        var alumno = new Alumno(1L, " a001 ", "Ada", "ada@u.mx", EstatusAlumno.BAJA);
        var reac = alumno.reactivar();
        // Comprueba tanto el resultado como la ausencia de efectos laterales.
        assertEquals("A001", reac.matricula());
        assertEquals(alumno.id(), reac.id());
        assertEquals(EstatusAlumno.ACTIVO, reac.estatus());
        assertEquals(EstatusAlumno.BAJA, alumno.estatus());
    }

    @Test void compararDistinto() {
        var alumno1 = new Alumno(1L, " a001 ", "Ada", "ada@u.mx", EstatusAlumno.ACTIVO);
        var alumno2 = new Alumno(1L, " a002 ", "Eba", "eba@u.mx", EstatusAlumno.ACTIVO);
        // Comprueba tanto el resultado como la ausencia de efectos laterales.
        assertEquals(alumno1.id(), alumno2.id());
        assertEquals(alumno1.correo(), alumno2.correo());
    }
}