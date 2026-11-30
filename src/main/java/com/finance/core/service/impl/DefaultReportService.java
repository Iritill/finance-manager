package com.finance.core.service.impl;

import com.finance.core.codec.SnapshotCodec;
import com.finance.core.dao.ReportDao;
import com.finance.core.model.ImportResult;
import com.finance.core.model.ReportFormat;
import com.finance.core.model.Wallet;
import com.finance.core.model.WalletSnapshot;
import com.finance.core.service.ReportService;
import com.finance.core.service.WalletService;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DefaultReportService implements ReportService {

    private final WalletService walletService;
    private final ReportDao reportDao;
    private final Map<ReportFormat, SnapshotCodec> codecs = new EnumMap<>(ReportFormat.class);

    public DefaultReportService(WalletService walletService, ReportDao reportDao, List<SnapshotCodec> codecs) {
        this.walletService = Objects.requireNonNull(walletService);
        this.reportDao = Objects.requireNonNull(reportDao);
        codecs.forEach(codec -> this.codecs.put(codec.format(), codec));
    }

    @Override
    public void export(String login, Path file, ReportFormat format) {
        Wallet wallet = walletService.get(login);
        reportDao.write(file, codecs.get(format).encode(wallet.toSnapshot()));
    }

    @Override
    public ImportResult importFrom(String login, Path file, ReportFormat format) {
        walletService.get(login);
        WalletSnapshot snapshot = codecs.get(format).decode(reportDao.read(file));
        Wallet imported = Wallet.fromSnapshot(snapshot.withOwner(login));
        walletService.replace(login, imported);
        return new ImportResult(imported.categories().size(), imported.transactions().size());
    }
}
