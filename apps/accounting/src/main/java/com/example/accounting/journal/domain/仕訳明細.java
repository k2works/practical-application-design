package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.金額;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳明細。
 * 仕訳の 1 行。借方と貸方を 1 件ずつまで持つ。
 */
@ValueObject
public record 仕訳明細(行番号 番号, Optional<仕訳貸借明細> 借方, Optional<仕訳貸借明細> 貸方) {

    public 仕訳明細 {
        if (!側が正しい(借方, 貸借区分.借方) || !側が正しい(貸方, 貸借区分.貸方) || 借方.isEmpty() && 貸方.isEmpty()) {
            throw new 業務ルール違反("1 つの行には、借方と貸方を 1 件ずつ入力してください。");
        }
    }

    public static 仕訳明細 片側(行番号 番号, 仕訳貸借明細 明細) {
        Optional<仕訳貸借明細> 一件 = Optional.of(明細);
        return new 仕訳明細(番号,
                一件.filter(候補 -> 候補.側() == 貸借区分.借方), 一件.filter(候補 -> 候補.側() == 貸借区分.貸方));
    }

    public static 仕訳明細 両側(行番号 番号, 仕訳貸借明細 借方, 仕訳貸借明細 貸方) {
        return new 仕訳明細(番号, Optional.of(借方), Optional.of(貸方));
    }

    金額 金額の合計(貸借区分 側) {
        return 金額.合計(貸借明細().filter(明細 -> 明細.側() == 側).map(明細 -> 明細.金額().値()));
    }

    public Stream<仕訳貸借明細> 貸借明細() {
        return Stream.concat(借方.stream(), 貸方.stream());
    }

    private static boolean 側が正しい(Optional<仕訳貸借明細> 明細, 貸借区分 側) {
        return 明細.isEmpty() || 明細.get().側() == 側;
    }
}
