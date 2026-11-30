package com.finance.infra.dao;

import com.finance.core.dao.ReportDao;
import java.nio.file.Path;

public class FileReportDao implements ReportDao {

    @Override
    public void write(Path file, String content) {
        FileSupport.write(file, content);
    }

    @Override
    public String read(Path file) {
        return FileSupport.read(file);
    }
}
