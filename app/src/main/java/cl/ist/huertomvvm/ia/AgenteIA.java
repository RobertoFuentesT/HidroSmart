package cl.ist.huertomvvm.ia;

import cl.ist.huertomvvm.model.SensorData;
import cl.ist.huertomvvm.data.HuertoRepository;
import java.util.ArrayList;
import java.util.List;

/**
 * Agente de Inteligencia Artificial para el Huerto Hidropónico HXH.
 * Analiza datos de sensores, genera recomendaciones, alertas inteligentes,
 * controla actuadores automáticamente y responde consultas del usuario.
 */
public class AgenteIA {
    private static AgenteIA instance;
    private HuertoRepository repo;
    private boolean modoAutomatico = false;
    private List<String> historialAcciones = new ArrayList<>();

    // Umbrales óptimos para hidroponía (lechuga/albahaca)
    public static final float PH_MIN = 5.5f;
    public static final float PH_MAX = 6.5f;
    public static final float PH_CRITICO_MIN = 4.5f;
    public static final float PH_CRITICO_MAX = 7.5f;

    public static final float TDS_MIN = 500f;
    public static final float TDS_MAX = 1200f;
    public static final float TDS_CRITICO_MAX = 1800f;

    public static final float TEMP_AMB_MIN = 18f;
    public static final float TEMP_AMB_MAX = 30f;
    public static final float TEMP_AMB_CRITICO = 35f;

    public static final float TEMP_AGUA_MIN = 18f;
    public static final float TEMP_AGUA_MAX = 24f;

    public static final float HUMEDAD_MIN = 50f;
    public static final float HUMEDAD_MAX = 80f;

    public static final float LUZ_MIN = 300f;
    public static final float LUZ_MAX = 800f;

    private AgenteIA() {
        repo = HuertoRepository.getInstance();
    }

    public static AgenteIA getInstance() {
        if (instance == null) instance = new AgenteIA();
        return instance;
    }

    // ══════════════════════════════════════════
    // RECOMENDACIONES AUTOMÁTICAS
    // ══════════════════════════════════════════

