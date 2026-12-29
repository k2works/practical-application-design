package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.BSPL区分;
import com.example.accounting.master.domain.勘定科目の一覧;
import org.jmolecules.ddd.annotation.Service;

/**
 * 期首残高ポリシー。
 * 期首残高に入力できるのは、貸借対照表の科目だけ。
 */
@Service
public final class 期首残高ポリシー {

    private final 勘定科目の一覧 科目;

    public 期首残高ポリシー(勘定科目の一覧 科目) {
        this.科目 = 科目;
    }

    /** 登録されていない科目は、下書きの保存の検査が断る。 */
    public void 確かめる(仕訳明細の集まり 明細) {
        明細.値().forEach(行 -> 行.貸借明細().forEach(一件 -> 科目.探す(一件.科目())
                .filter(対象 -> 対象.分類().要素().bspl区分() != BSPL区分.BS)
                .ifPresent(対象 -> {
                    throw new 明細の誤り(行.番号(), "科目 %s（%s）は貸借対照表の科目ではないので、期首残高を入力できません。"
                            .formatted(対象.コード().値(), 対象.名称().値()));
                })));
    }
}
