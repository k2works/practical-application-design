package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査ログの 1 件。追記だけで、書き換えない。
 */
@MustSee(topic = MustSee.題材.監査, description = "1 件に残す内容。だれが、いつ、何に、何をして、どうなったか。")
@ValueObject
public record 監査記録(
        String ログインID, 監査操作 操作, 記録の結果 結果, 記録の対象 対象, LocalDateTime 日時, String 備考) {

    private static final int ログインIDの長さ = 50;

    public 監査記録 {
        ログインID = ログインID.substring(0, Math.min(ログインIDの長さ, ログインID.length()));
    }
}
