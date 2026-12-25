package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 科目の分類。
 * 取引要素区分と、費用の科目だけが持つ費用の区分の組み合わせ。
 */
@ValueObject
public record 科目の分類(取引要素区分 要素, Optional<費用区分> 費用の区分) {

    public 科目の分類 {
        if (要素.費用区分が必須か() && 費用の区分.isEmpty()) {
            throw new 業務ルール違反("費用の科目は、費用の区分（変動費・固定費・対象外）を選んでください。");
        }
        if (!要素.費用区分が必須か() && 費用の区分.isPresent()) {
            throw new 業務ルール違反("費用の区分は、費用の科目だけで選べます。");
        }
    }
}
