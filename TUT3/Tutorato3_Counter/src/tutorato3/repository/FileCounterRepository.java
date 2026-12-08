package tutorato3.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import tutorato3.model.CounterEntity;
import tutorato3.model.CounterType;

public class FileCounterRepository implements CounterRepository {

    private final Path file;
    private final Map<Integer, CounterEntity> cache = new LinkedHashMap<>();
    private int lastId = 0;

    public FileCounterRepository(Path file) {
        this.file = file;
        load();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split(";");
                CounterEntity c = new CounterEntity(Integer.parseInt(p[0]), p[1], p[2],
                        CounterType.valueOf(p[3]));
                c.setValue(Integer.parseInt(p[4]));
                cache.put(c.getId(), c);
                lastId = Math.max(lastId, c.getId());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void flush() {
        List<String> lines = new ArrayList<>();
        for (CounterEntity c : cache.values()) {
            lines.add(c.getId() + ";" + c.getName() + ";" + c.getOwner() + ";"
                    + c.getType() + ";" + c.getValue());
        }
        try {
            Files.write(file, lines);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public int nextId() {
        lastId++;
        return lastId;
    }

    @Override
    public void save(CounterEntity counter) {
        cache.put(counter.getId(), counter);
        flush();
    }

    @Override
    public Optional<CounterEntity> findById(int id) {
        return Optional.ofNullable(cache.get(id));
    }

    @Override
    public List<CounterEntity> findAll() {
        return new ArrayList<>(cache.values());
    }

    @Override
    public boolean delete(int id) {
        boolean removed = cache.remove(id) != null;
        if (removed) {
            flush();
        }
        return removed;
    }
}
