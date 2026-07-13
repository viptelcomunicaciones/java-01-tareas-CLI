package com.tareas.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;

public class Tarea {

    private final String id;
    private String descripcion;
    private LocalDateTime completadoEn;

    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public Tarea(String descripcion) {
        this.id = UUID.randomUUID().toString();
        this.descripcion = validarDescripcion(descripcion);
        this.completadoEn = null;
    }

    public Tarea(String id, String descripcion, LocalDateTime completadoEn) {
        this.id = Objects.requireNonNull(id, "id no puede ser null");
        this.descripcion = validarDescripcion(descripcion);
        this.completadoEn = completadoEn;
    }

    public String getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDateTime getCompletadoEn() {
        return completadoEn;
    }

    public boolean isCompletada() {
        return completadoEn != null;
    }

    public void completarAhora() {
        this.completadoEn = LocalDateTime.now();
    }

    public void desmarcar() {
        this.completadoEn = null;
    }

    public String toJson() {
        String completado = (completadoEn != null)
                ? "\"" + completadoEn.format(ISO_FORMAT) + "\""
                : "null";
        return "{\"id\":\"" + escapeJson(id) + "\","
                + "\"descripcion\":\"" + escapeJson(descripcion) + "\","
                + "\"completadoEn\":" + completado + "}";
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    static String unescapeJson(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String validarDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripci\u00f3n no puede estar vac\u00eda");
        }
        return descripcion.trim();
    }

}
