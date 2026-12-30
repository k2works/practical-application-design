package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** EC 注文の出荷の記録の保管庫。追記だけで、1 注文に 1 行。 */
@Repository
public interface EC出荷リポジトリ {

    void 記録する(EC出荷 出荷);

    Optional<EC出荷> 探す(EC注文番号 注文);

    /** 注文の出荷を、まとめて読む（出荷していない注文は、結果に出ない）。配送番号は、訂正があればいまの番号。 */
    EC出荷の一覧 まとめて探す(List<EC注文番号> 注文);

    /** 出荷を記録した注文を、新しい順に、件数まで（訂正の画面に出す）。 */
    EC出荷の一覧 直近の出荷(int 件数);

    /** 注文番号か、いまの配送番号の一部（部分一致）で、新しい順に、件数まで。検索語の特殊文字は文字として扱う。 */
    EC出荷の一覧 検索する(String 検索語, int 件数);

    /** 配送番号の訂正を追記する（元の番号は消さない）。いまの配送番号は、いちばん新しい訂正後の番号になる。 */
    void 配送番号を訂正する(EC注文番号 注文, 配送番号 元, 配送番号 後, java.time.LocalDateTime 訂正日時);
}
