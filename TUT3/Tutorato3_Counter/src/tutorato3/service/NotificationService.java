package tutorato3.service;

import java.util.ArrayList;
import java.util.List;

import tutorato3.model.CounterEntity;

public class NotificationService {

    private final CounterService counterService;
    private final List<String> sent = new ArrayList<>();

    public NotificationService(CounterService counterService) {
        this.counterService = counterService;
    }

    public void notifyChange(CounterEntity c) {
        String message = "Contatore " + c.getName() + " = " + c.getValue()
                + " (" + counterService.findAll().size() + " in totale)";
        sent.add(message);
        System.out.println("[notifica] " + message);
    }

    public List<String> getSent() {
        return new ArrayList<>(sent);
    }
}
