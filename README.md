# Gestor de Tareas

Aplicaci\u00f3n de terminal interactiva (TUI) para gestionar tareas personales, desarrollada en **Java 21** con la biblioteca **Lanterna 3.1.1** y **Maven**.

Proyecto acad\u00e9mico del m\u00f3dulo Java Junior Developer.

---

## Requisitos

- **Java 21** (JDK 21 o superior)
- **Apache Maven 3.9+**
- Sistema operativo con entorno gr\u00e1fico (Swing)

---

## Comandos

| Comando | Descripci\u00f3n |
|---------|-----------------|
| `mvn compile` | Compilar c\u00f3digo fuente |
| `mvn clean compile exec:java` | Limpiar, compilar y ejecutar |
| `mvn package` | Generar JAR en `target/` |
| `java -cp "target/classes;...lanterna.jar" com.tareas.app.Main` | Ejecutar con classpath manual |

---

## Funcionalidades

1. **Crear tarea** \u2014 formulario con campo de texto
2. **Listar tareas** \u2014 todas con estado (Completada / Pendiente)
3. **Listar completadas** \u2014 solo las marcadas
4. **Listar pendientes** \u2014 solo las pendientes
5. **Completar tarea(s)** \u2014 botones clicables para alternar estado
6. **Borrar tarea** \u2014 botones clicables con confirmaci\u00f3n
7. **Salir** \u2014 cierra la aplicaci\u00f3n

Los datos se guardan autom\u00e1ticamente despu\u00e9s de crear, completar o borrar una tarea.

---

## Estructura del proyecto

```
tareas/
├── pom.xml                       # Maven: Java 21, Lanterna 3.1.1
├── README.md
├── AGENTS.md                     # Instrucciones para OpenCode
└── src/main/java/com/tareas/
    ├── app/
    │   └── Main.java             # Bootstrap (punto de entrada)
    ├── ui/
    │   └── TareaUI.java          # Interfaz de usuario con Lanterna
    ├── models/
    │   └── Tarea.java            # Entidad de dominio (UUID, descripci\u00f3n, fecha)
    ├── services/
    │   ├── GestionTarea.java     # Interfaz del servicio
    │   └── TareaServicio.java    # Implementaci\u00f3n (LinkedHashMap, Streams)
    └── data/
        └── TareaRepository.java  # Persistencia JSON manual
```

---

## Arquitectura y principios SOLID

### Separaci\u00f3n de capas

| Capa | Paquete | Responsabilidad |
|------|---------|-----------------|
| Presentaci\u00f3n | `ui` | Ventanas, botones, di\u00e1logos (Lanterna) |
| Aplicaci\u00f3n | `app` | Punto de entrada, orquestaci\u00f3n |
| Dominio | `models` | Entidades de negocio |
| Servicio | `services` | L\u00f3gica de negocio (CRUD, filtros) |
| Datos | `data` | Persistencia (lectura/escritura JSON) |

### Principios aplicados

**SRP (Single Responsibility)**: cada clase tiene una \u00fanica responsabilidad:
- `TareaUI` \u2192 solo la interfaz gr\u00e1fica
- `TareaServicio` \u2192 solo la l\u00f3gica de negocio
- `TareaRepository` \u2192 solo la persistencia

**DIP (Dependency Inversion)**: `TareaUI` depende de la interfaz `GestionTarea`, no de la implementaci\u00f3n concreta. Se puede cambiar la l\u00f3gica de negocio sin tocar la UI.

**OCP (Open-Closed)**: nuevas implementaciones de `GestionTarea` se pueden a\u00f1adir sin modificar `TareaUI`.

---

## Patrones de c\u00f3digo

### Creaci\u00f3n de tarea

```
[UI] Button("Guardar")
  \u2192 servicio.crearTarea(desc)
  \u2192 repositorio.guardar(servicio.getTareasList())
  \u2192 retroalimentaci\u00f3n al usuario (MessageDialog)
```

### Alternar completado (bot\u00f3n clicable)

```
[UI] Button("[ ] Comprar pan")
  \u2192 servicio.toggleTarea(id)
  \u2192 repositorio.guardar(...)
  \u2192 cerrar ventana actual
  \u2192 reabrir con estado actualizado
```

### Carga inicial

```
Main.main()
  \u2192 repositorio.cargar()
  \u2192 servicio.cargarTareas(lista)
  \u2192 new TareaUI(servicio, repo).iniciar()
```

---

## Persistencia

Los datos se guardan en `src/main/java/com/tareas/db/tareas.json` (formato JSON manual, sin bibliotecas externas). La aplicaci\u00f3n detecta autom\u00e1ticamente la ra\u00edz del proyecto buscando `pom.xml` o la ubicaci\u00f3n de las clases compiladas.

La ruta absoluta se imprime en cada guardado.

---

## Tecnolog\u00edas

| Tecnolog\u00eda | Versi\u00f3n | Prop\u00f3sito |
|---------------|-----------|--------------|
| Java SE | 21 | Lenguaje base |
| Apache Maven | 3.9+ | Build y dependencias |
| Lanterna | 3.1.1 | TUI (Text User Interface) |
| Swing | \u2014 | Ventana de terminal emulada |

---

## Licencia

Proyecto acad\u00e9mico \u2014 uso educativo.
