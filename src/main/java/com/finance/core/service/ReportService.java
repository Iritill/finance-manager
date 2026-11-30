package com.finance.core.service;

import com.finance.core.model.ImportResult;
import com.finance.core.model.ReportFormat;
import java.nio.file.Path;

public interface ReportService {

    void export(String login, Path file, ReportFormat format);

    ImportResult importFrom(String login, Path file, ReportFormat format);
}
