package com.example.accounting.testsupport;

import com.example.accounting.master.application.勘定科目の登録;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.period.application.会計年度の作成;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import java.time.LocalDate;
import java.util.Optional;

/** 仕訳を保存できる状態にする。売掛金・売上高・仮受消費税の科目と、2027 年度と 2028 年度の会計年度を作る。 */
public class 仕訳の準備 {

    private static final 操作者 経理 = new 操作者("keiri");

    private final 勘定科目の登録 科目の登録;
    private final 会計年度の作成 年度の作成;

    public 仕訳の準備(勘定科目の登録 科目の登録, 会計年度の作成 年度の作成) {
        this.科目の登録 = 科目の登録;
        this.年度の作成 = 年度の作成;
    }

    public void 用意する() {
        科目を作る("11410", "売掛金", 取引要素区分.資産);
        科目を作る("21510", "仮受消費税", 取引要素区分.負債);
        科目を作る("41110", "売上高", 取引要素区分.収益);
        年度の作成.作る(LocalDate.of(2027, 4, 1), 経理);
        年度の作成.作る(LocalDate.of(2028, 4, 1), 経理);
    }

    /** 製品を選べる費用の科目を足す。 */
    public void 費用の科目を足す() {
        科目の登録.登録する(勘定科目.新しく作る(new 勘定科目コード("62100"), new 勘定科目名("広告宣伝費"),
                new 科目の分類(取引要素区分.費用, Optional.of(費用区分.固定費)), new 表示順(62100)), 経理);
    }

    private void 科目を作る(String コード, String 名称, 取引要素区分 区分) {
        科目の登録.登録する(勘定科目.新しく作る(new 勘定科目コード(コード), new 勘定科目名(名称),
                new 科目の分類(区分, Optional.empty()), new 表示順(Integer.parseInt(コード))), 経理);
    }
}
