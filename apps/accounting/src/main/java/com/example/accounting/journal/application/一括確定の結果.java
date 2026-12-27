package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.確定仕訳;
import java.util.List;

/**
 * 一括確定の結果。
 * 確定できた仕訳と、できなかった仕訳の理由。
 */
public record 一括確定の結果(List<確定仕訳> 確定した, List<失敗> できなかった) {

    public 一括確定の結果 {
        確定した = List.copyOf(確定した);
        できなかった = List.copyOf(できなかった);
    }

    /**
     * 確定できなかった仕訳。
     */
    public record 失敗(仕訳ID 番号, String 理由) {
    }
}
