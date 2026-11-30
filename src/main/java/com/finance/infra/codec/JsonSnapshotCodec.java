package com.finance.infra.codec;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.finance.core.codec.SnapshotCodec;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.ReportFormat;
import com.finance.core.model.WalletSnapshot;

public class JsonSnapshotCodec implements SnapshotCodec {

    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .enable(SerializationFeature.INDENT_OUTPUT);

    @Override
    public ReportFormat format() {
        return ReportFormat.JSON;
    }

    @Override
    public String encode(WalletSnapshot snapshot) {
        try {
            return mapper.writeValueAsString(snapshot) + "\n";
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Не удалось сформировать JSON", e);
        }
    }

    @Override
    public WalletSnapshot decode(String content) {
        if (content == null || content.isBlank()) {
            throw new ValidationException("Некорректный JSON: файл пуст.");
        }
        try {
            WalletSnapshot snapshot = mapper.readValue(content, WalletSnapshot.class);
            if (snapshot == null) {
                throw new ValidationException("Некорректный JSON: ожидался объект.");
            }
            return snapshot;
        } catch (JsonProcessingException e) {
            throw new ValidationException("Некорректный JSON: " + e.getOriginalMessage());
        }
    }
}
