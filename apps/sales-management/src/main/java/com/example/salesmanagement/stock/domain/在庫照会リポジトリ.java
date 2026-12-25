package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 在庫照会の保管庫。読むだけで、表は足さない。残数は、引当の候補と同じ式（履歴から導く）で求める。
 */
@Repository
public interface 在庫照会リポジトリ {

    /** 推移に出す週の数。 */
    int 推移の週数 = 8;

    /** 条件に合う、残数が 1 以上のロットを、期限の早い順に。 */
    在庫の一覧 探す(在庫の絞り込み 条件, LocalDate 今日);

    /** 1 つのロットの期限と残数。残数が 0 でも返す。ロットが無ければ空。 */
    Optional<ロットの現況> ロットの現況(ロットの鍵 ロット);

    /** 冷凍在庫の、直近の週ごとの残数の合計（各週末の 24 時時点。入出庫履歴の移動日時で絞って導く）。 */
    冷凍在庫の推移 冷凍在庫の推移を求める(LocalDate 今日);
}
