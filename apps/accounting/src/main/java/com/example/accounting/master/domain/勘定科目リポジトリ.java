package com.example.accounting.master.domain;

import com.example.accounting.shared.操作者;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 勘定科目リポジトリ。
 */
@Repository
public interface 勘定科目リポジトリ {

    勘定科目の一覧 すべての科目();

    /**
     * 新しい科目を、階層と一緒に残す。
     *
     * @throws 勘定科目コードの重複 同じコードの科目がすでにあるとき
     */
    void 新しい科目を残す(勘定科目 科目, 操作者 操作者);
}
