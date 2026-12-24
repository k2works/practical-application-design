package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 完成入庫の保管庫。完成入庫・製品ロット・製造入庫と製造使用の履歴は、追記だけで、1 つの取引で保存する。
 */
@Repository
public interface 完成入庫リポジトリ {

    完成入庫番号 完成入庫番号を採番する(LocalDate 日付);

    ロット番号 ロット番号を採番する(LocalDate 日付);

    /**
     * 完成入庫・製品ロット・製造入庫の履歴・原料ごとの製造使用の履歴を保存する。
     *
     * @throws com.example.salesmanagement.shared.業務ルール違反 同じ商品に同じロット番号があるとき、残数が足りないとき
     * @throws 同時の更新 同時に別の操作が同じロットに書いたとき
     */
    void 記録する(完成入庫 完成入庫, 在庫ロット 製品ロット, List<製造使用の明細> 使った原料, LocalDateTime 日時);

    /** 同じ再送防止の識別子で記録した完成入庫の控え（ADR-020）。無ければ空。 */
    Optional<完成入庫の控え> 識別子で探す(再送防止の識別子 識別子);
}
