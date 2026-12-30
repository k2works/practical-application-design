package com.example.accounting.ledger.application;

import com.example.accounting.ledger.domain.科目の増減の一覧;
import java.time.LocalDate;

/**
 * 期首からの残高。
 * 期首から月の末日までの増減と、そのうち最後の月の増減。月を締めたかどうかも持つ。
 */
public record 期首からの残高(
        LocalDate 期首, LocalDate 月初, 科目の増減の一覧 増減, 科目の増減の一覧 当月の増減, boolean 締め済) {
}
