package tutorato3.export;

import java.util.List;

import tutorato3.model.CounterEntity;

public abstract class AbstractExporter implements Exporter {

    @Override
    public final String export(List<CounterEntity> items) {
        StringBuilder sb = new StringBuilder();
        sb.append(header());
        for (int i = 0; i < items.size(); i++) {
            sb.append(row(items.get(i), i == items.size() - 1));
        }
        sb.append(footer());
        return sb.toString();
    }

    protected abstract String header();

    protected abstract String row(CounterEntity c, boolean last);

    protected abstract String footer();
}
