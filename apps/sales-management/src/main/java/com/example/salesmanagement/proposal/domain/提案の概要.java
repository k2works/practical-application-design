package com.example.salesmanagement.proposal.domain;

import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 顧客の提案履歴の 1 行。現在の反応は、追記された反応の最後。反応の回数が 2 以上なら、追記がある。
 */
@ValueObject
public record 提案の概要(
        提案番号 番号,
        LocalDateTime 提案日時,
        提案した商品の表示 商品,
        String 調理法の値,
        String 販売番号の値,
        反応の記録 現在の反応,
        int 反応の回数) {

    public Optional<String> 調理法() {
        return Optional.ofNullable(調理法の値);
    }

    public Optional<String> 販売番号() {
        return Optional.ofNullable(販売番号の値);
    }
}
