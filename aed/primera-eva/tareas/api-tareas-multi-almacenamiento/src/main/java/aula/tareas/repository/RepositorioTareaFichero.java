package aula.tareas.repository;

import aula.tareas.modelo.Tarea;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** CRUD compartido por los formatos de fichero, con lectura del fichero en cada operacion. */
abstract class RepositorioTareaFichero implements ITareaRepository {
    abstract List<Tarea> readAll();
    abstract void writeAll(List<Tarea> tareas);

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
        writeAll(tareas);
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
        writeAll(tareas);
        return Optional.of(tarea);
    }

    @Override
    public synchronized boolean delete(long id) {
        List<Tarea> tareas = new ArrayList<>(readAll());
        boolean removed = tareas.removeIf(t -> t.identificador() != null && t.identificador() == id);
        if (removed) {
            writeAll(tareas);
        }
        return removed;
    }
}
