package com.example.productionmanagement.diemaking.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 変更を言い出した側。 */
@ValueObject
public enum 変更の発生元 {
    発注元,
    社内;

    /** 画面で選んだ値から決める。 */
    public static 変更の発生元 選ぶ(String 値) {
        return Stream.of(values())
                .filter(発生元 -> 発生元.name().equals(値))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("発生元を選んでください"));
    }
}
