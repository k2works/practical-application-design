package com.example.salesmanagement.ecorder.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** EC 注文の保管庫。追記だけで、状態は履歴の最後の行から導く。 */
@Repository
public interface EC注文リポジトリ {

    /** 同じ EC 注文番号への同時の操作を、取引が終わるまで直列にする。 */
    void 押さえる(EC注文番号 番号);

    /** 取り込む（注文・明細・顧客・最初の状態）。同じ EC 注文番号がすでにあれば、何もせず false（冪等）。 */
    boolean 取り込む(EC注文 注文);

    Optional<EC注文> 探す(EC注文番号 番号);

    /** 一覧に出す要約（保留を先頭に、新しい順）。 */
    EC注文の要約の一覧 要約の一覧();

    /** 保留の注文の明細にあって、対応表にまだ無い EC 商品（コードの順）。 */
    EC商品コードの一覧 未対応の商品();

    /** いま保留の注文の番号（取り込んだ順）。対応表が変わったときに、取り込める注文を探すのに使う。 */
    保留の注文の番号 保留の注文の番号();

    /** 状態の履歴に 1 行足す。 */
    void 状態を記録する(EC注文番号 番号, EC注文の状態 状態);
}
