package com.example.accounting.steps;

import java.time.LocalDate;
import java.util.List;

/** シナリオの 1 件の仕訳。端末に渡す入力の内容。 */
record 仕訳の入力(LocalDate 起票日, List<行> 行の一覧) {

    仕訳の入力 {
        行の一覧 = List.copyOf(行の一覧);
    }

    /** 画面の 1 行。借方か貸方の片側。 */
    record 行(String 貸借, 見本の科目 科目, int 金額, String 取引先, String 製品) {

        行(String 貸借, 見本の科目 科目, int 金額) {
            this(貸借, 科目, 金額, "", "");
        }
    }
}
