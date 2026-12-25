package com.example.accounting.steps;

import java.util.List;

/** シナリオに名前で出てくる勘定科目。コードは UI 設計 6.1 の例にそろえる。 */
record 見本の科目(String 名称, String コード, String 区分, String 税区分) {

    private static final List<見本の科目> 一覧 = List.of(
            new 見本の科目("売掛金", "11410", "資産", "99"),
            new 見本の科目("売上高", "41110", "収益", "10"),
            new 見本の科目("仮受消費税", "21510", "負債", "99"));

    static 見本の科目 名前で選ぶ(String 名前) {
        return 一覧.stream()
                .filter(科目 -> 科目.名称().equals(名前))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("見本に無い科目です: " + 名前));
    }
}
