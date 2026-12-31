package com.example.accounting.security.domain;

import com.example.accounting.shared.監査操作;
import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査ログの検索条件。
 * 指定のない項目では絞らない。対象は、表の名前か、番号の一部。
 */
@ValueObject
public record 監査の検索条件(Optional<LocalDate> 開始日, Optional<LocalDate> 終了日, Optional<String> ログインID,
        Optional<監査操作> 操作, Optional<String> 対象) {

    /** 持ち出しの記録に残す、指定した条件の並び。 */
    public String 指定の表記() {
        return Stream.of(開始日.map(値 -> "開始日=" + 値), 終了日.map(値 -> "終了日=" + 値),
                        ログインID.map(値 -> "利用者=" + 値), 操作.map(値 -> "操作=" + 値.name()), 対象.map(値 -> "対象=" + 値))
                .flatMap(Optional::stream).collect(Collectors.joining(" "));
    }
}
