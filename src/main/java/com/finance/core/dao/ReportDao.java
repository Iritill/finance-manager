package com.finance.core.dao;

import java.nio.file.Path;

public interface ReportDao {

    void write(Path file, String content);

    String read(Path file);
}
