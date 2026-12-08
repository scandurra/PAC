package tutorato3.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import tutorato3.export.Exporter;
import tutorato3.model.CounterEntity;
import tutorato3.repository.InMemoryCounterRepository;
import tutorato3.util.Helper;

public class ReportService {

    // dipende da una classe concreta, non dall'interfaccia CounterRepository
    private final InMemoryCounterRepository repository;

    public ReportService(InMemoryCounterRepository repository) {
        this.repository = repository;
    }

    public String summary() {
        List<CounterEntity> all = repository.findAll();
        int[] values = new int[all.size()];
        for (int i = 0; i < values.length; i++) {
            values[i] = all.get(i).getValue();
        }
        return "Report del " + Helper.now() + ": " + all.size()
                + " contatori, media " + Helper.average(values);
    }

    public List<CounterEntity> top(int n) {
        List<CounterEntity> sorted = repository.findAll();
        sorted.sort(Comparator.comparingInt(CounterEntity::getValue).reversed());
        return new ArrayList<>(sorted.subList(0, Math.min(n, sorted.size())));
    }

    public String export(Exporter exporter) {
        return exporter.export(repository.findAll());
    }
}
