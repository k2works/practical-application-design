package com.example.accounting.journal.domain;

import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 訂正の印。
 * 仕訳が訂正とどう関わるか。黒伝を訂正すると、黒伝と訂正済の両方が付く。
 */
@ValueObject
public record 訂正の印(boolean 赤伝, boolean 黒伝, boolean 訂正済) {

    public Stream<String> 名前() {
        return Stream.of(赤伝 ? "赤伝" : "", 黒伝 ? "黒伝" : "", 訂正済 ? "訂正済" : "").filter(名 -> !名.isEmpty());
    }
}
