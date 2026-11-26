package ec.edu.monster.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.modelo.Pais;
import org.junit.jupiter.api.Test;

class PaisControllerTest {

    // Solo se prueban las validaciones: fallan antes de llegar al DAO
    private final PaisController controlador = new PaisController(null, null);

    private String errorAlGuardar(Pais pais) {
        return assertThrows(ExcepcionMonster.class, () -> controlador.guardar(pais)).getMessage();
    }

    @Test
    void exigeNombreYRegion() {
        assertEquals("El nombre es obligatorio", errorAlGuardar(new Pais("  ", null, "Asia", 1, null)));
        assertEquals("La región es obligatoria", errorAlGuardar(new Pais("X", null, "", 1, null)));
    }

    @Test
    void rechazaTextosLargosYPoblacionInvalida() {
        assertEquals("La capital no puede superar 100 caracteres",
                errorAlGuardar(new Pais("X", "A".repeat(101), "Asia", 1, null)));
        assertEquals("La población debe ser un número entero mayor o igual a 0",
                errorAlGuardar(new Pais("X", null, "Asia", -1, null)));
    }

    @Test
    void interpretaLaPoblacionEscrita() {
        assertEquals(25L, PaisController.poblacionDe(" 25 "));
        assertEquals(-1L, PaisController.poblacionDe(""));
        assertEquals(-1L, PaisController.poblacionDe("1.000"));
    }
}
