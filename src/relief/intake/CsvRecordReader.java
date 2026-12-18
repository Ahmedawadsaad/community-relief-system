package relief.intake;

import java.util.ArrayList;
import java.util.List;

public class CsvRecordReader {
    private String text;

    public CsvRecordReader(String text) {
        if (text == null) {
            this.text = "";
        } else {
            this.text = text;
        }
    }

    public List<String[]> rows() {
        List<String[]> rows = new ArrayList<>();
        for (String line : text.split("\\r?\\n")) {
            if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                continue;
            }
            String[] cells = line.split(",", -1);
            for (int i = 0; i < cells.length; i++) {
                cells[i] = cells[i].trim();
            }
            rows.add(cells);
        }
        return rows;
    }
}
