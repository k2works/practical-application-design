package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 資材の数量の単位。 */
@ValueObject
public enum 単位 {
    個("PCS", "個"),
    キログラム("KG", "kg"),
    メートル("M", "m"),
    枚("SHT", "枚");

    private final String 単位コード;
    private final String 単位記号;

    単位(String コード, String 記号) {
        this.単位コード = コード;
        this.単位記号 = 記号;
    }

    public String コード() {
        return 単位コード;
    }

    public String 記号() {
        return 単位記号;
    }

    public static 単位 選ぶ(String コード) {
        return Stream.of(values())
                .filter(単位 -> 単位.単位コード.equals(コード))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("単位を選んでください"));
    }
}
