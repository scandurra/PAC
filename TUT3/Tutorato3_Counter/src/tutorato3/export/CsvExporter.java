package tutorato3.export;

import tutorato3.model.CounterEntity;

public class CsvExporter extends AbstractExporter {

    @Override
    protected String header() {
        return "id;name;owner;value\n";
    }

    @Override
    protected String row(CounterEntity c, boolean last) {
        return c.getId() + ";" + c.getName() + ";" + c.getOwner() + ";" + c.getValue() + "\n";
    }

    @Override
    protected String footer() {
        return "";
    }
}
