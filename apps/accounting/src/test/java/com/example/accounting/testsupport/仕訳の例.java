package com.example.accounting.testsupport;

import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.内訳;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.摘要;
import com.example.accounting.journal.domain.行番号;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;

/** 仕訳の準備で作る科目を使った、仕訳の内容の例。 */
public final class 仕訳の例 {

    private 仕訳の例() {
    }

    /** 借方 売掛金、貸方 売上高・仮受消費税の、貸借が一致した仕訳。税抜の額は 10 円単位で渡す。 */
    public static 仕訳の内容 税込の売上(String 日付, long 税抜) {
        long 消費税 = 税抜 / 10;
        return 仕訳(日付, 行(1, 貸借区分.借方, "11410", 税抜 + 消費税, "99"),
                行(2, 貸借区分.貸方, "41110", 税抜, "10"), 行(3, 貸借区分.貸方, "21510", 消費税, "99"));
    }

    public static 仕訳の内容 仕訳(String 日付, 仕訳明細... 行) {
        return new 仕訳の内容(new 起票日(LocalDate.parse(日付)), new 摘要("見本の売上"), new 仕訳明細の集まり(List.of(行)));
    }

    public static 仕訳明細 行(int 番号, 貸借区分 側, String 科目, long 円, String 税区分) {
        return 仕訳明細.片側(new 行番号(番号), new 仕訳貸借明細(
                側, new 勘定科目コード(科目), new 仕訳金額(金額.円(円)), new 税区分コード(税区分)));
    }

    /** 片側だけの明細に、取引先と製品を付ける。 */
    public static 仕訳明細 内訳付き(仕訳明細 明細, 内訳 内訳) {
        仕訳貸借明細 元 = 明細.貸借明細().findFirst().orElseThrow();
        return 仕訳明細.片側(明細.番号(), new 仕訳貸借明細(元.側(), 元.科目(), 元.金額(), 元.税区分(), 内訳));
    }

    /** 空の文字列は、指定なしにする。 */
    public static 内訳 内訳(String 取引先, String 製品) {
        return new 内訳(Optional.of(取引先).filter(値 -> !値.isEmpty()).map(取引先コード::new),
                Optional.of(製品).filter(値 -> !値.isEmpty()).map(製品コード::new));
    }

    /** 明細が参照できるように、取引先 C-001・C-002 と製品 P-001・P-002 を足す。 */
    public static void 内訳のマスタを用意する(JdbcTemplate jdbc) {
        jdbc.update("INSERT INTO \"製品系列マスタ\" (\"製品系列コード\", \"製品系列名\", \"作成者\", \"更新者\")"
                + " VALUES ('F-01', '見本の系列', 'test', 'test')");
        List.of("P-001", "P-002").forEach(コード -> jdbc.update("INSERT INTO \"製品マスタ\""
                + " (\"製品コード\", \"製品名\", \"製品系列コード\", \"作成者\", \"更新者\")"
                + " VALUES (?, '見本の製品', 'F-01', 'test', 'test')", コード));
        List.of("C-001", "C-002").forEach(コード -> jdbc.update("INSERT INTO \"取引先マスタ\""
                + " (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\")"
                + " VALUES (?, '見本の取引先', 'その他', 'test', 'test')", コード));
    }
}
