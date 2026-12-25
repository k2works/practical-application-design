package com.example.accounting.ledger.domain;

import com.example.accounting.shared.操作者;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 残高リポジトリ。
 */
@Repository
@FunctionalInterface
public interface 残高リポジトリ {

    void 増減を足す(残高の増減 増減, 操作者 操作者);
}
