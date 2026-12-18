package relief.intake;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class KeyValueRecordReader {
    private String text;

    public KeyValueRecordReader(String text) {
        if (text == null) {
            this.text = "";
        } else {
            this.text = text;
        }
    }

    public List<Map<String, String>> records() {
        List<Map<String, String>> records = new ArrayList<>();
        Map<String, String> current = new LinkedHashMap<>();
        for (String line : text.split("\\r?\\n")) {
            if (line.trim().isEmpty() || line.trim().equals("---")) {
                if (!current.isEmpty()) {
                    records.add(current);
                }
                current = new LinkedHashMap<>();
                continue;
            }
            int colon = line.indexOf(':');
            if (colon > 0) {
                current.put(line.substring(0, colon).trim().toLowerCase(), line.substring(colon + 1).trim());
            }
        }
        if (!current.isEmpty()) {
            records.add(current);
        }
        return records;
    }
}
