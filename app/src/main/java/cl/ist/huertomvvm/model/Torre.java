package cl.ist.huertomvvm.model;

/**
 * Modelo de torre hidropónica almacenada en Firestore.
 * Colección: torres/{torreId}
 */
public class Torre {
    private String id;
    private String nombre;        // Ej: "Torre 1", "Torre A"
    private String cultivo;       // Ej: "lechuga", "tomate", "albahaca", "frutilla"
    private String ubicacion;     // Ej: "Invernadero 1", "Sala principal"
    private int cantidadPlantas;  // Cantidad de plantas en la torre
    private String estado;        // "activa", "mantenimiento", "inactiva"
    private long fechaCreacion;

    // Parámetros óptimos según el cultivo
    private double phMinimo;
    private double phMaximo;
    private double tdsMinimo;
    private double tdsMaximo;
    private double tempMinima;
    private double tempMaxima;

    // Constructor vacío requerido por Firestore
    public Torre() {}

    public Torre(String nombre, String cultivo, String ubicacion, int cantidadPlantas) {
        this.nombre = nombre;
        this.cultivo = cultivo;
        this.ubicacion = ubicacion;
        this.cantidadPlantas = cantidadPlantas;
        this.estado = "activa";
        this.fechaCreacion = System.currentTimeMillis();

        // Aplicar parámetros según el cultivo
        CultivoConfig config = CultivoConfig.obtenerConfig(cultivo);
        this.phMinimo = config.getPhMin();
        this.phMaximo = config.getPhMax();
        this.tdsMinimo = config.getTdsMin();
        this.tdsMaximo = config.getTdsMax();
        this.tempMinima = config.getTempMin();
        this.tempMaxima = config.getTempMax();
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCultivo() { return cultivo; }
    public void setCultivo(String cultivo) { this.cultivo = cultivo; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public int getCantidadPlantas() { return cantidadPlantas; }
    public void setCantidadPlantas(int cantidadPlantas) { this.cantidadPlantas = cantidadPlantas; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public long getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(long fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public double getPhMinimo() { return phMinimo; }
    public void setPhMinimo(double phMinimo) { this.phMinimo = phMinimo; }

    public double getPhMaximo() { return phMaximo; }
    public void setPhMaximo(double phMaximo) { this.phMaximo = phMaximo; }

    public double getTdsMinimo() { return tdsMinimo; }
    public void setTdsMinimo(double tdsMinimo) { this.tdsMinimo = tdsMinimo; }

    public double getTdsMaximo() { return tdsMaximo; }
    public void setTdsMaximo(double tdsMaximo) { this.tdsMaximo = tdsMaximo; }

    public double getTempMinima() { return tempMinima; }
    public void setTempMinima(double tempMinima) { this.tempMinima = tempMinima; }

    public double getTempMaxima() { return tempMaxima; }
    public void setTempMaxima(double tempMaxima) { this.tempMaxima = tempMaxima; }
}
