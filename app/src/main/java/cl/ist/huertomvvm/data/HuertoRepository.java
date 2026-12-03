package cl.ist.huertomvvm.data;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.gson.Gson;
import cl.ist.huertomvvm.model.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class HuertoRepository {
    private static HuertoRepository instance;
    private MqttManager mqtt;
    private Gson gson = new Gson();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    private MutableLiveData<SensorData> sensorData = new MutableLiveData<>();
    private MutableLiveData<Boolean> connected = new MutableLiveData<>(false);
    private MutableLiveData<List<AccesoLog>> accesos = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<String> alertas = new MutableLiveData<>();
    private MutableLiveData<String> connectionError = new MutableLiveData<>("");

    private HuertoRepository() {}

    public static HuertoRepository getInstance() {
        if (instance == null) instance = new HuertoRepository();
        return instance;
    }

    public void conectar(String brokerHost, int port) {
        if (mqtt != null) {
            mqtt.disconnect();
        }

        mqtt = new MqttManager(brokerHost, port);
        mqtt.setMessageListener(new MqttManager.MessageListener() {
            @Override
            public void onMessageArrived(String topic, String payload) {
                mainHandler.post(() -> {
                    if (!Boolean.TRUE.equals(connected.getValue())) {
                        connected.setValue(true);
                    }
                    procesarMensaje(topic, payload);
                });
            }

            @Override
            public void onConnectionLost(String reason) {
                mainHandler.post(() -> {
                    connected.setValue(false);
                    connectionError.setValue(reason);
                });
            }
        });
        mqtt.connect();

        // Chequear conexión periódicamente
        checkConnection(0);
    }

    private void checkConnection(int attempt) {
        mainHandler.postDelayed(() -> {
            if (mqtt == null) return;
            boolean isConn = mqtt.isConnected();
            connected.setValue(isConn);

            if (!isConn && attempt < 10) {
                String err = mqtt.getLastError();
                if (err != null && !err.isEmpty()) {
                    connectionError.setValue(err);
                }
                checkConnection(attempt + 1);
            } else if (!isConn) {
                connectionError.setValue("No se pudo conectar al broker MQTT");
            }
        }, 2000);
    }

    private void procesarMensaje(String topic, String payload) {
        try {
            if (topic.equals("huerto/sensores")) {
                SensorData data = gson.fromJson(payload, SensorData.class);
                sensorData.setValue(data);
            } else if (topic.equals("huerto/acceso")) {
                AccesoLog log = gson.fromJson(payload, AccesoLog.class);
                log.setTimestamp(new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date()));
                List<AccesoLog> lista = accesos.getValue();
                if (lista == null) lista = new ArrayList<>();
                lista.add(0, log);
                if (lista.size() > 50) lista = lista.subList(0, 50);
                accesos.setValue(lista);
            } else if (topic.equals("huerto/alerta")) {
                alertas.setValue(payload);
            }
        } catch (Exception e) {
            Log.e("Repository", "Error parsing: " + topic, e);
        }
    }

    public void enviarComando(String topic, boolean encender) {
        if (mqtt != null) mqtt.publish(topic, encender ? "ON" : "OFF");
    }

    public LiveData<SensorData> getSensorData() { return sensorData; }
    public LiveData<Boolean> getConnected() { return connected; }
    public LiveData<List<AccesoLog>> getAccesos() { return accesos; }
    public LiveData<String> getAlertas() { return alertas; }
    public LiveData<String> getConnectionError() { return connectionError; }

    public void desconectar() {
        if (mqtt != null) mqtt.disconnect();
    }
}
