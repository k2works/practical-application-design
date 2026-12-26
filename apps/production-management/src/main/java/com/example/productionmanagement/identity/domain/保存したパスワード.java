package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 保存しているパスワード。人から渡されたままなら、仮のもの。 */
@ValueObject
public record 保存したパスワード(パスワードハッシュ ハッシュ, boolean 仮である) {

    public boolean 未設定である() {
        return パスワードハッシュ.未設定.equals(ハッシュ);
    }
}
