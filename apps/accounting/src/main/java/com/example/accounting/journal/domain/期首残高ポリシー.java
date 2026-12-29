package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.BSPL区分;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.金額;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.jmolecules.ddd.annotation.Service;

/**
 * 期首残高ポリシー。
 * 期首残高に入力できるのは、貸借対照表の科目だけ。取引先別の内訳を持つ科目は、内訳の合計が科目の残高と一致すること。
 */
@Service
public final class 期首残高ポリシー {

    private final 勘定科目の一覧 科目;

    public 期首残高ポリシー(勘定科目の一覧 科目) {
        this.科目 = 科目;
    }

    public void 確かめる(仕訳明細の集まり 明細, List<科目の残高> 残高) {
        貸借対照表の科目だけか確かめる(明細);
        内訳の合計を確かめる(明細, 残高);
    }

    /** 借方を正、貸方を負にして、科目ごとに内訳と残高を突き合わせる。 */
    private void 内訳の合計を確かめる(仕訳明細の集まり 明細, List<科目の残高> 残高) {
        Map<勘定科目コード, 金額> 差 = new TreeMap<>(Comparator.comparing(勘定科目コード::値));
        残高.forEach(一件 -> 差.merge(一件.科目(), 借方を正にする(一件.側(), 一件.額()), 金額::足す));
        明細.値().stream().flatMap(仕訳明細::貸借明細)
                .filter(一件 -> 差.containsKey(一件.科目()) || 取引先が必須(一件.科目()))
                .forEach(一件 -> 差.merge(
                        一件.科目(), 借方を正にする(一件.側(), 一件.金額().値()).符号を反転する(), 金額::足す));
        差.forEach((コード, 額) -> {
            if (!額.ゼロである()) {
                throw new 業務ルール違反("科目 %s（%s）の内訳の合計が、科目の残高と合いません（差額 %s）。".formatted(
                        コード.値(), 科目.探す(コード).map(対象 -> 対象.名称().値()).orElse("未登録"),
                        (額.負である() ? 額.符号を反転する() : 額).表示()));
            }
        });
    }

    private boolean 取引先が必須(勘定科目コード コード) {
        return 科目.探す(コード).filter(勘定科目::取引先必須).isPresent();
    }

    private static 金額 借方を正にする(貸借区分 側, 金額 額) {
        return 側 == 貸借区分.借方 ? 額 : 額.符号を反転する();
    }

    /** 登録されていない科目は、下書きの保存の検査が断る。 */
    private void 貸借対照表の科目だけか確かめる(仕訳明細の集まり 明細) {
        明細.値().forEach(行 -> 行.貸借明細().forEach(一件 -> 科目.探す(一件.科目())
                .filter(対象 -> 対象.分類().要素().bspl区分() != BSPL区分.BS)
                .ifPresent(対象 -> {
                    throw new 明細の誤り(行.番号(), "科目 %s（%s）は貸借対照表の科目ではないので、期首残高を入力できません。"
                            .formatted(対象.コード().値(), 対象.名称().値()));
                })));
    }
}