    public List<Recomendacion> analizarSensores(SensorData datos) {
        List<Recomendacion> recomendaciones = new ArrayList<>();
        if (datos == null) return recomendaciones;

        // pH
        if (datos.getPh() < PH_MIN) {
            recomendaciones.add(new Recomendacion(
                    "pH Bajo (" + String.format("%.1f", datos.getPh()) + ")",
                    "El pH está por debajo del rango óptimo (" + PH_MIN + "-" + PH_MAX + "). " +
                    "Recomendación: Activar bomba pH Up para elevar el nivel.",
                    datos.getPh() < PH_CRITICO_MIN ? Recomendacion.Nivel.CRITICO : Recomendacion.Nivel.ADVERTENCIA,
                    "huerto/phup/cmd"
            ));
        } else if (datos.getPh() > PH_MAX) {
            recomendaciones.add(new Recomendacion(
                    "pH Alto (" + String.format("%.1f", datos.getPh()) + ")",
                    "El pH está por encima del rango óptimo. " +
                    "Recomendación: Activar bomba pH Down para reducirlo.",
                    datos.getPh() > PH_CRITICO_MAX ? Recomendacion.Nivel.CRITICO : Recomendacion.Nivel.ADVERTENCIA,
                    "huerto/phdown/cmd"
            ));
        }

        // TDS / Nutrientes
        if (datos.getTds() < TDS_MIN) {
            recomendaciones.add(new Recomendacion(
                    "Nutrientes Bajos (" + (int) datos.getTds() + " ppm)",
                    "El nivel de nutrientes está bajo el mínimo recomendado (" + (int) TDS_MIN + " ppm). " +
                    "Recomendación: Activar bomba de nutrientes.",
                    Recomendacion.Nivel.ADVERTENCIA,
                    "huerto/nutrientes/cmd"
            ));
        } else if (datos.getTds() > TDS_MAX) {
            recomendaciones.add(new Recomendacion(
                    "Nutrientes Altos (" + (int) datos.getTds() + " ppm)",
                    "El TDS excede el rango óptimo. Considerar diluir la solución con agua limpia.",
                    datos.getTds() > TDS_CRITICO_MAX ? Recomendacion.Nivel.CRITICO : Recomendacion.Nivel.ADVERTENCIA,
                    null
            ));
        }

        // Temperatura ambiente
        if (datos.getTemperature() > TEMP_AMB_MAX) {
            recomendaciones.add(new Recomendacion(
                    "Temperatura Alta (" + String.format("%.1f", datos.getTemperature()) + "°C)",
                    "La temperatura supera los " + (int) TEMP_AMB_MAX + "°C. " +
                    "Recomendación: Activar ventilador para enfriar el ambiente.",
                    datos.getTemperature() > TEMP_AMB_CRITICO ? Recomendacion.Nivel.CRITICO : Recomendacion.Nivel.ADVERTENCIA,
                    "huerto/ventilador/cmd"
            ));
        } else if (datos.getTemperature() < TEMP_AMB_MIN) {
            recomendaciones.add(new Recomendacion(
                    "Temperatura Baja (" + String.format("%.1f", datos.getTemperature()) + "°C)",
                    "La temperatura está por debajo de " + (int) TEMP_AMB_MIN + "°C. Las plantas pueden sufrir estrés por frío.",
                    Recomendacion.Nivel.ADVERTENCIA,
                    null
            ));
        }

        // Temperatura del agua
        if (datos.getWaterTemp() > TEMP_AGUA_MAX) {
            recomendaciones.add(new Recomendacion(
                    "Agua Caliente (" + String.format("%.1f", datos.getWaterTemp()) + "°C)",
                    "La temperatura del agua supera los " + (int) TEMP_AGUA_MAX + "°C. " +
                    "El oxígeno disuelto disminuye y las raíces pueden dañarse.",
                    Recomendacion.Nivel.ADVERTENCIA,
                    null
            ));
        }

        // Humedad
        if (datos.getHumidity() < HUMEDAD_MIN) {
            recomendaciones.add(new Recomendacion(
                    "Humedad Baja (" + (int) datos.getHumidity() + "%)",
                    "La humedad relativa está bajo " + (int) HUMEDAD_MIN + "%. Las plantas pueden deshidratarse.",
                    Recomendacion.Nivel.INFO,
                    null
            ));
        } else if (datos.getHumidity() > HUMEDAD_MAX) {
            recomendaciones.add(new Recomendacion(
                    "Humedad Alta (" + (int) datos.getHumidity() + "%)",
                    "La humedad excede " + (int) HUMEDAD_MAX + "%. Riesgo de hongos. Activar ventilación.",
                    Recomendacion.Nivel.ADVERTENCIA,
                    "huerto/ventilador/cmd"
            ));
        }

        // Luz
        if (datos.getLight() < LUZ_MIN) {
            recomendaciones.add(new Recomendacion(
                    "Luz Insuficiente (" + (int) datos.getLight() + ")",
                    "El nivel de luz está bajo. Recomendación: Activar LED grow para suplementar.",
                    Recomendacion.Nivel.INFO,
                    "huerto/led/cmd"
            ));
        }

        // Nivel de agua
        if (!datos.isWaterLevel()) {
            recomendaciones.add(new Recomendacion(
                    "¡Nivel de Agua BAJO!",
                    "El flotador indica nivel bajo en el estanque. Rellenar urgentemente para evitar que la bomba trabaje en seco.",
                    Recomendacion.Nivel.CRITICO,
                    null
            ));
        }

        // Si todo está bien
        if (recomendaciones.isEmpty()) {
            recomendaciones.add(new Recomendacion(
                    "Todo en Orden ✓",
                    "Todos los parámetros están dentro del rango óptimo. El huerto está funcionando correctamente.",
                    Recomendacion.Nivel.OK,
                    null
            ));
        }

        return recomendaciones;
    }

    // ══════════════════════════════════════════
    // CONTROL AUTOMÁTICO
    // ══════════════════════════════════════════

    public void setModoAutomatico(boolean activar) {
        this.modoAutomatico = activar;
    }

    public boolean isModoAutomatico() {
        return modoAutomatico;
    }

