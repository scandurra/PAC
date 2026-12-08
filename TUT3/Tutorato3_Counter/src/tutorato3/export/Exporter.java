package tutorato3.export;

import java.util.List;

import tutorato3.model.CounterEntity;

public interface Exporter {

    String export(List<CounterEntity> items);
}
