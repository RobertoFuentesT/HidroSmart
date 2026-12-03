package cl.ist.huertomvvm.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import cl.ist.huertomvvm.data.HuertoRepository;
import cl.ist.huertomvvm.model.ActuadorState;
import java.util.ArrayList;
import java.util.List;

public class ControlViewModel extends ViewModel {
    private MutableLiveData<List<ActuadorState>> actuadores;
    private HuertoRepository repository;

    public ControlViewModel() {
        repository = HuertoRepository.getInstance();
        actuadores = new MutableLiveData<>();
        List<ActuadorState> lista = new ArrayList<>();
        lista.add(new ActuadorState("Bomba", "huerto/bomba/cmd"));
        lista.add(new ActuadorState("pH Up", "huerto/phup/cmd"));
        lista.add(new ActuadorState("pH Down", "huerto/phdown/cmd"));
        lista.add(new ActuadorState("Nutrientes", "huerto/nutrientes/cmd"));
        lista.add(new ActuadorState("Ventilador", "huerto/ventilador/cmd"));
        lista.add(new ActuadorState("LED Grow", "huerto/led/cmd"));
        lista.add(new ActuadorState("Solenoide", "huerto/solenoide/cmd"));
        actuadores.setValue(lista);
    }

    public LiveData<List<ActuadorState>> getActuadores() {
        return actuadores;
    }

    public void toggleActuador(int index) {
        List<ActuadorState> lista = actuadores.getValue();
        if (lista != null && index < lista.size()) {
            ActuadorState act = lista.get(index);
            act.setEncendido(!act.isEncendido());
            repository.enviarComando(act.getTopicCmd(), act.isEncendido());
            actuadores.setValue(lista);
        }
    }
}