    /**
     * Ejecuta el control automático basado en los datos de sensores.
     * Retorna lista de acciones tomadas.
     */
    public List<String> ejecutarControlAutomatico(SensorData datos) {
        List<String> acciones = new ArrayList<>();
        if (datos == null || !modoAutomatico) return acciones;

        // pH bajo → activar pH Up
        if (datos.getPh() < PH_MIN && datos.getPh() > 0) {
            repo.enviarComando("huerto/phup/cmd", true);
            String accion = "pH bajo (" + String.format("%.1f", datos.getPh()) + ") → Bomba pH Up activada";
            acciones.add(accion);
            historialAcciones.add(0, accion);
        }

        // pH alto → activar pH Down
        if (datos.getPh() > PH_MAX) {
            repo.enviarComando("huerto/phdown/cmd", true);
            String accion = "pH alto (" + String.format("%.1f", datos.getPh()) + ") → Bomba pH Down activada";
            acciones.add(accion);
            historialAcciones.add(0, accion);
        }

        // TDS bajo → agregar nutrientes
        if (datos.getTds() < TDS_MIN && datos.getTds() > 0) {
            repo.enviarComando("huerto/nutrientes/cmd", true);
            String accion = "TDS bajo (" + (int) datos.getTds() + " ppm) → Bomba nutrientes activada";
            acciones.add(accion);
            historialAcciones.add(0, accion);
        }

        // Temp alta → encender ventilador
        if (datos.getTemperature() > TEMP_AMB_MAX) {
            repo.enviarComando("huerto/ventilador/cmd", true);
            String accion = "Temp alta (" + String.format("%.1f", datos.getTemperature()) + "°C) → Ventilador activado";
            acciones.add(accion);
            historialAcciones.add(0, accion);
        }

        // Humedad alta → encender ventilador
        if (datos.getHumidity() > HUMEDAD_MAX) {
            repo.enviarComando("huerto/ventilador/cmd", true);
            String accion = "Humedad alta (" + (int) datos.getHumidity() + "%) → Ventilador activado";
            acciones.add(accion);
            historialAcciones.add(0, accion);
        }

        // Poca luz → encender LED grow
        if (datos.getLight() < LUZ_MIN) {
            repo.enviarComando("huerto/led/cmd", true);
            String accion = "Luz baja (" + (int) datos.getLight() + ") → LED grow activado";
            acciones.add(accion);
            historialAcciones.add(0, accion);
        }

        // Limitar historial a 100 entradas
        if (historialAcciones.size() > 100) {
            historialAcciones = new ArrayList<>(historialAcciones.subList(0, 100));
        }

        return acciones;
    }

    public List<String> getHistorialAcciones() {
        return historialAcciones;
    }

    // ══════════════════════════════════════════
    // CHATBOT INTEGRADO
    // ══════════════════════════════════════════

