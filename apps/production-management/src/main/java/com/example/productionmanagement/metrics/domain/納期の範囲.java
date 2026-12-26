package com.example.productionmanagement.metrics.domain;

import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 納期の始まりと終わり。どちらも、決めなければ null。両端の日を含む。 */
@ValueObject
public record 納期の範囲(LocalDate から, LocalDate まで) {

    public 納期の範囲 {
        if (から != null && まで != null && から.isAfter(まで)) {
            throw new 業務ルール違反("納期の終わりには、始まり以後の日付を入力してください");
        }
    }

    /** 画面で入力された文字列から作る。空なら、絞り込まない。 */
    public static 納期の範囲 読む(String から, String まで) {
        return new 納期の範囲(日付("納期の始まり", から), 日付("納期の終わり", まで));
    }

    private static LocalDate 日付(String 項目名, String 入力) {
        return 入力.isBlank() ? null : new 入力の文字列(項目名, 入力).日付();
    }
}
