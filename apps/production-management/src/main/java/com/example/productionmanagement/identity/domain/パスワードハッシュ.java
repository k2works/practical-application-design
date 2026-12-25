package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 保存するパスワードのハッシュ。 */
@ValueObject
public record パスワードハッシュ(String 値) {

    /** どのパスワードとも一致しない値。移行の初期データが入れる。 */
    public static final パスワードハッシュ 未設定 = new パスワードハッシュ("!");
}
