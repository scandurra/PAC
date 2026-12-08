package tutorato3.service;

import java.util.List;

import tutorato3.model.CounterEntity;
import tutorato3.model.CounterType;
import tutorato3.model.Operation;
import tutorato3.repository.CounterRepository;
import tutorato3.util.Validator;

public class CounterService {

    private static final int BOUND = 10;

    private final CounterRepository repository;
    private NotificationService notificationService;

    public CounterService(CounterRepository repository) {
        this.repository = repository;
    }

    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public CounterEntity create(String name, String owner, CounterType type) {
        Validator.checkName(name);
        Validator.checkOwner(owner);
        CounterEntity c = new CounterEntity(repository.nextId(), name, owner, type);
        repository.save(c);
        return c;
    }

    public CounterEntity get(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Contatore inesistente: " + id));
    }

    public List<CounterEntity> findAll() {
        return repository.findAll();
    }

    public CounterEntity apply(int id, Operation op) {
        CounterEntity c = get(id);
        switch (op) {
            case INC:
                increment(c);
                break;
            case DEC:
                decrement(c);
                break;
            case RESET:
                c.setValue(0);
                break;
            default:
                throw new IllegalStateException("Operazione sconosciuta");
        }
        repository.save(c);
        if (notificationService != null) {
            notificationService.notifyChange(c);
        }
        return c;
    }

    private void increment(CounterEntity c) {
        if (c.getType() == CounterType.BOUNDED) {
            if (c.getValue() < BOUND) {
                c.setValue(c.getValue() + 1);
            }
        } else if (c.getType() == CounterType.CYCLIC) {
            c.setValue((c.getValue() + 1) % BOUND);
        } else {
            c.setValue(c.getValue() + 1);
        }
    }

    private void decrement(CounterEntity c) {
        if (c.getType() == CounterType.BOUNDED) {
            if (c.getValue() > 0) {
                c.setValue(c.getValue() - 1);
            }
        } else if (c.getType() == CounterType.CYCLIC) {
            c.setValue((c.getValue() + BOUND - 1) % BOUND);
        } else {
            c.setValue(c.getValue() - 1);
        }
    }

    /** Esegue comandi del tipo "id:OP" e restituisce quanti sono andati a buon fine. */
    public int applyBatch(List<String> commands) {
        int done = 0;
        for (String cmd : commands) {
            if (cmd != null) {
                String[] parts = cmd.split(":");
                if (parts.length == 2) {
                    try {
                        int id = Validator.checkId(parts[0]);
                        Operation op = Operation.valueOf(parts[1].toUpperCase());
                        if (repository.findById(id).isPresent()) {
                            apply(id, op);
                            done++;
                        }
                    } catch (Exception e) {
                        System.out.println("Comando ignorato: " + cmd);
                    }
                }
            }
        }
        return done;
    }
}
