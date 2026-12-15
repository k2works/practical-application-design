package com.example.salesmanagement.shared.annotation.livingdocument;

import java.nio.file.Path;
import java.util.List;

/** マップの 1 か所。区画は、地図で置く場所。根拠は、理由を記した ADR の番号。 */
record 見どころ(String 名前, String 説明, String 区画, Path ファイル, int 行, List<String> 根拠) implements 場所 {

    見どころ {
        根拠 = List.copyOf(根拠);
    }
}
