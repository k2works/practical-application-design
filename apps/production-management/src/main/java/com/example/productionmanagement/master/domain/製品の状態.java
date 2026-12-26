package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 製品を新しい受注で使えるかと、変更の版。版は、変えるたびに 1 つ進む。 */
@ValueObject
public record 製品の状態(boolean 停止中, int 版) {

    static final 製品の状態 最初 = new 製品の状態(false, 1);
}
