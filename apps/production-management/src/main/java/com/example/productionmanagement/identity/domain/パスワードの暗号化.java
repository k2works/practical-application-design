package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.Service;

/** パスワードをハッシュにして確かめる窓口。 */
@Service
public interface パスワードの暗号化 {

    パスワードハッシュ 暗号化する(パスワード パスワード);

    /** 画面に入力された値と確かめる。使えない形の値は、一致しないだけにする。 */
    boolean 一致する(String 入力, パスワードハッシュ ハッシュ);
}
