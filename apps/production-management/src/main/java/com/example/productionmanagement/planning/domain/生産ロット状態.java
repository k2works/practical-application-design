package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 生産ロットの状態。次の状態は、その状態へ進める Bolt で足す。 */
@ValueObject
public enum 生産ロット状態 {
    計画,
    指示済,
    仕掛,
    仕上完了,
    処置待ち,
    検査済,
    取消
}
