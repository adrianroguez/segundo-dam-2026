package aula.tareas.repository;

import aula.tareas.entity.TareaEntityXml;
import aula.tareas.mapper.TareaMapperXml;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import com.fasterxml.jackson.annotation.JsonRootName;
import tools.jackson.core.JacksonException;
import tools.jackson.dataformat.xml.XmlMapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Repository
@Qualifier("tareaRepositoryXml")
public class TareaRepositoryXml extends RepositorioTareaFichero {
    private final Path path;
    private final XmlMapper mapper = XmlMapper.builder()
            .defaultUseWrapper(false)
            .build();

    public TareaRepositoryXml() {
        this(Path.of("data", "tarea.xml"));
    }

    public TareaRepositoryXml(Path path) {
        this.path = path;
    }

    @JsonRootName("tareas")
    public static class DocumentoXml {
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "tarea")
        private List<TareaEntityXml> tareas;

        public DocumentoXml() {}

        public DocumentoXml(List<TareaEntityXml> tareas) {
            this.tareas = tareas;
        }

        public List<TareaEntityXml> getTareas() {
            return tareas;
        }

        public void setTareas(List<TareaEntityXml> tareas) {
            this.tareas = tareas;
        }
    }

    @Override
    List<Tarea> readAll() {
        if (!Files.exists(path) || path.toFile().length() == 0) {
            return new ArrayList<>();
        }
        try {
            DocumentoXml doc = mapper.readValue(path.toFile(), DocumentoXml.class);
            if (doc == null || doc.getTareas() == null) {
                return new ArrayList<>();
            }
            return doc.getTareas().stream().map(TareaMapperXml::toDomain).toList();
        } catch (JacksonException e) {
            throw new RuntimeException("Error leyendo XML", e);
        }
    }

    @Override
    void writeAll(List<Tarea> tareas) {
        try {
            if (path.getParent() != null && !Files.exists(path.getParent())) {
                Files.createDirectories(path.getParent());
            }
            List<TareaEntityXml> entities = tareas.stream().map(TareaMapperXml::toEntity).toList();
            DocumentoXml doc = new DocumentoXml(entities);
            mapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), doc);
        } catch (IOException e) {
            throw new UncheckedIOException("Error creando directorio", e);
        } catch (JacksonException e) {
            throw new RuntimeException("Error escribiendo XML", e);
        }
    }
}
