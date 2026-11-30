package aula.tareas.entity;

import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

public class TareaEntityXml {
    @JacksonXmlProperty(localName = "id")
    private Long idTarea;

    @JacksonXmlProperty(localName = "titulo")
    private String nombreTarea;

    public TareaEntityXml() {}

    public TareaEntityXml(Long idTarea, String nombreTarea) {
        this.idTarea = idTarea;
        this.nombreTarea = nombreTarea;
    }

    public Long getIdTarea() {
        return idTarea;
    }

    public void setIdTarea(Long idTarea) {
        this.idTarea = idTarea;
    }

    public String getNombreTarea() {
        return nombreTarea;
    }

    public void setNombreTarea(String nombreTarea) {
        this.nombreTarea = nombreTarea;
    }
}
