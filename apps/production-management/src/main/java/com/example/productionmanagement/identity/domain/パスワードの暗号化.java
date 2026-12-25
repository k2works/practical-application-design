package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.Service;

/** パスワードをハッシュにして確かめる窓口。 */
@Service
public interface パスワードの暗号化 {

    パスワードハッシュ 暗号化する(パスワード パスワード);

    boolean 一致する(パスワード パスワード, パスワードハッシュ ハッシュ);
}
