package cl.ist.huertomvvm.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Configuración de parámetros óptimos por tipo de cultivo.
 * Cada cultivo tiene rangos específicos de pH, TDS y temperatura.
 */
public class CultivoConfig {

    private final String nombre;
    private final String emoji;
    private final double phMin;
    private final double phMax;
    private final double tdsMin;
    private final double tdsMax;
    private final double tempMin;
    private final double tempMax;
    private final String descripcion;

    public CultivoConfig(String nombre, String emoji, double phMin, double phMax,
                         double tdsMin, double tdsMax, double tempMin, double tempMax,
                         String descripcion) {
        this.nombre = nombre;
        this.emoji = emoji;
        this.phMin = phMin;
        this.phMax = phMax;
        this.tdsMin = tdsMin;
        this.tdsMax = tdsMax;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.descripcion = descripcion;
    }

    // Catálogo de cultivos disponibles
    private static final Map<String, CultivoConfig> CULTIVOS = new LinkedHashMap<>();

    static {
        CULTIVOS.put("lechuga", new CultivoConfig(
                "Lechuga", "🥬",
                5.5, 6.5,    // pH
                560, 840,    // TDS (ppm)
                15.0, 25.0,  // Temperatura °C
                "Cultivo de ciclo corto, ideal para hidroponía. Crece rápido y tolera variaciones moderadas."
        ));

        CULTIVOS.put("tomate", new CultivoConfig(
                "Tomate", "🍅",
                5.8, 6.8,
                1400, 3500,
                18.0, 30.0,
                "Requiere buena iluminación y nutrientes. Alto consumo de agua y TDS elevado."
        ));

        CULTIVOS.put("albahaca", new CultivoConfig(
                "Albahaca", "🌿",
                5.5, 6.5,
                700, 1120,
                18.0, 28.0,
                "Hierba aromática de rápido crecimiento. Sensible a temperaturas bajas."
        ));

        CULTIVOS.put("frutilla", new CultivoConfig(
                "Frutilla", "🍓",
                5.5, 6.5,
                1000, 1400,
                15.0, 25.0,
                "Fruta que requiere pH estable y buena oxigenación en las raíces."
        ));

        CULTIVOS.put("espinaca", new CultivoConfig(
                "Espinaca", "🌱",
                6.0, 7.0,
                1260, 1610,
                10.0, 22.0,
                "Hoja verde nutritiva. Prefiere temperaturas frescas y TDS moderado."
        ));

        CULTIVOS.put("pepino", new CultivoConfig(
                "Pepino", "🥒",
                5.5, 6.0,
                1190, 1750,
                20.0, 30.0,
                "Crece rápidamente con alta demanda de agua y nutrientes."
        ));

        CULTIVOS.put("cilantro", new CultivoConfig(
                "Cilantro", "🌿",
                6.0, 7.0,
                560, 840,
                15.0, 25.0,
                "Hierba aromática de ciclo corto. Sensible al calor excesivo."
        ));

        CULTIVOS.put("menta", new CultivoConfig(
                "Menta", "🍃",
                5.5, 6.5,
                980, 1260,
                15.0, 25.0,
                "Planta aromática vigorosa. Requiere buena hidratación constante."
        ));
    }

    /**
     * Obtiene la configuración para un cultivo dado.
     * Si no existe, retorna valores por defecto (lechuga).
     */
    public static CultivoConfig obtenerConfig(String cultivo) {
        CultivoConfig config = CULTIVOS.get(cultivo.toLowerCase());
        return config != null ? config : CULTIVOS.get("lechuga");
    }

    /**
     * Retorna todos los cultivos disponibles.
     */
    public static Map<String, CultivoConfig> obtenerTodos() {
        return CULTIVOS;
    }

    /**
     * Retorna los nombres de cultivos como array para un Spinner.
     */
    public static String[] obtenerNombres() {
        String[] nombres = new String[CULTIVOS.size()];
        int i = 0;
        for (CultivoConfig config : CULTIVOS.values()) {
            nombres[i++] = config.emoji + " " + config.nombre;
        }
        return nombres;
    }

    /**
     * Retorna las keys de cultivos como array.
     */
    public static String[] obtenerKeys() {
        return CULTIVOS.keySet().toArray(new String[0]);
    }

    // Getters
    public String getNombre() { return nombre; }
    public String getEmoji() { return emoji; }
    public double getPhMin() { return phMin; }
    public double getPhMax() { return phMax; }
    public double getTdsMin() { return tdsMin; }
    public double getTdsMax() { return tdsMax; }
    public double getTempMin() { return tempMin; }
    public double getTempMax() { return tempMax; }
    public String getDescripcion() { return descripcion; }
}
