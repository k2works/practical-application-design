package com.example.productionmanagement.shared;

import java.util.UUID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 入力の画面を開くたびに変わる番号。同じ登録が 2 度届いたことを見つける。 */
@ValueObject
public record 確定要求ID(UUID 値) {

    /** 画面から送り返された文字列から作る。 */
    public static 確定要求ID 読む(String 入力) {
        try {
            return new 確定要求ID(UUID.fromString(入力));
        } catch (IllegalArgumentException 例外) {
            throw (業務ルール違反) new 業務ルール違反("画面を開き直して、もう一度入力してください").initCause(例外);
        }
    }
}
