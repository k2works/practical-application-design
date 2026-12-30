package com.example.accounting.journal.application;

import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳の分類;
import com.example.accounting.journal.domain.仕訳番号;
import com.example.accounting.journal.domain.仕訳訂正;
import com.example.accounting.journal.domain.仕訳訂正リポジトリ;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定仕訳リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 訂正の経緯の照会。
 * 元の仕訳、赤伝、黒伝の行き来に使う（US-12）。
 */
@Service
public class 訂正の経緯の照会 {

    private final 仕訳訂正リポジトリ 訂正の記録先;
    private final 確定仕訳リポジトリ 確定の記録先;

    private final 会計期間リポジトリ 期間の記録;

    public 訂正の経緯の照会(仕訳訂正リポジトリ 訂正の記録先, 確定仕訳リポジトリ 確定の記録先, 会計期間リポジトリ 期間の記録) {
        this.期間の記録 = 期間の記録;
        this.訂正の記録先 = 訂正の記録先;
        this.確定の記録先 = 確定の記録先;
    }

    @Transactional(readOnly = true)
    public 訂正の経緯 見る(仕訳ID 番号) {
        return new 訂正の経緯(訂正の記録先.作った訂正を探す(番号).map(this::説明にする),
                訂正の記録先.元で探す(番号).map(this::説明にする), 分類を読む(番号), 締め済の期間の仕訳(番号));
    }

    /** 期首残高は、複製すると通常の仕訳になり、残高に二重に入るので断る。 */
    @Transactional(readOnly = true)
    public void 複製できることを確かめる(仕訳ID 番号) {
        if (分類を読む(番号).期首残高である()) {
            throw new 業務ルール違反("期首残高の仕訳は複製できません。直すときは、締める前は期首残高の画面で登録し直し、締めた後は訂正してください。");
        }
    }

    private boolean 締め済の期間の仕訳(仕訳ID 番号) {
        return 確定の記録先.確定した仕訳(番号)
                .filter(仕訳 -> 期間の記録.すべての期間().締め終えた(仕訳.期間())).isPresent();
    }

    /** 下書きは、赤伝でも期首残高でもないので、通常の仕訳として扱う。 */
    private 仕訳の分類 分類を読む(仕訳ID 番号) {
        return 確定の記録先.確定した仕訳(番号).map(確定仕訳::分類).orElseGet(仕訳の分類::通常の仕訳);
    }

    private 訂正の説明 説明にする(仕訳訂正 訂正) {
        return new 訂正の説明(訂正, 番号を読む(訂正.元()), 番号を読む(訂正.赤伝()), 訂正.黒伝().map(this::番号を読む));
    }

    private 仕訳番号 番号を読む(仕訳ID 番号) {
        return 確定の記録先.確定した仕訳(番号).orElseThrow(仕訳の不在::new).通し番号();
    }
}