    public String responderConsulta(String pregunta, SensorData datos) {
        if (pregunta == null || pregunta.trim().isEmpty()) {
            return "¡Hola! Soy el agente IA del Huerto HXH. Pregúntame sobre el estado de tus sensores, " +
                   "recomendaciones de cultivo, o cómo optimizar tu huerto hidropónico.";
        }

        String q = pregunta.toLowerCase().trim();

        // Estado general
        if (q.contains("estado") || q.contains("cómo está") || q.contains("como esta") || q.contains("resumen")) {
            return generarResumenEstado(datos);
        }

        // pH
        if (q.contains("ph")) {
            if (datos == null) return "No hay datos de pH disponibles. Verifica la conexión con el ESP32.";
            float ph = datos.getPh();
            String estado = (ph >= PH_MIN && ph <= PH_MAX) ? "dentro del rango óptimo" :
                           (ph < PH_MIN ? "por debajo del mínimo" : "por encima del máximo");
            return "El pH actual es " + String.format("%.1f", ph) + ", " + estado +
                   " (rango óptimo: " + PH_MIN + " - " + PH_MAX + ").\n\n" +
                   (ph < PH_MIN ? "💡 Recomiendo activar la bomba pH Up para elevarlo." :
                    ph > PH_MAX ? "💡 Recomiendo activar la bomba pH Down para reducirlo." :
                    "✅ No se requiere ajuste.");
        }

        // Temperatura
        if (q.contains("temperatura") || q.contains("temp") || q.contains("calor") || q.contains("frío") || q.contains("frio")) {
            if (datos == null) return "No hay datos de temperatura disponibles.";
            return "🌡 Temperatura ambiente: " + String.format("%.1f", datos.getTemperature()) + "°C " +
                   (datos.getTemperature() >= TEMP_AMB_MIN && datos.getTemperature() <= TEMP_AMB_MAX ? "(óptimo)" : "(fuera de rango)") +
                   "\n🌊 Temperatura del agua: " + String.format("%.1f", datos.getWaterTemp()) + "°C " +
                   (datos.getWaterTemp() >= TEMP_AGUA_MIN && datos.getWaterTemp() <= TEMP_AGUA_MAX ? "(óptimo)" : "(fuera de rango)") +
                   "\n\nRango óptimo ambiente: " + (int) TEMP_AMB_MIN + "-" + (int) TEMP_AMB_MAX + "°C" +
                   "\nRango óptimo agua: " + (int) TEMP_AGUA_MIN + "-" + (int) TEMP_AGUA_MAX + "°C" +
                   (datos.getTemperature() > TEMP_AMB_MAX ? "\n\n💡 Recomiendo activar el ventilador." : "");
        }

        // Nutrientes / TDS
        if (q.contains("nutriente") || q.contains("tds") || q.contains("ppm")) {
            if (datos == null) return "No hay datos de TDS disponibles.";
            return "El TDS actual es " + (int) datos.getTds() + " ppm " +
                   (datos.getTds() >= TDS_MIN && datos.getTds() <= TDS_MAX ? "(óptimo)" : "(fuera de rango)") +
                   ".\nRango óptimo: " + (int) TDS_MIN + " - " + (int) TDS_MAX + " ppm." +
                   (datos.getTds() < TDS_MIN ? "\n\n💡 El nivel es bajo, recomiendo agregar solución nutritiva." :
                    datos.getTds() > TDS_MAX ? "\n\n💡 El nivel es alto, considerar diluir con agua limpia." : "");
        }

        // Humedad
        if (q.contains("humedad")) {
            if (datos == null) return "No hay datos de humedad disponibles.";
            return "La humedad relativa es " + (int) datos.getHumidity() + "% " +
                   (datos.getHumidity() >= HUMEDAD_MIN && datos.getHumidity() <= HUMEDAD_MAX ? "(óptimo)" : "(fuera de rango)") +
                   ".\nRango óptimo: " + (int) HUMEDAD_MIN + "-" + (int) HUMEDAD_MAX + "%." +
                   (datos.getHumidity() > HUMEDAD_MAX ? "\n\n💡 Humedad alta, riesgo de hongos. Activar ventilación." : "");
        }

        // Luz
        if (q.contains("luz") || q.contains("led") || q.contains("iluminación") || q.contains("iluminacion")) {
            if (datos == null) return "No hay datos de luz disponibles.";
            return "El nivel de luz actual es " + (int) datos.getLight() +
                   " (rango óptimo: " + (int) LUZ_MIN + " - " + (int) LUZ_MAX + ")." +
                   (datos.getLight() < LUZ_MIN ? "\n\n💡 La luz es insuficiente. Recomiendo activar el LED grow." :
                    "\n\n✅ Iluminación adecuada.");
        }

        // Agua
        if (q.contains("agua") || q.contains("nivel") || q.contains("estanque") || q.contains("tanque")) {
            if (datos == null) return "No hay datos del nivel de agua disponibles.";
            return "Nivel de agua: " + (datos.isWaterLevel() ? "✅ OK (suficiente)" : "⚠️ BAJO - ¡Rellenar urgentemente!") +
                   "\nTemperatura del agua: " + String.format("%.1f", datos.getWaterTemp()) + "°C" +
                   (!datos.isWaterLevel() ? "\n\n⚠️ La bomba podría dañarse si opera sin agua." : "");
        }

        // Modo automático
        if (q.contains("automático") || q.contains("automatico") || q.contains("auto")) {
            return "El modo automático está " + (modoAutomatico ? "ACTIVADO ✅" : "DESACTIVADO ❌") +
                   ".\n\nCuando está activo, el agente IA controla automáticamente:\n" +
                   "• Bomba pH Up/Down según lecturas de pH\n" +
                   "• Bomba de nutrientes según TDS\n" +
                   "• Ventilador según temperatura y humedad\n" +
                   "• LED grow según nivel de luz\n\n" +
                   "Puedes activarlo o desactivarlo desde el panel de control.";
        }

        // Acciones del agente
        if (q.contains("historial") || q.contains("acciones") || q.contains("qué has hecho") || q.contains("que has hecho")) {
            if (historialAcciones.isEmpty()) {
                return "No he realizado acciones automáticas aún.";
            }
            StringBuilder sb = new StringBuilder("Últimas acciones automáticas:\n\n");
            int limit = Math.min(historialAcciones.size(), 10);
            for (int i = 0; i < limit; i++) {
                sb.append("• ").append(historialAcciones.get(i)).append("\n");
            }
            return sb.toString();
        }

        // Ayuda / comandos
        if (q.contains("ayuda") || q.contains("help") || q.contains("qué puedes") || q.contains("que puedes") || q.contains("comandos")) {
            return "Soy el agente IA del Huerto HXH. Puedes preguntarme sobre:\n\n" +
                   "🔬 Sensores: \"¿Cómo está el pH?\", \"temperatura\", \"nutrientes\", \"humedad\", \"luz\", \"nivel de agua\"\n" +
                   "📊 Estado: \"¿Cómo está el huerto?\", \"resumen\"\n" +
                   "🤖 Control: \"modo automático\", \"historial de acciones\"\n" +
                   "🌱 Cultivo: \"consejos\", \"rango óptimo\"\n\n" +
                   "También analizo los sensores en tiempo real y genero alertas y recomendaciones.";
        }

        // Consejos de cultivo
        if (q.contains("consejo") || q.contains("tip") || q.contains("sugerencia") || q.contains("óptimo") || q.contains("optimo") || q.contains("rango")) {
            return "Parámetros óptimos para hidroponía (lechuga/albahaca):\n\n" +
                   "🔬 pH: " + PH_MIN + " - " + PH_MAX + "\n" +
                   "💧 TDS: " + (int) TDS_MIN + " - " + (int) TDS_MAX + " ppm\n" +
                   "🌡 Temp. ambiente: " + (int) TEMP_AMB_MIN + " - " + (int) TEMP_AMB_MAX + "°C\n" +
                   "🌊 Temp. agua: " + (int) TEMP_AGUA_MIN + " - " + (int) TEMP_AGUA_MAX + "°C\n" +
                   "💨 Humedad: " + (int) HUMEDAD_MIN + " - " + (int) HUMEDAD_MAX + "%\n" +
                   "☀️ Luz: " + (int) LUZ_MIN + " - " + (int) LUZ_MAX + "\n\n" +
                   "💡 Tip: Revisa el pH y TDS diariamente. Son los factores más críticos en hidroponía.";
        }

        // Respuesta por defecto
        return "No estoy seguro de entender tu pregunta. Intenta preguntar sobre:\n" +
               "• Estado del huerto o sensores específicos (pH, temperatura, TDS)\n" +
               "• Consejos de cultivo y rangos óptimos\n" +
               "• Modo automático e historial de acciones\n\n" +
               "Escribe \"ayuda\" para ver todas las opciones.";
    }

