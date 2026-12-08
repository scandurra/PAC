package tutorato3.ui;

import java.util.ArrayList;
import java.util.List;

import tutorato3.export.CsvExporter;
import tutorato3.export.HtmlExporter;
import tutorato3.export.JsonExporter;
import tutorato3.model.CounterEntity;
import tutorato3.model.CounterType;
import tutorato3.model.Operation;
import tutorato3.repository.InMemoryCounterRepository;
import tutorato3.service.CounterService;
import tutorato3.service.NotificationService;
import tutorato3.service.ReportService;
import tutorato3.util.Helper;
import tutorato3.util.StringUtils;
import tutorato3.util.Validator;

/**
 * Menu testuale: fa troppe cose (interpreta i comandi, formatta l'output,
 * costruisce i servizi, esporta), quindi e' un buon candidato "God class".
 */
public class ConsoleMenu {

    private final InMemoryCounterRepository repository = new InMemoryCounterRepository();
    private final CounterService counterService = new CounterService(repository);
    private final NotificationService notificationService = new NotificationService(counterService);
    private final ReportService reportService = new ReportService(repository);
    private final CsvExporter csv = new CsvExporter();
    private final JsonExporter json = new JsonExporter();
    private final HtmlExporter html = new HtmlExporter();
    private final List<String> log = new ArrayList<>();
    private int commandCount = 0;

    public ConsoleMenu() {
        counterService.setNotificationService(notificationService);
    }

    public boolean execute(String line) {
        commandCount++;
        log.add(Helper.now() + " " + line);
        if (StringUtils.isBlank(line)) {
            return true;
        }
        String[] t = line.trim().split("\\s+");
        String cmd = t[0].toLowerCase();
        try {
            switch (cmd) {
                case "help":
                    printHelp();
                    break;
                case "new":
                    if (t.length < 3) {
                        System.out.println("uso: new <nome> <proprietario> [simple|bounded|cyclic]");
                    } else {
                        CounterType type = CounterType.SIMPLE;
                        if (t.length > 3) {
                            type = CounterType.valueOf(t[3].toUpperCase());
                        }
                        CounterEntity c = counterService.create(t[1], t[2], type);
                        System.out.println("creato " + c);
                    }
                    break;
                case "inc":
                case "dec":
                case "reset":
                    if (t.length < 2) {
                        System.out.println("uso: " + cmd + " <id>");
                    } else {
                        int id = Validator.checkId(t[1]);
                        Operation op = Operation.valueOf(cmd.toUpperCase());
                        System.out.println(counterService.apply(id, op));
                    }
                    break;
                case "list":
                    for (CounterEntity c : counterService.findAll()) {
                        System.out.println(StringUtils.pad(c.getName(), 12) + c.getValue());
                    }
                    break;
                case "report":
                    System.out.println(reportService.summary());
                    for (CounterEntity c : reportService.top(3)) {
                        System.out.println(" - " + c);
                    }
                    break;
                case "export":
                    if (t.length < 2) {
                        System.out.println("uso: export <csv|json|html>");
                    } else if (t[1].equals("csv")) {
                        System.out.print(reportService.export(csv));
                    } else if (t[1].equals("json")) {
                        System.out.print(reportService.export(json));
                    } else if (t[1].equals("html")) {
                        System.out.print(reportService.export(html));
                    } else {
                        System.out.println("formato sconosciuto: " + t[1]);
                    }
                    break;
                case "quit":
                    System.out.println("Eseguiti " + commandCount + " comandi");
                    return false;
                default:
                    System.out.println("comando sconosciuto: " + cmd);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("errore: " + e.getMessage());
        }
        return true;
    }

    private void printHelp() {
        System.out.println("Comandi: help, new, inc, dec, reset, list, report, export, quit");
    }

    public List<String> getLog() {
        return new ArrayList<>(log);
    }
}
