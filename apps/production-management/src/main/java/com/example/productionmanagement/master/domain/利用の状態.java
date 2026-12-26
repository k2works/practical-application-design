package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** マスタを新しい業務で使えるかと、変更の版。版は、変えるたびに 1 つ進む。 */
@ValueObject
public record 利用の状態(boolean 停止中, int 版) {

    static final 利用の状態 最初 = new 利用の状態(false, 1);
}