    private String generarResumenEstado(SensorData datos) {
        if (datos == null) {
            return "No hay datos de sensores disponibles. Verifica que el ESP32 esté conectado y enviando datos por MQTT.";
        }

        List<Recomendacion> recs = analizarSensores(datos);
        int criticos = 0, advertencias = 0;
        for (Recomendacion r : recs) {
            if (r.getNivel() == Recomendacion.Nivel.CRITICO) criticos++;
            if (r.getNivel() == Recomendacion.Nivel.ADVERTENCIA) advertencias++;
        }

        String emoji = criticos > 0 ? "🔴" : advertencias > 0 ? "🟡" : "🟢";
        String estado = criticos > 0 ? "REQUIERE ATENCIÓN" :
                        advertencias > 0 ? "ALGUNAS ADVERTENCIAS" : "TODO EN ORDEN";

        StringBuilder sb = new StringBuilder();
        sb.append(emoji).append(" Estado del Huerto: ").append(estado).append("\n\n");
        sb.append("🌡 Temperatura: ").append(String.format("%.1f", datos.getTemperature())).append("°C\n");
        sb.append("💨 Humedad: ").append((int) datos.getHumidity()).append("%\n");
        sb.append("🌊 Temp. Agua: ").append(String.format("%.1f", datos.getWaterTemp())).append("°C\n");
        sb.append("🔬 pH: ").append(String.format("%.1f", datos.getPh())).append("\n");
        sb.append("💧 TDS: ").append((int) datos.getTds()).append(" ppm\n");
        sb.append("☀️ Luz: ").append((int) datos.getLight()).append("\n");
        sb.append("🚰 Nivel agua: ").append(datos.isWaterLevel() ? "OK" : "¡BAJO!").append("\n");

        if (criticos > 0 || advertencias > 0) {
            sb.append("\n--- Alertas ---\n");
            for (Recomendacion r : recs) {
                if (r.getNivel() != Recomendacion.Nivel.OK && r.getNivel() != Recomendacion.Nivel.INFO) {
                    sb.append("⚠ ").append(r.getTitulo()).append("\n");
                }
            }
        }

        sb.append("\n🤖 Modo automático: ").append(modoAutomatico ? "Activado" : "Desactivado");
        return sb.toString();
    }

    // ══════════════════════════════════════════
    // ALERTAS INTELIGENTES
    // ══════════════════════════════════════════

    public List<Recomendacion> generarAlertas(SensorData datos) {
        List<Recomendacion> todas = analizarSensores(datos);
        List<Recomendacion> alertas = new ArrayList<>();
        for (Recomendacion r : todas) {
            if (r.getNivel() == Recomendacion.Nivel.CRITICO || r.getNivel() == Recomendacion.Nivel.ADVERTENCIA) {
                alertas.add(r);
            }
        }
        return alertas;
    }
}
