package cl.ist.huertomvvm.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import cl.ist.huertomvvm.data.HuertoRepository;
import cl.ist.huertomvvm.ia.AgenteIA;
import cl.ist.huertomvvm.ia.Recomendacion;
import cl.ist.huertomvvm.model.SensorData;
import java.util.ArrayList;
import java.util.List;

public class IAViewModel extends ViewModel {
    private HuertoRepository repo;
    private AgenteIA agente;

    private MutableLiveData<List<MensajeChat>> mensajes = new MutableLiveData<>(new ArrayList<>());
    private MediatorLiveData<List<Recomendacion>> recomendaciones = new MediatorLiveData<>();
    private MediatorLiveData<List<String>> accionesAuto = new MediatorLiveData<>();

    public IAViewModel() {
        repo = HuertoRepository.getInstance();
        agente = AgenteIA.getInstance();

        // Observar sensores para actualizar recomendaciones automáticamente
        recomendaciones.addSource(repo.getSensorData(), datos -> {
            recomendaciones.setValue(agente.analizarSensores(datos));

            // Si modo automático activo, ejecutar control
            if (agente.isModoAutomatico()) {
                List<String> acciones = agente.ejecutarControlAutomatico(datos);
                if (!acciones.isEmpty()) {
                    accionesAuto.setValue(acciones);
                }
            }
        });
    }

    public void enviarMensaje(String texto) {
        List<MensajeChat> lista = mensajes.getValue();
        if (lista == null) lista = new ArrayList<>();

        // Agregar mensaje del usuario
        lista.add(new MensajeChat(texto, true));

        // Obtener respuesta del agente
        SensorData datos = repo.getSensorData().getValue();
        String respuesta = agente.responderConsulta(texto, datos);
        lista.add(new MensajeChat(respuesta, false));

        mensajes.setValue(lista);
    }

    public void toggleModoAutomatico() {
        agente.setModoAutomatico(!agente.isModoAutomatico());
    }

    public boolean isModoAutomatico() {
        return agente.isModoAutomatico();
    }

    public void ejecutarAccion(String topic) {
        repo.enviarComando(topic, true);
    }

    public LiveData<List<MensajeChat>> getMensajes() { return mensajes; }
    public LiveData<List<Recomendacion>> getRecomendaciones() { return recomendaciones; }
    public LiveData<List<String>> getAccionesAuto() { return accionesAuto; }
    public LiveData<SensorData> getSensorData() { return repo.getSensorData(); }

    /**
     * Modelo para un mensaje del chat.
     */
    public static class MensajeChat {
        private String texto;
        private boolean esUsuario;

        public MensajeChat(String texto, boolean esUsuario) {
            this.texto = texto;
            this.esUsuario = esUsuario;
        }

        public String getTexto() { return texto; }
        public boolean isEsUsuario() { return esUsuario; }
    }
}
