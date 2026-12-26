package com.example.productionmanagement.master.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 製品リポジトリ。 */
@Repository
public interface 製品リポジトリ {

    製品コード 製品コードを採番する();

    /** 製品と、その標準工程を登録する。 */
    void 登録する(製品 製品);

    製品一覧 すべての製品();

    /** 開いたときの版のままなら内容を変える。先に変えられていれば、何もせず false を返す。 */
    boolean 内容を変える(製品コード コード, 製品の内容 内容, int 開いたときの版);

    /** 指定した日から、新しい受注で使えなくする。すでに停止していれば何もしない。 */
    void 停止する(製品コード コード, LocalDate 停止日);

    void 再開する(製品コード コード);

    標準工程 標準工程(製品コード コード);
}
