package com.tareas.services;

import com.tareas.models.Tarea;
import java.util.List;

public interface GestionTarea {

    void crearTarea(String descripcion);
    List<Tarea> listarTareas();
    List<Tarea> listarCompletadas();
    List<Tarea> listarPendientes();
    void completarTareas(List<String> ids);
    void toggleTarea(String id);
    void borrarTarea(String id);
    Tarea buscarPorId(String id);
    List<Tarea> getTareasList();
    void cargarTareas(List<Tarea> tareas);

}
