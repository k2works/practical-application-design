package com.example.accounting.journal.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳の分類。
 * 仕訳区分と、決算の仕訳か、赤伝かの区別。決算の仕訳かと赤伝かは、区分だけでは決まらない（訂正は元の仕訳を引き継ぐ）。
 */
@ValueObject
public record 仕訳の分類(仕訳区分 区分, boolean 決算仕訳, boolean 赤伝) {

    public static 仕訳の分類 通常の仕訳() {
        return new 仕訳の分類(仕訳区分.通常, false, false);
    }

    /** 利用者が入力した下書きの分類。 */
    public static 仕訳の分類 入力した仕訳(仕訳の内容 内容) {
        return 内容.決算整理() ? new 仕訳の分類(仕訳区分.決算整理, true, false) : 通常の仕訳();
    }

    /** 下書きを直した後の分類。取り込んだ下書きは、決算整理にしないかぎり「取込」のままにする。 */
    public 仕訳の分類 直した後(仕訳の内容 内容) {
        return 区分 == 仕訳区分.取込 && !内容.決算整理() ? this : 入力した仕訳(内容);
    }

    public boolean 期首残高である() {
        return 区分 == 仕訳区分.期首残高;
    }

    /**
     * 確定した仕訳を訂正できないときは、その理由。赤伝と訂正済の仕訳は訂正できない。
     * 期首残高は、その期間を締めるまでは登録し直し、締めた後は訂正で直す（データモデル 5.5.4）。
     */
    public Optional<String> 訂正を断る理由(boolean 訂正済, boolean 期間は締め済) {
        if (期首残高である() && !期間は締め済) {
            return Optional.of("期首残高の仕訳は訂正できません。最初の月を締めるまでは、期首残高の画面で登録し直してください。");
        }
        if (赤伝) {
            return Optional.of("赤伝は訂正できません。");
        }
        return 訂正済 ? Optional.of("この仕訳は訂正済みです。") : Optional.empty();
    }
}
