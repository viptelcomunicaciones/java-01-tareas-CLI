package com.tareas.app;

import java.io.IOException;

import com.tareas.data.TareaRepository;
import com.tareas.services.TareaServicio;
import com.tareas.ui.TareaUI;

public class Main {

    public static void main(String[] args) throws IOException {
        var repositorio = new TareaRepository();
        var servicio = new TareaServicio();

        var guardadas = repositorio.cargar();
        if (!guardadas.isEmpty()) {
            servicio.cargarTareas(guardadas);
        }

        new TareaUI(servicio, repositorio).iniciar();
    }

}
