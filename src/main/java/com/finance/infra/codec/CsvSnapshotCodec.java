package com.finance.infra.codec;

import com.finance.core.codec.SnapshotCodec;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.CategorySnapshot;
import com.finance.core.model.ReportFormat;
import com.finance.core.model.TransactionSnapshot;
import com.finance.core.model.WalletSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CsvSnapshotCodec implements SnapshotCodec {

    static final String HEADER = "kind,category,amount,date,description";
    private static final int COLUMNS = 5;

    @Override
    public ReportFormat format() {
        return ReportFormat.CSV;
    }

    @Override
    public String encode(WalletSnapshot snapshot) {
        StringBuilder out = new StringBuilder(HEADER).append('\n');
        for (CategorySnapshot category : snapshot.categories()) {
            appendRow(out, "CATEGORY", category.name(), category.budget(), "", "");
        }
        for (TransactionSnapshot transaction : snapshot.transactions()) {
            appendRow(out, transaction.type(), transaction.category(), transaction.amount(), transaction.date(),
                    transaction.description());
        }
        return out.toString();
    }

    @Override
    public WalletSnapshot decode(String content) {
        List<String> lines = content == null ? List.of() : content.lines().filter(l -> !l.isBlank()).toList();
        if (lines.isEmpty() || !lines.get(0).trim().equalsIgnoreCase(HEADER)) {
            throw new ValidationException("Некорректный CSV: первая строка должна быть \"" + HEADER + "\".");
        }
        List<CategorySnapshot> categories = new ArrayList<>();
        List<TransactionSnapshot> transactions = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            List<String> fields = parseLine(lines.get(i), i + 1);
            if (fields.size() != COLUMNS) {
                throw new ValidationException("Некорректный CSV: в строке " + (i + 1) + " ожидается " + COLUMNS
                        + " столбцов, найдено " + fields.size() + ".");
            }
            String kind = fields.get(0).trim().toUpperCase(Locale.ROOT);
            switch (kind) {
                case "CATEGORY" -> categories.add(new CategorySnapshot(fields.get(1), blankToNull(fields.get(2))));
                case "INCOME", "EXPENSE" -> transactions.add(new TransactionSnapshot(
                        null, kind, fields.get(1), fields.get(2), fields.get(3), fields.get(4)));
                default -> throw new ValidationException("Некорректный CSV: в строке " + (i + 1)
                        + " неизвестный тип \"" + fields.get(0) + "\".");
            }
        }
        return new WalletSnapshot("", categories, transactions);
    }

    private static void appendRow(StringBuilder out, String... fields) {
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                out.append(',');
            }
            out.append(escape(fields[i]));
        }
        out.append('\n');
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.indexOf(',') >= 0 || value.indexOf('"') >= 0 || !value.equals(value.trim());
        return needsQuotes ? "\"" + value.replace("\"", "\"\"") + "\"" : value;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static List<String> parseLine(String line, int number) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (c == '"') {
                    quoted = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (quoted) {
            throw new ValidationException("Некорректный CSV: в строке " + number + " не закрыты кавычки.");
        }
        fields.add(current.toString());
        return fields;
    }
}
