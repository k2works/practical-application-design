package com.example.productionmanagement.production.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 画面から届いた訂正。前の日の実績を直せるのは、生産管理課だけ。 */
@ValueObject
public record 訂正の依頼(訂正の元 元, int 工順, 完了の内容 内容, boolean 超過を承知, boolean 前の日も直せる) {
}
