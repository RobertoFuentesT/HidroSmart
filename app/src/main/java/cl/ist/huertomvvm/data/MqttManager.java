package cl.ist.huertomvvm.data;

import android.util.Log;

import com.hivemq.client.mqtt.MqttClient;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.Executors;

public class MqttManager {

    private static final String TAG = "MqttManager";
    private Mqtt3AsyncClient client;
    private String brokerHost;
    private int brokerPort;
    private volatile boolean isConnected = false;
    private String lastError = "";
    private MessageListener messageListener;

    public interface MessageListener {
        void onMessageArrived(String topic, String payload);
        void onConnectionLost(String reason);
    }

    public MqttManager(String brokerHost, int port) {
        this.brokerHost = brokerHost;
        this.brokerPort = port;
    }

    public void connect() {
        // Resolver IPv4 en hilo de fondo (Android no permite DNS en hilo principal)
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // Resolver manualmente a IPv4 - el broker HiveMQ rechaza IPv6
                String resolvedHost = resolveToIPv4(brokerHost);
                Log.i(TAG, "Host resuelto a IPv4: " + resolvedHost);

                createAndConnect(resolvedHost);

            } catch (Exception e) {
                lastError = "Error resolviendo DNS: " + e.getMessage();
                Log.e(TAG, lastError, e);
                isConnected = false;
                if (messageListener != null) {
                    messageListener.onConnectionLost(lastError);
                }
            }
        });
    }

    /**
     * Resuelve el hostname a una direccion IPv4.
     * Filtra las direcciones IPv6 que el broker HiveMQ rechaza.
     */
    private String resolveToIPv4(String hostname) throws Exception {
        InetAddress[] addresses = InetAddress.getAllByName(hostname);
        Log.i(TAG, "Direcciones encontradas para " + hostname + ": " + addresses.length);

        for (InetAddress addr : addresses) {
            Log.i(TAG, "  -> " + addr.getHostAddress() + " (IPv4=" + (addr instanceof Inet4Address) + ")");
            if (addr instanceof Inet4Address) {
                return addr.getHostAddress();
            }
        }

        // Si no hay IPv4, intentar con la primera direccion disponible
        Log.w(TAG, "No se encontro IPv4, usando primera direccion: " + addresses[0].getHostAddress());
        return addresses[0].getHostAddress();
    }

    private void createAndConnect(String ipv4Host) {
        try {
            Log.i(TAG, "Creando cliente MQTT para: " + ipv4Host + ":" + brokerPort);

            client = MqttClient.builder()
                    .useMqttVersion3()
                    .identifier("AndroidHXH_" + UUID.randomUUID().toString().substring(0, 8))
                    .serverHost(ipv4Host)
                    .serverPort(brokerPort)
                    .automaticReconnectWithDefaultConfig()
                    .addDisconnectedListener(context -> {
                        isConnected = false;
                        String cause = context.getCause() != null
                                ? context.getCause().getMessage() : "desconocido";
                        lastError = "Desconectado: " + cause;
                        Log.w(TAG, lastError);
                        if (messageListener != null) {
                            messageListener.onConnectionLost(cause);
                        }
                    })
                    .addConnectedListener(context -> {
                        isConnected = true;
                        Log.i(TAG, "Conectado al broker MQTT!");
                    })
                    .buildAsync();

            client.connectWith()
                    .cleanSession(true)
                    .keepAlive(30)
                    .send()
                    .whenComplete((connAck, throwable) -> {
                        if (throwable != null) {
                            lastError = "Error conexion: " + throwable.getMessage();
                            Log.e(TAG, lastError, throwable);
                            isConnected = false;
                        } else {
                            isConnected = true;
                            Log.i(TAG, "MQTT conectado exitosamente!");
                            subscribeToTopics();
                        }
                    });

        } catch (Exception e) {
            lastError = "Error: " + e.getMessage();
            Log.e(TAG, lastError, e);
            isConnected = false;
        }
    }

    private void subscribeToTopics() {
        if (client == null) return;

        client.subscribeWith()
                .topicFilter("huerto/#")
                .callback(publish -> {
                    String topic = publish.getTopic().toString();
                    String payload = new String(publish.getPayloadAsBytes(), StandardCharsets.UTF_8);
                    Log.d(TAG, "Mensaje recibido [" + topic + "]: " + payload);
                    if (messageListener != null) {
                        messageListener.onMessageArrived(topic, payload);
                    }
                })
                .send()
                .whenComplete((subAck, throwable) -> {
                    if (throwable != null) {
                        Log.e(TAG, "Error al suscribir: " + throwable.getMessage());
                    } else {
                        Log.i(TAG, "Suscrito a huerto/#");
                    }
                });
    }

    public void publish(String topic, String message) {
        if (client != null && isConnected) {
            client.publishWith()
                    .topic(topic)
                    .payload(message.getBytes(StandardCharsets.UTF_8))
                    .send()
                    .whenComplete((publish, throwable) -> {
                        if (throwable != null) {
                            Log.e(TAG, "Error al publicar: " + throwable.getMessage());
                        }
                    });
        }
    }

    public void setMessageListener(MessageListener listener) {
        this.messageListener = listener;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public String getLastError() {
        return lastError;
    }

    public void disconnect() {
        if (client != null) {
            try {
                client.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "Error disconnect", e);
            }
        }
    }
}
