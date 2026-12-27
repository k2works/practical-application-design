package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.Repository;

/**
 * 仕訳一覧の参照。
 * 起票日の順に返す。
 */
@Repository
public interface 仕訳一覧の参照 {

    仕訳一覧 一覧(一覧の条件 条件);

    /** 一覧の先頭から飛ばす数と、返す件数を指定する。 */
    仕訳一覧 一覧(一覧の条件 条件, int 飛ばす数, int 件数);

    int 件数(一覧の条件 条件);
}
