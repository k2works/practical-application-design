package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.Repository;

/** 配送依頼の出力の保管庫。出力のたびに追記するだけ（更新・削除はしない）。 */
@Repository
public interface 配送依頼出力リポジトリ {

    /** 与えた注文のうち、すでに配送依頼のデータに入れたもの。 */
    EC注文番号の一覧 出力済み(List<EC注文番号> 注文);

    /** 配送依頼のデータに入れた注文を、出力の日時つきで足す。 */
    void 記録する(List<EC注文番号> 注文);
}
