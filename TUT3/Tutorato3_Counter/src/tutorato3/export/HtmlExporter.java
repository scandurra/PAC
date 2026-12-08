package tutorato3.export;

import tutorato3.model.CounterEntity;
import tutorato3.util.StringUtils;

public class HtmlExporter extends AbstractExporter {

    @Override
    protected String header() {
        return "<table>\n  <tr><th>id</th><th>name</th><th>owner</th><th>value</th></tr>\n";
    }

    @Override
    protected String row(CounterEntity c, boolean last) {
        String line = "  <tr><td>" + c.getId()
                + "</td><td>" + StringUtils.capitalize(c.getName())
                + "</td><td>" + StringUtils.capitalize(c.getOwner())
                + "</td><td>" + c.getValue() + "</td></tr>";
        if (last) {
            line = line + " <!-- fine -->";
        }
        return line + "\n";
    }

    @Override
    protected String footer() {
        return "</table>\n";
    }
}
