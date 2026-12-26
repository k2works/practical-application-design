package com.example.accounting.shared;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査の記録。
 * 誰が、何に、どの操作をしたか。マスタの変更では、変更の前後も持つ。
 */
@ValueObject
public record 監査の記録(操作者 操作者, 監査操作 操作, Optional<監査の対象> 対象, Optional<変更の前後> 変更,
                    監査の結果 結果) {

    public static 監査の記録 操作だけ(操作者 操作者, 監査操作 操作, 監査の対象 対象) {
        return new 監査の記録(操作者, 操作, Optional.of(対象), Optional.empty(), 監査の結果.成功());
    }

    public static 監査の記録 変更を含む(操作者 操作者, 監査操作 操作, 監査の対象 対象, 変更の前後 変更) {
        return new 監査の記録(操作者, 操作, Optional.of(対象), Optional.of(変更), 監査の結果.成功());
    }

    /** ログインのように、対象の記録がない操作。 */
    public static 監査の記録 対象なし(操作者 操作者, 監査操作 操作, 監査の結果 結果) {
        return new 監査の記録(操作者, 操作, Optional.empty(), Optional.empty(), 結果);
    }
}
