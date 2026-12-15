package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import com.example.salesmanagement.shared.監査操作;
import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * どの操作を記録するかの設定。ログインの失敗と権限の変更は、設定で外せない。
 */
@MustSee(topic = MustSee.題材.監査, description = "記録を外せる操作と、外せない操作。ログインの失敗と権限の変更は必ず残す。")
@ValueObject
public record 監査対象の設定(Set<監査操作> 記録しない操作) {

    private static final Set<監査操作> 必ず記録する操作 = Set.of(監査操作.ログイン失敗, 監査操作.権限変更);

    public 監査対象の設定 {
        記録しない操作 = Set.copyOf(記録しない操作);
    }

    public boolean 記録するか(監査操作 操作) {
        return 必ず記録する操作.contains(操作) || !記録しない操作.contains(操作);
    }
}
