package com.example.productionmanagement.planning.domain;

import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットごとの、完了した工程でいちばん少ない加工数。完了した工程がないロットは、持たない。 */
@ValueObject
public record 出来高一覧(Map<ロット番号, Integer> 値) {

    public 出来高一覧 {
        値 = Map.copyOf(値);
    }

    /** 取り消せる残り。作り終えた数がロット数量に届かない分。 */
    public int 残数(生産ロット ロット) {
        return Math.max(0, ロット.数量() - できた数(ロット));
    }

    public int できた数(生産ロット ロット) {
        return 値.getOrDefault(ロット.番号(), ロット.数量());
    }
}
