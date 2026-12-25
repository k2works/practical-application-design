package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.stock.domain.ロットの鍵;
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
}
