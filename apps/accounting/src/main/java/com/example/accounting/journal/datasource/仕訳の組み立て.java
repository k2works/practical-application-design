package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳区分;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.摘要;
import com.example.accounting.journal.domain.行番号;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.master.domain.貸借区分;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 仕訳の組み立て。
 * DB の行を、仕訳の内容に戻す。
 */
final class 仕訳の組み立て {

    private 仕訳の組み立て() {
    }

    static 仕訳の内容 内容にする(仕訳の行 行, List<貸借明細の行> 貸借明細) {
        List<仕訳明細> 明細 = 貸借明細.stream()
                .collect(Collectors.groupingBy(貸借明細の行::line, TreeMap::new, Collectors.toList()))
                .values().stream().map(仕訳の組み立て::明細にする).toList();
        return new 仕訳の内容(new 起票日(行.entryDate()), new 摘要(行.description()), new 仕訳明細の集まり(明細),
                行.分類().区分() == 仕訳区分.決算整理);
    }

    private static 仕訳明細 明細にする(List<貸借明細の行> 同じ行) {
        行番号 番号 = 同じ行.getFirst().番号();
        return new 仕訳明細(番号, 側の明細(同じ行, 貸借区分.借方), 側の明細(同じ行, 貸借区分.貸方));
    }

    private static Optional<仕訳貸借明細> 側の明細(List<貸借明細の行> 同じ行, 貸借区分 側) {
        return 同じ行.stream().map(貸借明細の行::貸借明細にする).filter(明細 -> 明細.側() == 側).findFirst();
    }
}
