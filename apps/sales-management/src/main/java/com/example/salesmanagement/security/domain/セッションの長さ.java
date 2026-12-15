package com.example.salesmanagement.security.domain;

import java.time.Duration;
import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 無操作でログインを切るまでの時間（NFR-S-05）。店舗スタッフだけの利用者は、営業時間中の再ログインを避ける。
 */
@ValueObject
public record セッションの長さ(Duration 店頭, Duration 事務) {

    public Duration 長さ(役割の集まり 役割) {
        return 役割.役割一覧().equals(Set.of(com.example.salesmanagement.security.domain.役割.店舗スタッフ)) ? 店頭 : 事務;
    }
}
