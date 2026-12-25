package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.stock.domain.ロットの鍵;
import com.example.salesmanagement.shared.商品コード;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 企画に紐づけるものの保管庫（ロット）。紐づけは追記だけで、外す操作は無い。
 */
@Repository
public interface 企画の紐づけリポジトリ {

    boolean ロットがある(ロットの鍵 ロット);

    boolean 紐づけ済み(企画番号 番号, ロットの鍵 ロット);

    void ロットを紐づける(企画番号 番号, ロットの鍵 ロット);

    紐づいたロットの一覧 紐づいたロット(企画番号 番号);

    /** 企画から登録した商品を対応づける。1 つの企画に 1 つまで。 */
    void 商品を対応づける(企画番号 番号, 商品コード 商品);

    /** 企画から登録した商品。まだ登録していなければ空。 */
    Optional<商品コード> 対応する商品(企画番号 番号);

    /** 商品を登録した企画すべてについて、企画から登録した商品（まとめて 1 回で引く）。 */
    企画の商品の対応 商品の対応の一覧();
}
