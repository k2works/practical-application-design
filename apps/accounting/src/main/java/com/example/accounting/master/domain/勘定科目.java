package com.example.accounting.master.domain;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.記録の内容;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 勘定科目。
 * 取引を分類する科目。コードの先頭と区分は一致する。
 */
@AggregateRoot
public record 勘定科目(@Identity 勘定科目コード コード, 勘定科目名 名称, 科目の分類 分類, 集計区分 集計, 表示順 表示順,
                  boolean 有効, boolean 取引先必須) {

    public 勘定科目 {
        取引要素区分 期待 = 大分類.コードから求める(コード).取引要素();
        if (期待 != 分類.要素()) {
            throw new 業務ルール違反("%s で始まるコードは「%s」の科目です。コードか区分を直してください。"
                    .formatted(大分類.コードから求める(コード).先頭の数字(), 期待));
        }
    }

    /** 利用者が登録する科目は、すべて仕訳に使える計上科目になる。 */
    public static 勘定科目 新しく作る(勘定科目コード コード, 勘定科目名 名称, 科目の分類 分類, 表示順 表示順) {
        return new 勘定科目(コード, 名称, 分類, 集計区分.計上科目, 表示順, true, false);
    }

    public boolean 仕訳に使える() {
        return 有効 && 集計 == 集計区分.計上科目;
    }

    /** コードと区分は変えない。仕訳で使われた科目の意味が変わらないようにする。 */
    public 勘定科目 変える(勘定科目名 新しい名称, Optional<費用区分> 費用の区分, 表示順 新しい表示順) {
        変えられることを確かめる();
        return new 勘定科目(コード, 新しい名称, new 科目の分類(分類.要素(), 費用の区分), 集計, 新しい表示順, 有効, 取引先必須);
    }

    /** 削除はしない。過去の仕訳と残高が残るように、選べなくする。 */
    public 勘定科目 無効にする() {
        変えられることを確かめる();
        return new 勘定科目(コード, 名称, 分類, 集計, 表示順, false, 取引先必須);
    }

    /** 誤って無効にした科目を、もう一度選べるようにする。 */
    public 勘定科目 有効に戻す() {
        無効であることを確かめる();
        return new 勘定科目(コード, 名称, 分類, 集計, 表示順, true, 取引先必須);
    }

    public void 無効であることを確かめる() {
        if (有効) {
            throw new 業務ルール違反("無効な科目ではありません。");
        }
    }

    /** 仕訳で取引先を必ず選ぶ科目かを決める。 */
    public 勘定科目 取引先の要否(boolean 必須) {
        return new 勘定科目(コード, 名称, 分類, 集計, 表示順, 有効, 必須);
    }

    public boolean 収益の科目() {
        return 分類.要素() == 取引要素区分.収益;
    }

    /** 製品別の損益を出すので、製品を選べるのは収益と費用の科目だけ。 */
    public boolean 製品を選べる() {
        return 分類.要素() == 取引要素区分.収益 || 分類.要素() == 取引要素区分.費用;
    }

    public void 変えられることを確かめる() {
        if (集計 != 集計区分.計上科目) {
            throw new 業務ルール違反("見出しの科目は変えられません。");
        }
        if (!有効) {
            throw new 業務ルール違反("無効にした科目は変えられません。");
        }
    }

    /** 監査に残す、今の値。費用の科目でなければ、費用の区分は含めない。 */
    public 記録の内容 記録の内容() {
        Map<String, String> 項目 = new HashMap<>(Map.of(
                "勘定科目名", 名称.値(),
                "取引要素区分", 分類.要素().name(),
                "集計区分", 集計.name(),
                "表示順", String.valueOf(表示順.値()),
                "有効", String.valueOf(有効),
                "取引先必須", String.valueOf(取引先必須)));
        分類.費用の区分().ifPresent(区分 -> 項目.put("費用区分", 区分.name()));
        return new 記録の内容(項目);
    }

    /** 見出しから自分までのコードの並び。流動と固定の科目は、大分類と中分類の見出しの下に置く。 */
    public String パス() {
        String 大見出し = 大分類.コードから求める(コード).見出しのコード().値();
        Stream<String> 中見出し = 中分類.コードから求める(コード).stream()
                .map(分類 -> 分類.見出しのコード().値())
                .filter(見出し -> !見出し.equals(コード.値()));
        return Stream.of(Stream.of(大見出し), 中見出し, Stream.of(コード.値()))
                .flatMap(一部 -> 一部)
                .collect(Collectors.joining("~"));
    }
}
