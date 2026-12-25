package com.example.accounting.security.domain;

import java.util.List;
import java.util.function.Consumer;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ログインIDの一覧。
 */
@ValueObject
public record ログインIDの一覧(List<ログインID> 値) {

    public ログインIDの一覧 {
        値 = List.copyOf(値);
    }

    public boolean 空である() {
        return 値.isEmpty();
    }

    public void それぞれに行う(Consumer<ログインID> 処理) {
        値.forEach(処理);
    }
}
