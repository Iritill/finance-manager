package com.finance.core.codec;

import com.finance.core.model.ReportFormat;
import com.finance.core.model.WalletSnapshot;

public interface SnapshotCodec {

    ReportFormat format();

    String encode(WalletSnapshot snapshot);

    WalletSnapshot decode(String content);
}
