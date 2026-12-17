package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.UUID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 案内の下書きを指す番号。作るときに UUID で付ける。 */
@ValueObject
public record 案内下書き番号(String 値) {

    public 案内下書き番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("下書きが見つかりません");
        }
    }

    public static 案内下書き番号 新しく() {
        return new 案内下書き番号(UUID.randomUUID().toString());
    }
}
