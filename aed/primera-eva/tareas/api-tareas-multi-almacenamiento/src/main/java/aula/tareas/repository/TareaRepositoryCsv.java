package aula.tareas.repository;

import aula.tareas.entity.TareaEntityCsv;
import aula.tareas.mapper.TareaMapperCsv;
import aula.tareas.modelo.Tarea;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryCsv")
public class TareaRepositoryCsv implements ITareaRepository {
    private final Path path;

    public TareaRepositoryCsv() {
        this(Path.of("data", "tarea.csv"));
    }

    public TareaRepositoryCsv(Path path) {
        this.path = path;
    }

    private static final CSVFormat ENTRADA = CSVFormat.DEFAULT.builder()
            .setHeader().setSkipHeaderRecord(true).get();
    private static final CSVFormat SALIDA = CSVFormat.DEFAULT.builder()
            .setHeader("id", "titulo").get();

    @Override
    public synchronized List<Tarea> findAll() {
        return readAll();
    }

    @Override
    public synchronized Optional<Tarea> findById(long id) {
        return readAll().stream()
                .filter(t -> t.identificador() != null && t.identificador() == id)
                .findFirst();
    }

    @Override
    public synchronized Tarea create(Tarea tarea) {
        List<Tarea> tareas = new ArrayList<>(readAll());
        long maxId = tareas.stream()
                .mapToLong(t -> t.identificador() != null ? t.identificador() : 0L)
                .max()
                .orElse(0L);
        long nuevoId = maxId + 1;
        Tarea creada = new Tarea(nuevoId, tarea.nombre());
        tareas.add(creada);
        saveAll(tareas);
        return creada;
    }

    @Override
    public synchronized Optional<Tarea> update(Tarea tarea) {
        List<Tarea> tareas = new ArrayList<>(readAll());
        int index = -1;
        for (int i = 0; i < tareas.size(); i++) {
            if (tareas.get(i).identificador() != null && tareas.get(i).identificador().equals(tarea.identificador())) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            return Optional.empty();
        }
        tareas.set(index, tarea);
        saveAll(tareas);
        return Optional.of(tarea);
    }

    @Override
    public synchronized boolean delete(long id) {
        List<Tarea> tareas = new ArrayList<>(readAll());
        boolean removed = tareas.removeIf(t -> t.identificador() != null && t.identificador() == id);
        if (removed) {
            saveAll(tareas);
        }
        return removed;
    }

    private List<Tarea> readAll() {
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        List<Tarea> lista = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            try (CSVParser parser = ENTRADA.parse(reader)) {
                for (CSVRecord record : parser) {
                    String idStr = record.get("id");
                    String titulo = record.get("titulo");
                    Long id = idStr != null && !idStr.isBlank() ? Long.parseLong(idStr.trim()) : null;
                    lista.add(TareaMapperCsv.toDomain(new TareaEntityCsv(id, titulo)));
                }
            }
        } catch (IllegalArgumentException e) {
            return new ArrayList<>();
        } catch (IOException e) {
            throw new UncheckedIOException("Error leyendo CSV", e);
        }
        return lista;
    }

    private void saveAll(List<Tarea> tareas) {
        try {
            if (path.getParent() != null && !Files.exists(path.getParent())) {
                Files.createDirectories(path.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8);
                 CSVPrinter printer = new CSVPrinter(writer, SALIDA)) {
                for (Tarea t : tareas) {
                    TareaEntityCsv entity = TareaMapperCsv.toEntity(t);
                    printer.printRecord(entity.getIdTarea(), entity.getNombreTarea());
                }
                printer.flush();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Error escribiendo CSV", e);
        }
    }
}
