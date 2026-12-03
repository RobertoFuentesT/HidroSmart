package cl.ist.huertomvvm.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import cl.ist.huertomvvm.data.HuertoRepository;
import cl.ist.huertomvvm.model.AccesoLog;
import java.util.List;

public class AccesoViewModel extends ViewModel {
    private HuertoRepository repo;

    public AccesoViewModel() {
        repo = HuertoRepository.getInstance();
    }

    public LiveData<List<AccesoLog>> getAccesos() {
        return repo.getAccesos();
    }
}