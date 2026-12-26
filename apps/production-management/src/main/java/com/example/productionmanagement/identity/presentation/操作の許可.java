package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.役割の集まり;
import com.example.productionmanagement.identity.domain.操作;
import java.util.stream.Stream;

/** 画面が、メニューとリンクを出すかを決めるために使う。 */
public record 操作の許可(役割の集まり 役割) {

    /** 名前の誤りは、画面を開いたときに分かるように、例外にする。 */
    public boolean can(String 名前) {
        return 役割.できる(操作.valueOf(名前));
    }

    public boolean isEmpty() {
        return Stream.of(操作.values()).noneMatch(役割::できる);
    }
}
