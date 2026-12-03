package cl.ist.huertomvvm.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import cl.ist.huertomvvm.data.HuertoRepository;
import cl.ist.huertomvvm.model.SensorData;

public class SensoresViewModel extends ViewModel {
    private HuertoRepository repo;

    public SensoresViewModel() {
        repo = HuertoRepository.getInstance();
    }

    public LiveData<SensorData> getSensorData() {
        return repo.getSensorData();
    }

    public LiveData<Boolean> getConnected() {
        return repo.getConnected();
    }
}