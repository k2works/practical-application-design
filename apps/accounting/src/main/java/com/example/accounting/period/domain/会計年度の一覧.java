package com.example.accounting.period.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 会計年度の一覧。
 * 開始日の順に並ぶ。
 */
@ValueObject
public record 会計年度の一覧(List<会計年度> 値) {

    public 会計年度の一覧 {
        値 = List.copyOf(値);
    }

    /** 1 つの日付が 2 つの年度に入らないようにする。同じ決算期の重複は、保存のときに断る。 */
    public void 期間が重ならないことを確かめる(会計年度 新しい年度) {
        値.stream()
                .filter(年度 -> !年度.番号().equals(新しい年度.番号()))
                .filter(年度 -> 年度.範囲().重なる(新しい年度.範囲()))
                .findFirst()
                .ifPresent(年度 -> {
                    throw new 業務ルール違反(年度.名称() + "と期間が重なります。開始日を直してください。");
                });
    }
}
