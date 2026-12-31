package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.取引先の一覧;
import com.example.accounting.master.domain.製品の一覧;
import com.example.accounting.master.domain.税区分の一覧;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Service;

/**
 * 明細の科目の確認。
 * 明細の科目と税区分が、仕訳に使えるものかを確かめる。
 */
@Service
public final class 明細の科目の確認 {

    private final 勘定科目の一覧 科目;
    private final 税区分の一覧 税区分;

    private final 明細の内訳の確認 内訳の確認;

    public 明細の科目の確認(勘定科目の一覧 科目, 税区分の一覧 税区分, 取引先の一覧 取引先, 製品の一覧 製品) {
        this.内訳の確認 = new 明細の内訳の確認(取引先, 製品);
        this.科目 = 科目;
        this.税区分 = 税区分;
    }

    public void 確かめる(仕訳の内容 内容) {
        内容.明細().値().forEach(行 -> 行.貸借明細().forEach(明細 -> 確かめる(行.番号(), 明細)));
    }

    /** 1 件の明細が使えない理由。使えれば空。行の番号は、呼び出し元が添える。 */
    public Optional<String> 誤りを調べる(仕訳貸借明細 明細) {
        try {
            確かめる(new 行番号(1), 明細);
            return Optional.empty();
        } catch (明細の誤り e) {
            return Optional.of(e.理由());
        }
    }

    private void 確かめる(行番号 番号, 仕訳貸借明細 明細) {
        String コード = 明細.科目().値();
        勘定科目 使う科目 = 科目.探す(明細.科目())
                .orElseThrow(() -> new 明細の誤り(番号, "科目 " + コード + " は登録されていません。"));
        if (!使う科目.有効()) {
            throw new 明細の誤り(番号,
                    "科目 %s（%s）は無効にされているので、仕訳に使えません。".formatted(コード, 使う科目.名称().値()));
        }
        if (!使う科目.仕訳に使える()) {
            throw new 明細の誤り(番号,
                    "科目 %s（%s）は見出しなので、仕訳に使えません。".formatted(コード, 使う科目.名称().値()));
        }
        if (!税区分.含む(明細.税区分())) {
            throw new 明細の誤り(番号, "税区分 " + 明細.税区分().値() + " は登録されていません。");
        }
        内訳の確認.確かめる(番号, 使う科目, 明細.内訳());
    }
}
