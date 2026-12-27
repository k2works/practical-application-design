package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.Repository;

/**
 * 仕訳一覧の参照。
 * 起票日の順に返す。
 */
@Repository
@FunctionalInterface
public interface 仕訳一覧の参照 {

    仕訳一覧 一覧(一覧の条件 条件);
}
