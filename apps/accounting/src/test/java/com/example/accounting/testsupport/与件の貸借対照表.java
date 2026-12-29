package com.example.accounting.testsupport;

import static com.example.accounting.testsupport.仕訳の例.内訳付き;
import static com.example.accounting.testsupport.仕訳の例.行;

import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.貸借区分;
import java.util.ArrayList;
import java.util.List;

/** 与件の令和 4 年度末の貸借対照表。単位は千円で、売掛金と買掛金の取引先の分け方は見本。 */
public final class 与件の貸借対照表 {

    public record 科目(String コード, String 名称, long 千円, 取引要素区分 区分) {

        public 貸借区分 側() {
            return 区分 == 取引要素区分.資産 ? 貸借区分.借方 : 貸借区分.貸方;
        }

        public long 円() {
            return 千円 * 1_000;
        }

        private boolean 取引先別() {
            return "11410".equals(コード) || "21110".equals(コード);
        }
    }

    private static final long 二社目の額 = 1_000_000;

    private static final List<科目> 一覧 = List.of(
            資産("11100", "現金及び預金", 1_133_270), 資産("11410", "売掛金", 864_915),
            資産("11500", "製品・原材料等", 740_810), 資産("11900", "その他の流動資産", 38_550),
            資産("12100", "建物・工具等", 63_256), 資産("12200", "無形固定資産", 34_683),
            資産("12300", "投資その他の資産", 99_415),
            負債("21110", "買掛金", 197_162), 負債("21120", "短期借入金", 70_000), 負債("21210", "未払金", 104_341),
            負債("21220", "未払法人税等", 184_887), 負債("21900", "その他の流動負債", 84_123),
            負債("22100", "長期借入金", 24_360), 負債("22200", "リース債務", 2_793),
            new 科目("31110", "資本金", 100_000, 取引要素区分.純資産),
            new 科目("31510", "繰越利益剰余金", 2_207_233, 取引要素区分.純資産));

    private 与件の貸借対照表() {
    }

    public static List<科目> 科目の一覧() {
        return 一覧;
    }

    public static 仕訳明細の集まり 明細() {
        List<仕訳明細> 行の一覧 = new ArrayList<>();
        for (科目 一件 : 一覧) {
            if (一件.取引先別()) {
                行の一覧.add(取引先の行(行の一覧.size() + 1, 一件, 一件.円() - 二社目の額, "C-001"));
                行の一覧.add(取引先の行(行の一覧.size() + 1, 一件, 二社目の額, "C-002"));
            } else {
                行の一覧.add(行(行の一覧.size() + 1, 一件.側(), 一件.コード(), 一件.円(), "99"));
            }
        }
        return new 仕訳明細の集まり(行の一覧);
    }

    private static 仕訳明細 取引先の行(int 番号, 科目 一件, long 円, String 取引先) {
        return 内訳付き(行(番号, 一件.側(), 一件.コード(), 円, "99"), 仕訳の例.内訳(取引先, ""));
    }

    private static 科目 資産(String コード, String 名称, long 千円) {
        return new 科目(コード, 名称, 千円, 取引要素区分.資産);
    }

    private static 科目 負債(String コード, String 名称, long 千円) {
        return new 科目(コード, 名称, 千円, 取引要素区分.負債);
    }
}
