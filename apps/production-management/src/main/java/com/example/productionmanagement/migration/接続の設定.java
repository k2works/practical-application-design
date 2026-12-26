package com.example.productionmanagement.migration;

import java.util.Map;
import java.util.Optional;

/** 環境変数で渡される接続の設定。足りないときは、値を出さずに名前だけを示す。 */
record 接続の設定(Map<String, String> 環境) {

    String 値(String 名前) {
        return Optional.ofNullable(環境.get(名前))
                .filter(値 -> !値.isBlank())
                .orElseThrow(() -> new IllegalArgumentException("環境変数 " + 名前 + " がありません"));
    }
}
