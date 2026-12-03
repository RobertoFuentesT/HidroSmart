package cl.ist.huertomvvm.ia;

/**
 * Representa una recomendación o alerta generada por el agente IA.
 */
public class Recomendacion {
    public enum Nivel {
        OK,          // Todo normal
        INFO,        // Informativo
        ADVERTENCIA, // Requiere atención
        CRITICO      // Urgente
    }

    private String titulo;
    private String descripcion;
    private Nivel nivel;
    private String topicAccion; // Topic MQTT para ejecutar la acción sugerida (null si no aplica)

    public Recomendacion(String titulo, String descripcion, Nivel nivel, String topicAccion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.nivel = nivel;
        this.topicAccion = topicAccion;
    }

    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public Nivel getNivel() { return nivel; }
    public String getTopicAccion() { return topicAccion; }
    public boolean tieneAccion() { return topicAccion != null && !topicAccion.isEmpty(); }
}
