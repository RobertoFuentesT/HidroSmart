package cl.ist.huertomvvm.model;

public class AccesoLog {
    private String uid;
    private String nombre;
    private boolean autorizado;
    private String timestamp;

    public AccesoLog() {}

    public String getUid() { return uid; }
    public String getNombre() { return nombre; }
    public boolean isAutorizado() { return autorizado; }
    public String getTimestamp() { return timestamp; }

    public void setUid(String v) { uid = v; }
    public void setNombre(String v) { nombre = v; }
    public void setAutorizado(boolean v) { autorizado = v; }
    public void setTimestamp(String v) { timestamp = v; }
}