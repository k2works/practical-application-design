package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 引当の保管庫。引当・引当明細・入出庫履歴は追記だけで、1 つの取引で保存する。
 * 残数の確認と、ロット内連番の採りは、1 つの SQL の文で行い、同時の引当を一意制約で守る（ADR-019）。
 */
@Repository
public interface 引当リポジトリ {

    引当番号 引当番号を採番する(LocalDate 日付);

    /** 商品の、残数が 1 以上のロット。期限の並びは決めない（先入先出の規則が決める）。 */
    引当候補の一覧 候補を探す(商品コード 商品コード);

    /** 候補を探す のうち、期限が指定の日より前のロットを、検索の段階で外したもの。引当に使う。 */
    引当候補の一覧 期限内の候補を探す(商品コード 商品コード, LocalDate 今日);

    /**
     * 引当・引当明細と、ロットごとの「引当」の履歴を追記する。
     *
     * @throws 同時の更新 同時に別の操作が同じロットに書いたとき
     * @throws com.example.salesmanagement.shared.業務ルール違反 書く時点で残数が足りないとき
     */
    default void 記録する(引当 引当, LocalDateTime 日時) {
        記録する(引当, 再送防止の識別子.なし(), 日時);
    }

    /** 再送防止の識別子つきで記録する。同じ識別子と商品の引当は、二重に作れない（ADR-020）。 */
    void 記録する(引当 引当, 再送防止の識別子 識別子, LocalDateTime 日時);

    /** 同じ再送防止の識別子で、その商品について記録した引当（ギフトセットは構成商品ごとに 1 件）。無ければ空。 */
    Optional<引当> 識別子で探す(再送防止の識別子 識別子, 商品コード 商品コード);

    Optional<引当> 探す(引当番号 番号);

    /** ロットごとの「出庫」の履歴を追記する。 */
    void 出庫を記録する(引当 引当, LocalDateTime 日時);

    /** ロットごとの「引当取消」の履歴を追記する。 */
    void 取消を記録する(引当 引当, LocalDateTime 日時);
}
