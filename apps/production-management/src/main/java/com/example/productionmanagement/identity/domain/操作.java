package com.example.productionmanagement.identity.domain;

import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/** 認可の単位となる業務の操作と、それを許す役割（US-38）。 */
@ValueObject
public enum 操作 {
    受注の登録(役割.営業),
    受注残の参照(役割.生産管理課),
    計画の作成(役割.生産管理課),
    計画の確定(役割.生産管理課),
    /** 現場の代理入力のために、生産管理課にも許す。 */
    生産指示の参照(役割.生産管理課, 役割.製造課, 役割.品質管理課),
    実績の入力(役割.生産管理課, 役割.製造課),
    検査の登録(役割.品質管理課),
    製品在庫の参照(役割.生産管理課),
    出荷の指示(役割.生産管理課),
    納品実績の登録(役割.生産管理課),
    製品の参照(役割.営業, 役割.生産管理課, 役割.管理者),
    製品の登録(役割.生産管理課, 役割.管理者),
    工程と設備の登録(役割.生産管理課, 役割.管理者),
    利用者の管理(役割.管理者);

    private final Set<役割> 許す役割;

    操作(役割... 許す役割) {
        this.許す役割 = Set.of(許す役割);
    }

    boolean 許す(役割 役割) {
        return 許す役割.contains(役割);
    }
}
