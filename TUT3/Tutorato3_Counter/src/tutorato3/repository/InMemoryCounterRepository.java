package tutorato3.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import tutorato3.model.CounterEntity;

public class InMemoryCounterRepository implements CounterRepository {

    private final Map<Integer, CounterEntity> data = new LinkedHashMap<>();
    private int lastId = 0;

    @Override
    public int nextId() {
        lastId++;
        return lastId;
    }

    @Override
    public void save(CounterEntity counter) {
        data.put(counter.getId(), counter);
    }

    @Override
    public Optional<CounterEntity> findById(int id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<CounterEntity> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public boolean delete(int id) {
        return data.remove(id) != null;
    }
}
