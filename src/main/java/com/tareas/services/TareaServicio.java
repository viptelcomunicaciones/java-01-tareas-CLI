package com.tareas.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.tareas.models.Tarea;

public class TareaServicio implements GestionTarea {

    private final Map<String, Tarea> listado;

    public TareaServicio() {
        this.listado = new LinkedHashMap<>();
    }

    @Override
    public void crearTarea(String descripcion) {
        Tarea tarea = new Tarea(descripcion);
        listado.put(tarea.getId(), tarea);
    }

    @Override
    public List<Tarea> listarTareas() {
        return new ArrayList<>(listado.values());
    }

    @Override
    public List<Tarea> listarCompletadas() {
        return listado.values().stream()
                .filter(Tarea::isCompletada)
                .collect(Collectors.toList());
    }

    @Override
    public List<Tarea> listarPendientes() {
        return listado.values().stream()
                .filter(t -> !t.isCompletada())
                .collect(Collectors.toList());
    }

    @Override
    public void completarTareas(List<String> ids) {
        Objects.requireNonNull(ids, "ids no puede ser null");
        Set<String> idSet = new HashSet<>(ids);
        for (String id : ids) {
            Tarea tarea = listado.get(id);
            if (tarea != null && !tarea.isCompletada()) {
                tarea.completarAhora();
            }
        }
        for (Tarea tarea : listado.values()) {
            if (!idSet.contains(tarea.getId())) {
                tarea.desmarcar();
            }
        }
    }

    @Override
    public void toggleTarea(String id) {
        Tarea tarea = listado.get(id);
        if (tarea == null) return;
        if (tarea.isCompletada()) {
            tarea.desmarcar();
        } else {
            tarea.completarAhora();
        }
    }

    @Override
    public void borrarTarea(String id) {
        listado.remove(id);
    }

    @Override
    public Tarea buscarPorId(String id) {
        return listado.get(id);
    }

    @Override
    public List<Tarea> getTareasList() {
        return new ArrayList<>(listado.values());
    }

    @Override
    public void cargarTareas(List<Tarea> tareas) {
        listado.clear();
        for (Tarea tarea : tareas) {
            listado.put(tarea.getId(), tarea);
        }
    }

}
