package com.example.accounting.journal.presentation;

import com.example.accounting.master.domain.勘定科目;

/**
 * 科目の選択肢。
 * 画面が製品の欄を開くか、取引先を必須と示すか、製品の既定の税区分を入れるかを決める属性を持つ。
 */
public record 科目の選択肢(String code, String label, boolean productAllowed, boolean partnerRequired,
        boolean revenue) {

    static 科目の選択肢 科目から作る(勘定科目 科目) {
        return new 科目の選択肢(科目.コード().値(), 科目.コード().値() + " " + 科目.名称().値(),
                科目.製品を選べる(), 科目.取引先必須(), 科目.収益の科目());
    }
}
