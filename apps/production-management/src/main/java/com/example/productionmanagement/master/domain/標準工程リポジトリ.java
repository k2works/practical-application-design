package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 標準工程リポジトリ。 */
@Repository
public interface 標準工程リポジトリ {

    標準工程の設定 読む(製品コード コード);

    /** 製品を開いたときの版のままなら、標準工程を入れ替える。先に変えられていれば、何もせず false を返す。 */
    boolean 設定する(製品コード コード, 標準工程の設定 設定, int 開いたときの版);

    金型一覧 すべての金型();
}
