package cl.ist.huertomvvm.model;

public class ActuadorState {
    private String nombre;
    private boolean encendido;
    private String topicCmd;

    public ActuadorState(String nombre, String topicCmd) {
        this.nombre = nombre;
        this.topicCmd = topicCmd;
        this.encendido = false;
    }

    public String getNombre() { return nombre; }
    public boolean isEncendido() { return encendido; }
    public void setEncendido(boolean v) { encendido = v; }
    public String getTopicCmd() { return topicCmd; }
}