package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Arrays;
import org.jmolecules.ddd.annotation.ValueObject;

/** 提案への来店客の反応。案内や企画で「好意的か」を見分けるのに使う。 */
@ValueObject
public enum 反応 {
    喜んだ, ふつう, 合わなかった, 未確認;

    public static 反応 名称から(String 名称) {
        return Arrays.stream(values())
                .filter(反応 -> 反応.name().equals(名称))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("反応は、喜んだ・ふつう・合わなかった・未確認から選んでください"));
    }
}
