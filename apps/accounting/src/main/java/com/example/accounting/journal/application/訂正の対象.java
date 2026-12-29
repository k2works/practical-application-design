package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求の内容違い;
import com.example.accounting.journal.domain.期首残高リポジトリ;
import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳訂正;
import com.example.accounting.journal.domain.仕訳訂正リポジトリ;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定仕訳リポジトリ;
import com.example.accounting.journal.domain.訂正要求の重複;
import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 訂正の対象。
 * 訂正しようとする仕訳を押さえ、訂正できるかを確かめる。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 訂正の対象 {

    private final 下書きリポジトリ 下書きの記録;
    private final 確定仕訳リポジトリ 確定の記録先;
    private final 仕訳訂正リポジトリ 訂正の記録先;

    private final 期首残高リポジトリ 期首の記録;

    public 訂正の対象(下書きリポジトリ 下書きの記録, 確定仕訳リポジトリ 確定の記録先, 仕訳訂正リポジトリ 訂正の記録先,
            期首残高リポジトリ 期首の記録) {
        this.期首の記録 = 期首の記録;
        this.下書きの記録 = 下書きの記録;
        this.確定の記録先 = 確定の記録先;
        this.訂正の記録先 = 訂正の記録先;
    }

    /** 同じ仕訳の訂正が同時に届いても、1 件ずつ進める。 */
    public void 押さえる(仕訳ID 元) {
        下書きの記録.押さえる(元);
    }

    /**
     * 同じ要求の再送なら、記録した訂正を返す。
     *
     * @throws 訂正要求の重複 同じ要求で、ほかの仕訳を訂正していたとき
     * @throws 保存要求の内容違い 同じ要求で、日付、理由、黒伝の内容が記録と違うとき
     */
    public Optional<仕訳訂正> 再送(訂正の指示 指示) {
        Optional<仕訳訂正> 記録済み = 訂正の記録先.要求で探す(指示.要求());
        if (記録済み.filter(訂正 -> !訂正.元().equals(指示.元())).isPresent()) {
            throw new 訂正要求の重複();
        }
        if (記録済み.filter(訂正 -> !同じ内容(訂正, 指示)).isPresent()) {
            throw new 保存要求の内容違い("この仕訳は、別の内容ですでに訂正されています。仕訳の詳細を開き直して確かめてください。");
        }
        return 記録済み;
    }

    private boolean 同じ内容(仕訳訂正 訂正, 訂正の指示 指示) {
        return 訂正.記録().理由().equals(指示.理由())
                && 内容(訂正.赤伝()).日付().equals(指示.日付().起票日())
                && 訂正.黒伝().map(this::内容).equals(指示.黒伝());
    }

    private 仕訳の内容 内容(仕訳ID 番号) {
        return 確定の記録先.確定した仕訳(番号).orElseThrow(仕訳の不在::new).内容();
    }

    public 確定仕訳 訂正できる仕訳(仕訳ID 元) {
        確定仕訳 仕訳 = 確定の記録先.確定した仕訳(元).orElseThrow(() -> 確定していない(元));
        if (期首の記録.期首残高である(元)) {
            throw new 業務ルール違反("期首残高の仕訳は訂正できません。");
        }
        if (訂正の記録先.赤伝である(元)) {
            throw new 業務ルール違反("赤伝は訂正できません。");
        }
        if (訂正の記録先.元で探す(元).isPresent()) {
            throw new 業務ルール違反("この仕訳は訂正済みです。");
        }
        return 仕訳;
    }

    private 業務ルール違反 確定していない(仕訳ID 元) {
        return 下書きの記録.確定前の下書き(元).isPresent()
                ? new 業務ルール違反("下書きは訂正せず、直してください。")
                : new 仕訳の不在();
    }
}
