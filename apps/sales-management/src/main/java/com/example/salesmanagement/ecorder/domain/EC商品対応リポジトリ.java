package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.商品コード;
import org.jmolecules.ddd.annotation.Repository;

/** EC 商品対応の保管庫。履歴を残し、EC 商品コードごとにいちばん新しい行を現在の対応にする。 */
@Repository
public interface EC商品対応リポジトリ {

    EC商品対応の一覧 現在の対応();

    void 対応を登録する(EC商品コード EC商品, 商品コード 商品);
}
