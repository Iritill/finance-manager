package com.finance.support;

import com.finance.core.dao.ReportDao;
import com.finance.core.exception.StorageException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class InMemoryReportDao implements ReportDao {

    private final Map<Path, String> files = new HashMap<>();

    @Override
    public void write(Path file, String content) {
        files.put(file, content);
    }

    @Override
    public String read(Path file) {
        String content = files.get(file);
        if (content == null) {
            throw new StorageException("Файл не найден: " + file);
        }
        return content;
    }
}
