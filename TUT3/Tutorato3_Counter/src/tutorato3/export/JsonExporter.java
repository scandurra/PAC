package tutorato3.export;

import tutorato3.model.CounterEntity;
import tutorato3.util.StringUtils;

public class JsonExporter extends AbstractExporter {

    @Override
    protected String header() {
        return "[\n";
    }

    @Override
    protected String row(CounterEntity c, boolean last) {
        String line = "  {\"id\": " + c.getId()
                + ", \"name\": \"" + StringUtils.escape(c.getName()) + "\""
                + ", \"owner\": \"" + StringUtils.escape(c.getOwner()) + "\""
                + ", \"value\": " + c.getValue() + "}";
        if (!last) {
            line = line + ",";
        }
        return line + "\n";
    }

    @Override
    protected String footer() {
        return "]\n";
    }
}
