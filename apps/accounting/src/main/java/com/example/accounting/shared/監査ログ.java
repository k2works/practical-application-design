package com.example.accounting.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 監査ログ。
 * 業務の処理が、行った操作を残す窓口（ADR-012）。利用者を持つ側が実装する。
 */
@Service
@FunctionalInterface
public interface 監査ログ {

    /** 業務と同じトランザクションの中で呼ぶ。業務と記録の、片方だけが残らないようにする。 */
    void 残す(監査の記録 記録);
}
