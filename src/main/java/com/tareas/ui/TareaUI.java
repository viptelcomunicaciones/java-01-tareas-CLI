package com.tareas.ui;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.BasicWindow;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.GridLayout;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFontConfiguration;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFrame;
import com.googlecode.lanterna.terminal.swing.TerminalEmulatorAutoCloseTrigger;
import com.googlecode.lanterna.terminal.swing.TerminalEmulatorColorConfiguration;
import com.googlecode.lanterna.terminal.swing.TerminalEmulatorDeviceConfiguration;

import com.tareas.data.TareaRepository;
import com.tareas.models.Tarea;
import com.tareas.services.GestionTarea;

public class TareaUI {

    private final GestionTarea servicio;
    private final TareaRepository repositorio;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public TareaUI(GestionTarea servicio, TareaRepository repositorio) {
        this.servicio = servicio;
        this.repositorio = repositorio;
    }

    public void iniciar() throws IOException {
        SwingTerminalFrame terminal = new SwingTerminalFrame(
                "Gestor de Tareas",
                new TerminalSize(120, 40),
                TerminalEmulatorDeviceConfiguration.getDefault(),
                SwingTerminalFontConfiguration.getDefault(),
                TerminalEmulatorColorConfiguration.getDefault(),
                TerminalEmulatorAutoCloseTrigger.CloseOnExitPrivateMode);
        terminal.setVisible(true);

        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen);
        Window ventana = new BasicWindow("");
        ventana.setHints(List.of(Window.Hint.CENTERED));

        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.addComponent(new EmptySpace(new TerminalSize(1, 1)));
        panel.addComponent(new Label("  GESTOR DE TAREAS  "));
        panel.addComponent(new Label("  -----------------  "));
        panel.addComponent(new EmptySpace(new TerminalSize(1, 1)));

        panel.addComponent(new Button("1. Crear tarea", () -> mostrarCrearTarea(gui)));
        panel.addComponent(new Button("2. Listar tareas", () -> mostrarLista(gui, servicio.listarTareas(), "Todas las Tareas")));
        panel.addComponent(new Button("3. Listar completadas", () -> mostrarLista(gui, servicio.listarCompletadas(), "Completadas")));
        panel.addComponent(new Button("4. Listar pendientes", () -> mostrarLista(gui, servicio.listarPendientes(), "Pendientes")));
        panel.addComponent(new Button("5. Completar tarea(s)", () -> mostrarCompletarTareas(gui)));
        panel.addComponent(new Button("6. Borrar tarea", () -> mostrarBorrarTarea(gui)));
        panel.addComponent(new EmptySpace(new TerminalSize(1, 1)));
        panel.addComponent(new Button("0. Salir", ventana::close));

        ventana.setComponent(panel);
        gui.addWindowAndWait(ventana);
        screen.stopScreen();
    }

    private void mostrarCrearTarea(MultiWindowTextGUI gui) {
        Window w = new BasicWindow("Crear Tarea");
        Panel p = new Panel(new GridLayout(2).setVerticalSpacing(1).setHorizontalSpacing(2));
        TextBox descBox = new TextBox().setPreferredSize(new TerminalSize(30, 1));

        p.addComponent(new Label("Descripci\u00f3n:"));
        p.addComponent(descBox);
        p.addComponent(new Button("Guardar", () -> {
            String desc = descBox.getText().trim();
            if (desc.isEmpty()) {
                mostrarError(gui, "La descripci\u00f3n no puede estar vac\u00eda.");
                return;
            }
            servicio.crearTarea(desc);
            repositorio.guardar(servicio.getTareasList());
            mostrarInfo(gui, "\u00c9xito", "Tarea creada exitosamente.");
            w.close();
        }));
        p.addComponent(new Button("Cancelar", w::close));
        w.setComponent(p);
        gui.addWindow(w);
    }

    private void mostrarLista(MultiWindowTextGUI gui, List<Tarea> tareas, String titulo) {
        if (tareas.isEmpty()) {
            mostrarInfo(gui, titulo, "No hay tareas " + titulo.toLowerCase() + ".");
            return;
        }
        mostrarInfo(gui, titulo, formatearLista(tareas));
    }

    private void mostrarCompletarTareas(MultiWindowTextGUI gui) {
        List<Tarea> tareas = servicio.listarTareas();
        if (tareas.isEmpty()) {
            mostrarInfo(gui, "Completar", "No hay tareas.");
            return;
        }
        Window w = new BasicWindow("Completar Tarea(s)");
        Panel p = new Panel(new LinearLayout(Direction.VERTICAL));
        p.addComponent(new Label("Haga clic en una tarea para alternar su estado:"));
        p.addComponent(new EmptySpace(new TerminalSize(1, 1)));
        for (Tarea t : tareas) {
            String marca = t.isCompletada() ? "[X]" : "[ ]";
            p.addComponent(new Button(marca + " " + t.getDescripcion(), () -> {
                servicio.toggleTarea(t.getId());
                repositorio.guardar(servicio.getTareasList());
                w.close();
                mostrarCompletarTareas(gui);
            }));
        }
        p.addComponent(new EmptySpace(new TerminalSize(1, 1)));
        p.addComponent(new Button("Cerrar", w::close));
        w.setComponent(p);
        gui.addWindow(w);
    }

    private void mostrarBorrarTarea(MultiWindowTextGUI gui) {
        List<Tarea> tareas = servicio.listarTareas();
        if (tareas.isEmpty()) {
            mostrarInfo(gui, "Borrar", "No hay tareas.");
            return;
        }
        Window w = new BasicWindow("Borrar Tarea");
        Panel p = new Panel(new LinearLayout(Direction.VERTICAL));
        p.addComponent(new Label("Haga clic en la tarea que desea borrar:"));
        p.addComponent(new EmptySpace(new TerminalSize(1, 1)));
        for (Tarea t : tareas) {
            p.addComponent(new Button(t.getDescripcion(), () -> {
                MessageDialogButton confirmar = MessageDialog.showMessageDialog(gui, "Confirmar",
                        "\u00bfEst\u00e1 seguro de borrar \"" + t.getDescripcion() + "\"?",
                        MessageDialogButton.Yes, MessageDialogButton.No);
                if (confirmar == MessageDialogButton.Yes) {
                    servicio.borrarTarea(t.getId());
                    repositorio.guardar(servicio.getTareasList());
                    w.close();
                    mostrarBorrarTarea(gui);
                }
            }));
        }
        p.addComponent(new EmptySpace(new TerminalSize(1, 1)));
        p.addComponent(new Button("Cancelar", w::close));
        w.setComponent(p);
        gui.addWindow(w);
    }

    private String formatearLista(List<Tarea> tareas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tareas.size(); i++) {
            Tarea t = tareas.get(i);
            sb.append(i + 1).append(". ").append(t.getDescripcion()).append(" :: ");
            if (t.isCompletada()) {
                sb.append("Completada (").append(t.getCompletadoEn().format(FMT)).append(")");
            } else {
                sb.append("Pendiente");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private static void mostrarInfo(MultiWindowTextGUI gui, String titulo, String mensaje) {
        MessageDialog.showMessageDialog(gui, titulo, mensaje);
    }

    private static void mostrarError(MultiWindowTextGUI gui, String mensaje) {
        MessageDialog.showMessageDialog(gui, "Error", mensaje);
    }

}
