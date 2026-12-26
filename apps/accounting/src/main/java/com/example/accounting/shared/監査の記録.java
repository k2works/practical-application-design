package com.example.accounting.shared;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査の記録。
 * 誰が、何に、どの操作をしたか。マスタの変更では、変更の前後も持つ。
 */
@ValueObject
public record 監査の記録(操作者 操作者, 監査操作 操作, 監査の対象 対象, Optional<変更の前後> 変更) {

    public static 監査の記録 操作だけ(操作者 操作者, 監査操作 操作, 監査の対象 対象) {
        return new 監査の記録(操作者, 操作, 対象, Optional.empty());
    }

    public static 監査の記録 変更を含む(操作者 操作者, 監査操作 操作, 監査の対象 対象, 変更の前後 変更) {
        return new 監査の記録(操作者, 操作, 対象, Optional.of(変更));
    }
}
