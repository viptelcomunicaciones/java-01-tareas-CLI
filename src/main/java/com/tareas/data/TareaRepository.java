package com.tareas.data;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.tareas.models.Tarea;

public class TareaRepository {

    private static final String FILE_NAME = "db/tareas.json";
    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private File getDataFile() {
        File projectRoot = findProjectRoot();
        return new File(projectRoot, "src/main/java/com/tareas/" + FILE_NAME);
    }

    private static File findProjectRoot() {
        File dir = fromClassLocation();
        if (dir != null) return dir;
        dir = fromPomSearch();
        if (dir != null) return dir;
        return new File(System.getProperty("user.dir"));
    }

    private static File fromClassLocation() {
        try {
            ProtectionDomain domain = TareaRepository.class.getProtectionDomain();
            CodeSource source = domain.getCodeSource();
            if (source == null) return null;
            URI location = source.getLocation().toURI();
            File loc = new File(location);
            if (loc.isDirectory() && loc.getName().equals("classes")) {
                return loc.getParentFile().getParentFile();
            }
            if (loc.isFile() && loc.getName().endsWith(".jar")) {
                return loc.getParentFile();
            }
        } catch (URISyntaxException | SecurityException e) {
            // fall through
        }
        return null;
    }

    private static File fromPomSearch() {
        File dir = new File(System.getProperty("user.dir"));
        while (dir != null) {
            if (new File(dir, "pom.xml").exists()) return dir;
            File[] children = dir.listFiles(File::isDirectory);
            if (children != null) {
                for (File child : children) {
                    if (new File(child, "pom.xml").exists()) return child;
                }
            }
            dir = dir.getParentFile();
        }
        return null;
    }

    public void guardar(List<Tarea> tareas) {
        File file = getDataFile();
        file.getParentFile().mkdirs();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(toJsonArray(tareas));
            System.out.println("Datos guardados en: " + file.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Error al guardar tareas: " + e.getMessage());
        }
    }

    public List<Tarea> cargar() {
        File file = getDataFile();
        if (!file.exists()) return new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
            return JsonParser.parseArray(content.toString());
        } catch (IOException e) {
            System.out.println("Error al cargar tareas: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private static String toJsonArray(List<Tarea> tareas) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < tareas.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(tareas.get(i).toJson());
        }
        sb.append("]");
        return sb.toString();
    }

    private static class JsonParser {

        static List<Tarea> parseArray(String json) {
            List<Tarea> tareas = new ArrayList<>();
            json = json.trim();
            if (json.equals("[]") || json.isEmpty()) return tareas;
            json = json.substring(1, json.length() - 1).trim();
            int depth = 0;
            int start = 0;
            for (int i = 0; i < json.length(); i++) {
                char c = json.charAt(i);
                if (c == '{') {
                    if (depth == 0) start = i;
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0) {
                        Tarea t = parseObject(json.substring(start, i + 1));
                        if (t != null) tareas.add(t);
                    }
                }
            }
            return tareas;
        }

        private static Tarea parseObject(String obj) {
            String id = extractString(obj, "id");
            String desc = extractString(obj, "descripcion");
            String completadoRaw = extractRaw(obj, "completadoEn");
            if (id == null || desc == null) return null;
            LocalDateTime completadoEn = null;
            if (completadoRaw != null && !completadoRaw.equals("null")) {
                completadoEn = LocalDateTime.parse(completadoRaw, ISO_FORMAT);
            }
            return new Tarea(id, desc, completadoEn);
        }

        private static String extractString(String json, String key) {
            String search = "\"" + key + "\":\"";
            int idx = json.indexOf(search);
            if (idx == -1) return null;
            idx += search.length();
            return readQuotedValue(json, idx);
        }

        private static String extractRaw(String json, String key) {
            String search = "\"" + key + "\":";
            int idx = json.indexOf(search);
            if (idx == -1) return null;
            idx += search.length();
            if (json.substring(idx).startsWith("null")) return "null";
            if (json.charAt(idx) == '"') return readQuotedValue(json, idx + 1);
            return null;
        }

        private static String readQuotedValue(String json, int start) {
            StringBuilder value = new StringBuilder();
            int idx = start;
            while (idx < json.length()) {
                char c = json.charAt(idx);
                if (c == '\\') {
                    idx++;
                    if (idx < json.length()) {
                        value.append(json.charAt(idx));
                        idx++;
                    }
                } else if (c == '"') {
                    break;
                } else {
                    value.append(c);
                    idx++;
                }
            }
            return value.toString();
        }

    }

}
