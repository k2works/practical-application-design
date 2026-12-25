package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/** 仕訳のテストで使う見本と、乱数の生成器。 */
final class 仕訳の見本 {

    private static final List<String> 科目 = List.of("11410", "21510", "31110", "41110", "62100");

    private 仕訳の見本() {
    }

    static 仕訳の内容 仕訳(仕訳明細... 明細) {
        return new 仕訳の内容(new 起票日(LocalDate.of(2027, 4, 10)), new 摘要("見本"), new 仕訳明細の集まり(List.of(明細)));
    }

    static 仕訳明細 借方の行(int 行, long 円) {
        return 仕訳明細.片側(new 行番号(行), 貸借明細(貸借区分.借方, "11410", 円));
    }

    static 仕訳明細 貸方の行(int 行, long 円) {
        return 仕訳明細.片側(new 行番号(行), 貸借明細(貸借区分.貸方, "41110", 円));
    }

    static 仕訳貸借明細 貸借明細(貸借区分 側, String コード, long 円) {
        return new 仕訳貸借明細(側, new 勘定科目コード(コード), new 仕訳金額(金額.円(円)), new 税区分コード("99"));
    }

    /** 同じ合計を、借方と貸方でそれぞれ 1〜5 行に分ける。借方だけに「ずれ」を足す。 */
    static 仕訳の内容 乱数の仕訳(RandomGenerator 乱数, long ずれ) {
        long 合計 = 乱数.nextInt(10) == 0 ? 10 : 乱数.nextLong(10, 99_999_999_999_999L);
        List<仕訳明細> 明細 = new ArrayList<>();
        分ける(乱数, 合計 + ずれ).forEach(円 -> 明細.add(行(乱数, 明細.size() + 1, 貸借区分.借方, 円)));
        分ける(乱数, 合計).forEach(円 -> 明細.add(行(乱数, 明細.size() + 1, 貸借区分.貸方, 円)));
        return 仕訳(明細.toArray(仕訳明細[]::new));
    }

    private static 仕訳明細 行(RandomGenerator 乱数, int 番号, 貸借区分 側, long 円) {
        return 仕訳明細.片側(new 行番号(番号), 貸借明細(側, 科目.get(乱数.nextInt(科目.size())), 円));
    }

    private static List<Long> 分ける(RandomGenerator 乱数, long 合計) {
        int 行数 = 乱数.nextInt(1, 6);
        List<Long> 結果 = new ArrayList<>();
        long 残り = 合計;
        for (int 後の行 = 行数 - 1; 後の行 > 0; 後の行--) {
            long 円 = 乱数.nextLong(1, 残り - 後の行 + 1);
            結果.add(円);
            残り -= 円;
        }
        結果.add(残り);
        return 結果;
    }
}
