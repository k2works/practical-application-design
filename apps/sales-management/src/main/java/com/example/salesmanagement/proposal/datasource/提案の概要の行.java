package com.example.salesmanagement.proposal.datasource;

import java.time.LocalDateTime;

/** 顧客の提案履歴の 1 行。現在の反応と、追記の回数を持つ。 */
public record 提案の概要の行(
        String 番号,
        LocalDateTime 提案日時,
        String 調理法,
        String 販売番号,
        String 反応,
        String メモ,
        int 反応の回数) {
}
