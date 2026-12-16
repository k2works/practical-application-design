package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 来店客に提案した商品・調理法と、その反応を記録したコト。追記のみで、後から変えない。
 * 反応の追記は新しい記録として残り、最後の反応が現在の反応になる（US-16）。
 */
@AggregateRoot
public record 提案履歴(
        @Identity 提案番号 番号, 顧客番号 顧客, LocalDateTime 提案日時, String 担当者コード, 提案の内容 内容, 反応の記録 最初の反応) {

    public Optional<String> 調理法() {
        return 内容.調理法();
    }

    public Optional<String> 販売番号() {
        return 内容.販売番号();
    }
}
