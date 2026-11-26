package ec.edu.monster.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class EntornoTest {

    private final Entorno entorno = new Entorno();

    @Test
    void leeValorSimple() {
        assertEquals(Optional.of("abc123"), entorno.valorDeLinea("CLAVE=abc123", "CLAVE"));
    }

    @Test
    void quitaEspaciosYComillas() {
        assertEquals(Optional.of("abc"), entorno.valorDeLinea("  CLAVE = \"abc\" ", "CLAVE"));
        assertEquals(Optional.of("abc"), entorno.valorDeLinea("CLAVE='abc'", "CLAVE"));
    }

    @Test
    void ignoraBomDeWindows() {
        assertEquals(Optional.of("abc"), entorno.valorDeLinea("﻿CLAVE=abc", "CLAVE"));
    }

    @Test
    void ignoraComentariosLineasVaciasYOtrasClaves() {
        assertTrue(entorno.valorDeLinea("# CLAVE=abc", "CLAVE").isEmpty());
        assertTrue(entorno.valorDeLinea("", "CLAVE").isEmpty());
        assertTrue(entorno.valorDeLinea("OTRA=abc", "CLAVE").isEmpty());
    }

    @Test
    void valorVacioEquivaleANoDefinido() {
        assertTrue(entorno.valorDeLinea("CLAVE=", "CLAVE").isEmpty());
        assertTrue(entorno.valorDeLinea("CLAVE=   ", "CLAVE").isEmpty());
    }

    @Test
    void conservaIgualesDentroDelValor() {
        assertEquals(Optional.of("a=b"), entorno.valorDeLinea("CLAVE=a=b", "CLAVE"));
    }
}
