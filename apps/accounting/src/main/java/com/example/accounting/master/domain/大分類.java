package com.example.accounting.master.domain;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 大分類。
 * 勘定科目コードの先頭の数字が表す。9 で始まるコードは、2 桁（91 特別利益、92 特別損失、93 法人税等）で決まる。
 */
@ValueObject
public enum 大分類 {
    資産(1, 取引要素区分.資産),
    負債(2, 取引要素区分.負債),
    純資産(3, 取引要素区分.純資産),
    収益(4, 取引要素区分.収益),
    原価(5, 取引要素区分.費用),
    販管費(6, 取引要素区分.費用),
    営業外収益(7, 取引要素区分.収益),
    営業外費用(8, 取引要素区分.費用),
    特別利益(91, 取引要素区分.収益),
    特別損失(92, 取引要素区分.費用),
    法人税等(93, 取引要素区分.費用);

    private final int 番号;
    private final 取引要素区分 要素;

    大分類(int 番号, 取引要素区分 要素) {
        this.番号 = 番号;
        this.要素 = 要素;
    }

    public static 大分類 コードから求める(勘定科目コード コード) {
        return Stream.of(values())
                .filter(分類 -> コード.値().startsWith(String.valueOf(分類.番号)))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反(
                        "9 で始まる科目は、91（特別利益）、92（特別損失）、93（法人税等）だけです。"));
    }

    /** コードの先頭の数字。1〜8 は 1 桁、9 は 2 桁。 */
    public String 先頭の数字() {
        return String.valueOf(番号);
    }

    public 取引要素区分 取引要素() {
        return 要素;
    }

    public 勘定科目コード 見出しのコード() {
        return new 勘定科目コード((番号 + "0000").substring(0, 5));
    }
}
