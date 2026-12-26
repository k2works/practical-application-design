package com.example.salesmanagement.shared;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Service;

/**
 * 売上の計上の窓口（ADR-015 の形）。EC 注文は、出荷を記録するとき、売上を EC の販路で計上する。売上は sales が持つので、
 * EC 注文のコンテキストが知るのは、この口だけ。顧客番号は書かない（G5）。同じ注文を 2 回計上すると、断られる。
 */
@Service
@FunctionalInterface
public interface 売上の計上の窓口 {

    /** EC 注文の出荷を、発生元（種別「出荷」・EC 注文番号）つきの売上として計上する。 */
    void 出荷から計上する(String 注文番号, LocalDate 計上日, EC売上の行の一覧 行);
}
