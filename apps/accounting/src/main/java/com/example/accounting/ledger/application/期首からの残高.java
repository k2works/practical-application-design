package com.example.accounting.ledger.application;

import com.example.accounting.ledger.domain.科目の増減の一覧;
import java.time.LocalDate;

/**
 * 期首からの残高。
 * 期首から月の末日までの増減と、その月を締めたかどうか。
 */
public record 期首からの残高(LocalDate 期首, 科目の増減の一覧 増減, boolean 締め済) {
}
