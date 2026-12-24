package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 入荷の保管庫。入荷と在庫ロットと入庫の履歴は、追記だけで、1 つの取引で保存する。
 */
@Repository
public interface 入荷リポジトリ {

    入荷番号 入荷番号を採番する(LocalDate 日付);

    ロット番号 ロット番号を採番する(LocalDate 日付);

    boolean 保管場所がある(保管場所 場所);

    /** 選べる保管場所。コードの順。 */
    ロケーションの一覧 保管場所の一覧();

    /** 入荷・在庫ロット・入庫の履歴を保存する。同じ商品に同じロット番号があるときは、業務ルール違反。 */
    void 記録する(入荷 入荷, Optional<在庫ロット> ロット, LocalDateTime 日時);
}
