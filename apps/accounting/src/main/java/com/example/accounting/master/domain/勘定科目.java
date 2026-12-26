package com.example.accounting.master.domain;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.記録の内容;
import java.util.HashMap;
import java.util.Map;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 勘定科目。
 * 取引を分類する科目。コードの先頭と区分は一致する。
 */
@AggregateRoot
public record 勘定科目(@Identity 勘定科目コード コード, 勘定科目名 名称, 科目の分類 分類, 集計区分 集計, 表示順 表示順) {

    public 勘定科目 {
        取引要素区分 期待 = 大分類.コードから求める(コード).取引要素();
        if (期待 != 分類.要素()) {
            throw new 業務ルール違反("%d で始まるコードは「%s」の科目です。コードか区分を直してください。"
                    .formatted(コード.大分類の番号(), 期待));
        }
    }

    /** 利用者が登録する科目は、すべて仕訳に使える計上科目になる。 */
    public static 勘定科目 新しく作る(勘定科目コード コード, 勘定科目名 名称, 科目の分類 分類, 表示順 表示順) {
        return new 勘定科目(コード, 名称, 分類, 集計区分.計上科目, 表示順);
    }

    public boolean 仕訳に使える() {
        return 集計 == 集計区分.計上科目;
    }

    /** 監査に残す、今の値。費用の科目でなければ、費用の区分は含めない。 */
    public 記録の内容 記録の内容() {
        Map<String, String> 項目 = new HashMap<>(Map.of(
                "勘定科目名", 名称.値(),
                "取引要素区分", 分類.要素().name(),
                "集計区分", 集計.name(),
                "表示順", String.valueOf(表示順.値())));
        分類.費用の区分().ifPresent(区分 -> 項目.put("費用区分", 区分.name()));
        return new 記録の内容(項目);
    }

    /** 見出しから自分までのコードの並び。中分類と小計を作るまでは、大分類のすぐ下に置く。 */
    public String パス() {
        return 大分類.コードから求める(コード).見出しのコード().値() + "~" + コード.値();
    }
}
