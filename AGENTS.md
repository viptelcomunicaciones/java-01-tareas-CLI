# tareas

CLI task manager — Java 21, Maven, Lanterna 3.1.1 TUI.

## Build & Run

```sh
mvn clean compile exec:java               # build + run (recommended)
mvn package                               # JAR in target/
java -cp "target/classes;...lanterna.jar" com.tareas.app.Main
```

Data persists to `src/main/java/com/tareas/db/tareas.json` (auto-created on first save). The absolute path is printed on each save — run from anywhere inside `proyecto3/` or `tareas/`; the app auto-detects the project root.

## Architecture

```
src/main/java/com/tareas/
├── app/Main.java              entrypoint (bootstrap only)
├── ui/TareaUI.java            Lanterna window, buttons, dialogs
├── models/Tarea.java          domain entity (UUID, descripcion, completadoEn)
├── services/
│   ├── GestionTarea.java      interface (CRUD contract)
│   └── TareaServicio.java     impl — LinkedHashMap, toggle, filter
└── data/TareaRepository.java  JSON read/write (manual, no Jackson/Gson)
```

## SOLID applied

- **SRP**: `TareaUI` handles only UI; business logic is in `TareaServicio`
- **DIP**: `TareaUI` depends on `GestionTarea` (interface), not on concrete impl
- **OCP**: new service impls can be swapped in without touching UI

## Menu Options

1. Crear tarea — TextBox input + Guardar/Cancelar
2. Listar tareas — MessageDialog con todas + estado
3. Listar completadas
4. Listar pendientes
5. Completar tarea(s) — botones clicables, alternan [X]/[ ]
6. Borrar tarea — botones clicables, confirmaci\u00f3n Yes/No
0. Salir

Persistence auto-saves after every create/complete/delete.

## Notes

- Java 21 via `<maven.compiler.source/target>` in `pom.xml`
- Lanterna 3.1.1 (`com.googlecode.lanterna`) — only dependency
- JSON written by hand (StringBuilder, inner class `JsonParser`) — safe only for this app's format
- `SwingTerminalFrame` requires `setVisible(true)` before `screen.startScreen()`
- Tests: none configured (no test deps in `pom.xml`)
