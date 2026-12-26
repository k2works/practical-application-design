package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 加工数が予定より少ないときの理由。 */
@ValueObject
public enum 不足理由 {
    不良,
    材料不足,
    その他;

    /** 画面で選ばれた値から作る。選んでいなければ null。 */
    public static 不足理由 読む(String 入力) {
        if (入力.isBlank()) {
            return null;
        }
        try {
            return valueOf(入力);
        } catch (IllegalArgumentException 例外) {
            throw (業務ルール違反) new 業務ルール違反("不足の理由を選び直してください").initCause(例外);
        }
    }
}
