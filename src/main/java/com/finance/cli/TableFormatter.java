package com.finance.cli;

import java.util.List;
import java.util.Set;

public final class TableFormatter {

    private static final String GAP = "  ";

    private TableFormatter() {
    }

    public static String render(List<String> headers, List<List<String>> rows, Set<Integer> rightAligned) {
        int[] widths = new int[headers.size()];
        for (int i = 0; i < widths.length; i++) {
            widths[i] = headers.get(i).length();
            for (List<String> row : rows) {
                widths[i] = Math.max(widths[i], row.get(i).length());
            }
        }
        StringBuilder out = new StringBuilder();
        appendRow(out, headers, widths, Set.of());
        StringBuilder separator = new StringBuilder();
        for (int i = 0; i < widths.length; i++) {
            if (i > 0) {
                separator.append(GAP);
            }
            separator.append("-".repeat(widths[i]));
        }
        out.append(separator).append('\n');
        for (List<String> row : rows) {
            appendRow(out, row, widths, rightAligned);
        }
        return out.toString();
    }

    private static void appendRow(StringBuilder out, List<String> cells, int[] widths, Set<Integer> rightAligned) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < widths.length; i++) {
            if (i > 0) {
                line.append(GAP);
            }
            String cell = cells.get(i);
            String padding = " ".repeat(widths[i] - cell.length());
            line.append(rightAligned.contains(i) ? padding + cell : cell + padding);
        }
        out.append(line.toString().stripTrailing()).append('\n');
    }
}
