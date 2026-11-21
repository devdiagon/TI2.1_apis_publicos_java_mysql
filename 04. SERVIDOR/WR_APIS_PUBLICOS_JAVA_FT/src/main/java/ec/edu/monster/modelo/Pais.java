package ec.edu.monster.modelo;

import java.util.LinkedHashMap;
import java.util.Map;

public class Pais {

    public static final int LONGITUD_MAXIMA = 100;
    
    public static final Map<String, String> REGIONES = regiones();

    private int id;
    private String nombre;
    private String capital;
    private String region;
    private long poblacion;
    private String moneda;

    public Pais() {
    }

    public Pais(String nombre, String capital, String region, long poblacion, String moneda) {
        this.nombre = nombre;
        this.capital = capital;
        this.region = region;
        this.poblacion = poblacion;
        this.moneda = moneda;
    }

    private static Map<String, String> regiones() {
        Map<String, String> mapa = new LinkedHashMap<>();
        mapa.put("Americas", "América");
        mapa.put("Europe", "Europa");
        mapa.put("Asia", "Asia");
        mapa.put("Africa", "África");
        mapa.put("Oceania", "Oceanía");
        mapa.put("Antarctic", "Antártida");
        return java.util.Collections.unmodifiableMap(mapa);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCapital() {
        return capital;
    }

    public void setCapital(String capital) {
        this.capital = capital;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public long getPoblacion() {
        return poblacion;
    }

    public void setPoblacion(long poblacion) {
        this.poblacion = poblacion;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }
}
