package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 在庫照会の保管庫。読むだけで、表は足さない。残数は、引当の候補と同じ式（履歴から導く）で求める。
 */
@Repository
@FunctionalInterface
public interface 在庫照会リポジトリ {

    /** 条件に合う、残数が 1 以上のロットを、期限の早い順に。 */
    在庫の一覧 探す(在庫の絞り込み 条件, LocalDate 今日);
}
