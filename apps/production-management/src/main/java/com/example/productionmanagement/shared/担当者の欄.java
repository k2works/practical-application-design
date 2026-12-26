package com.example.productionmanagement.shared;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 実績や検査を登録する画面の、担当者を選ぶ欄。画面が読むので、項目名は英字にする。
 * 共用端末では、端末と同じ部門の人を先に出し、ほかの部門の人を分ける。個人のログインでは、分けずに near に入れる。
 */
@ValueObject
public record 担当者の欄(boolean shared, 選べる人の一覧 near, 選べる人の一覧 others, String chosen) {

    public static 担当者の欄 個人のログイン(選べる人の一覧 人, String 選んだ人) {
        return new 担当者の欄(false, 人, new 選べる人の一覧(List.of()), 選んだ人);
    }

    public static 担当者の欄 共用端末(選べる人の一覧 人, String 部門, String 選んだ人) {
        return new 担当者の欄(true, 人.部門の人(部門), 人.ほかの部門の人(部門), 選んだ人);
    }

    /** 選んだ人が隠れたまま登録しないように、ほかの部門の人を選んでいれば開いておく。 */
    public boolean othersOpen() {
        return near.people().isEmpty() || others.含む(chosen);
    }
}
