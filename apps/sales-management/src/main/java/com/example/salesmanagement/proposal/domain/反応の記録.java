package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 反応と一言メモ。メモは自由入力なので、個人情報を書かない注意を画面に出す。 */
@ValueObject
public record 反応の記録(反応 反応, String メモの値) {

    private static final int メモの長さ = 200;

    public 反応の記録 {
        if (反応 == null) {
            throw new 業務ルール違反("反応を選んでください");
        }
        メモの値 = 整える(メモの値);
        if (メモの値 != null && メモの値.length() > メモの長さ) {
            throw new 業務ルール違反("メモは " + メモの長さ + " 文字までです");
        }
    }

    private static String 整える(String 値) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        return 値.strip();
    }

    public Optional<String> メモ() {
        return Optional.ofNullable(メモの値);
    }
}
