package com.example.productionmanagement.identity.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** パスワードの画面に入力された 3 つの値。 */
@ValueObject
public record パスワードの申し込み(String 現在, String 次, String 確認) {

    public パスワード 新しいパスワード(ログインID ログインID) {
        if (!次.equals(確認)) {
            throw new 業務ルール違反("新しいパスワードが、確認の欄と一致しません");
        }
        if (次.equals(現在)) {
            throw new 業務ルール違反("いまと違うパスワードにしてください");
        }
        return new パスワード(ログインID, 次);
    }

    @Override
    public String toString() {
        return "パスワードの申し込み[****]";
    }
}
