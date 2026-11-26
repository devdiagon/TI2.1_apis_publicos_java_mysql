package ec.edu.monster.modelo;

import ec.edu.monster.excepciones.ExcepcionMonster;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

public class Entorno {

    public static final String PROPIEDAD_ARCHIVO = "ENV_FILE";
    
    public Optional<String> obtener(String nombre) {
        String valor = System.getenv(nombre);
        if (esUtil(valor)) {
            return Optional.of(valor.trim());
        }
        valor = System.getProperty(nombre);
        if (esUtil(valor)) {
            return Optional.of(valor.trim());
        }
        return leerDelArchivo(nombre);
    }
    
    public Path rutaArchivo() {
        String indicada = System.getProperty(PROPIEDAD_ARCHIVO);
        if (esUtil(indicada)) {
            return Paths.get(indicada.trim());
        }
        return Paths.get(System.getProperty("user.dir"), ".env");
    }

    public boolean archivoExiste() {
        return Files.isRegularFile(rutaArchivo());
    }

    private Optional<String> leerDelArchivo(String nombre) {
        Path ruta = rutaArchivo();
        if (!Files.isRegularFile(ruta)) {
            return Optional.empty();
        }
        try {
            List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
            for (String linea : lineas) {
                Optional<String> valor = valorDeLinea(linea, nombre);
                if (valor.isPresent()) {
                    return valor;
                }
            }
            return Optional.empty();
        } catch (IOException e) {
            throw new ExcepcionMonster("No se pudo leer el archivo de configuración .env", e);
        }
    }
    
    Optional<String> valorDeLinea(String linea, String nombre) {
        if (linea == null) {
            return Optional.empty();
        }
        String texto = linea.replace("﻿", "").trim();
        if (texto.isEmpty() || texto.startsWith("#")) {
            return Optional.empty();
        }
        int igual = texto.indexOf('=');
        if (igual <= 0 || !texto.substring(0, igual).trim().equals(nombre)) {
            return Optional.empty();
        }
        String valor = texto.substring(igual + 1).trim();
        if (valor.length() >= 2
                && ((valor.startsWith("\"") && valor.endsWith("\""))
                || (valor.startsWith("'") && valor.endsWith("'")))) {
            valor = valor.substring(1, valor.length() - 1);
        }
        return esUtil(valor) ? Optional.of(valor.trim()) : Optional.empty();
    }

    private boolean esUtil(String valor) {
        return valor != null && !valor.isBlank();
    }
}
