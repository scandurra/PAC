package tutorato3.repository;

import java.util.List;
import java.util.Optional;

import tutorato3.model.CounterEntity;

public interface CounterRepository {

    int nextId();

    void save(CounterEntity counter);

    Optional<CounterEntity> findById(int id);

    List<CounterEntity> findAll();

    boolean delete(int id);
}
