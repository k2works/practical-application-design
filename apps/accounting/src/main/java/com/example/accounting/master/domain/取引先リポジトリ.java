package com.example.accounting.master.domain;

import com.example.accounting.shared.操作者;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 取引先リポジトリ。
 */
@Repository
public interface 取引先リポジトリ {

    取引先の一覧 すべての取引先();

    /**
     * @throws 取引先コードの重複 同じコードの取引先がすでにあるとき
     */
    void 新しい取引先を残す(取引先 相手, 操作者 操作者);
}
