package com.finance.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.core.exception.ValidationException;
import com.finance.core.model.CategorySnapshot;
import com.finance.core.model.TransactionSnapshot;
import com.finance.core.model.WalletSnapshot;
import com.finance.infra.codec.CsvSnapshotCodec;
import com.finance.infra.codec.JsonSnapshotCodec;
import java.util.List;
import org.junit.jupiter.api.Test;

class SnapshotCodecTest {

    private final JsonSnapshotCodec json = new JsonSnapshotCodec();
    private final CsvSnapshotCodec csv = new CsvSnapshotCodec();

    private final WalletSnapshot snapshot = new WalletSnapshot("anna",
            List.of(new CategorySnapshot("Еда", "1500.00"), new CategorySnapshot("Зарплата", null)),
            List.of(new TransactionSnapshot(
                    "id-1", "INCOME", "Зарплата", "50000.00", "2026-03-01", "Аванс, \"март\"")));

    @Test
    void jsonRoundTrip() {
        WalletSnapshot decoded = json.decode(json.encode(snapshot));

        assertEquals(snapshot, decoded);
    }

    @Test
    void jsonAcceptsNumbersForAmountsAndMissingOptionalFields() {
        WalletSnapshot decoded = json.decode("{\"categories\":[{\"name\":\"Еда\",\"budget\":100}],"
                + "\"transactions\":[{\"type\":\"EXPENSE\",\"category\":\"Еда\",\"amount\":12.5,"
                + "\"date\":\"2026-01-02\"}]}");

        assertEquals("100", decoded.categories().get(0).budget());
        assertEquals("12.5", decoded.transactions().get(0).amount());
        assertNull(decoded.transactions().get(0).description());
    }

    @Test
    void jsonRejectsStructuralProblems() {
        assertThrows(ValidationException.class, () -> json.decode("[]"));
        assertThrows(ValidationException.class, () -> json.decode("{\"categories\":{}}"));
        assertThrows(ValidationException.class, () -> json.decode("{\"categories\":[{\"name\":{}}]}"));
        assertThrows(ValidationException.class, () -> json.decode("{broken"));
        assertThrows(ValidationException.class, () -> json.decode(""));
    }

    @Test
    void csvRoundTripKeepsCommasAndQuotes() {
        String encoded = csv.encode(snapshot);
        WalletSnapshot decoded = csv.decode(encoded);

        assertTrue(encoded.startsWith("kind,category,amount,date,description\n"));
        assertEquals(snapshot.categories(), decoded.categories());
        assertEquals("Аванс, \"март\"", decoded.transactions().get(0).description());
        assertEquals("INCOME", decoded.transactions().get(0).type());
    }

    @Test
    void csvRejectsBadInput() {
        assertThrows(ValidationException.class, () -> csv.decode(""));
        assertThrows(ValidationException.class, () -> csv.decode("a,b,c\n"));
        assertThrows(ValidationException.class, () -> csv.decode(CsvSnapshotCodecHeader.LINE + "\nINCOME,Еда,5\n"));
        assertThrows(ValidationException.class,
                () -> csv.decode(CsvSnapshotCodecHeader.LINE + "\nGIFT,Еда,5,2026-01-01,\n"));
        assertThrows(ValidationException.class,
                () -> csv.decode(CsvSnapshotCodecHeader.LINE + "\nINCOME,\"Еда,5,2026-01-01,\n"));
    }
}
