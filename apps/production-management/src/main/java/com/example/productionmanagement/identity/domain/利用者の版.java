package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 内容の版は同時の変更に気づくため、ログインの版は古いログインを切るために使う。 */
@ValueObject
public record 利用者の版(int 内容, int ログイン) {
}
