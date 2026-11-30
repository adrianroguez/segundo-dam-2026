package aula.tareas.repository;

import aula.tareas.entity.TareaEntityJson;
import aula.tareas.mapper.TareaMapperJson;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryJson")
public class TareaRepositoryJson implements ITareaRepository {
    private final Path path;
    private final JsonMapper mapper;

    @Autowired
    public TareaRepositoryJson(JsonMapper mapper) {
        this(Path.of("data", "tarea.json"), mapper);
    }

    public TareaRepositoryJson(Path path, JsonMapper mapper) {
        this.path = path;
        this.mapper = mapper;
    }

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
        if (!Files.exists(path) || path.toFile().length() == 0) {
            return new ArrayList<>();
        }
        try {
            List<TareaEntityJson> entities = mapper.readValue(path.toFile(), new TypeReference<List<TareaEntityJson>>() {});
            if (entities == null) {
                return new ArrayList<>();
            }
            return entities.stream().map(TareaMapperJson::toDomain).toList();
        } catch (JacksonException e) {
            throw new RuntimeException("Error leyendo JSON", e);
        }
    }

    private void saveAll(List<Tarea> tareas) {
        try {
            if (path.getParent() != null && !Files.exists(path.getParent())) {
                Files.createDirectories(path.getParent());
            }
            List<TareaEntityJson> entities = tareas.stream().map(TareaMapperJson::toEntity).toList();
            mapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), entities);
        } catch (IOException e) {
            throw new UncheckedIOException("Error creando directorio", e);
        } catch (JacksonException e) {
            throw new RuntimeException("Error escribiendo JSON", e);
        }
    }
}
