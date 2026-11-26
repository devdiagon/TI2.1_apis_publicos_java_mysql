package ec.edu.monster.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.excepciones.ExcepcionMonster;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConsumoAPITest {

    private final ConsumoAPI api = new ConsumoAPI(new Entorno());

    private static String respuesta(String objetos, boolean mas) {
        return "{\"data\":{\"objects\":[" + objetos + "],\"meta\":{\"total\":1,\"more\":" + mas + "}}}";
    }

    private static final String AFGANISTAN = "{\"names\":{\"common\":\"Afghanistan\"},"
            + "\"capitals\":[{\"attributes\":{\"primary\":true},\"name\":\"Kabul\"}],"
            + "\"region\":\"Asia\","
            + "\"currencies\":[{\"code\":\"AFN\",\"name\":\"Afghan afghani\",\"symbol\":\"؋\"}],"
            + "\"population\":43844000,\"_meta\":{\"lastUpdatedTimestamp\":1788724017}}";

    @Test
    void convierteUnPaisCompleto() {
        List<Pais> paises = api.convertir(respuesta(AFGANISTAN, false));
        assertEquals(1, paises.size());
        Pais p = paises.get(0);
        assertEquals("Afghanistan", p.getNombre());
        assertEquals("Kabul", p.getCapital());
        assertEquals("Asia", p.getRegion());
        assertEquals(43844000L, p.getPoblacion());
        assertEquals("Afghan afghani", p.getMoneda());
    }

    @Test
    void paisSinCapitalNiMonedaQuedaNulo() {
        String json = "{\"names\":{\"common\":\"Antarctica\"},\"capitals\":[],\"region\":\"Antarctic\","
                + "\"currencies\":[],\"population\":0}";
        Pais p = api.convertir(respuesta(json, false)).get(0);
        assertNull(p.getCapital());
        assertNull(p.getMoneda());
        assertEquals("Antarctic", p.getRegion());
    }

    @Test
    void campoAusenteSeTrataComoSinDato() {
        Pais p = api.convertir(respuesta("{\"names\":{\"common\":\"X\"},\"region\":\"Asia\"}", false)).get(0);
        assertNull(p.getCapital());
        assertNull(p.getMoneda());
        assertEquals(0L, p.getPoblacion());
    }

    @Test
    void variasMonedasSeUnenConComa() {
        String json = "{\"names\":{\"common\":\"Panama\"},\"region\":\"Americas\",\"population\":4000000,"
                + "\"currencies\":[{\"code\":\"PAB\",\"name\":\"Panamanian balboa\"},"
                + "{\"code\":\"USD\",\"name\":\"United States dollar\"}]}";
        assertEquals("Panamanian balboa, United States dollar",
                api.convertir(respuesta(json, false)).get(0).getMoneda());
    }

    @Test
    void recortaTextosLargosA100Caracteres() {
        String largo = "A".repeat(150);
        String json = "{\"names\":{\"common\":\"" + largo + "\"},\"region\":\"Asia\"}";
        assertEquals(100, api.convertir(respuesta(json, false)).get(0).getNombre().length());
    }

    @Test
    void listaVaciaNoEsError() {
        assertTrue(api.convertir(respuesta("", false)).isEmpty());
    }

    @Test
    void indicaSiHayMasPaginas() {
        assertTrue(api.convertirPagina(respuesta(AFGANISTAN, true)).hayMas());
        assertFalse(api.convertirPagina(respuesta(AFGANISTAN, false)).hayMas());
    }

    @Test
    void jsonInvalidoLanzaExcepcionMonster() {
        assertThrows(ExcepcionMonster.class, () -> api.convertir("esto no es json"));
        assertThrows(ExcepcionMonster.class, () -> api.convertir("{\"errors\":[{\"code\":\"x.y\"}]}"));
        assertThrows(ExcepcionMonster.class, () -> api.convertir(""));
    }

    @Test
    void buscarConNombreVacioLanzaExcepcionMonster() {
        assertThrows(ExcepcionMonster.class, () -> api.buscarPorNombre("  "));
    }
}
