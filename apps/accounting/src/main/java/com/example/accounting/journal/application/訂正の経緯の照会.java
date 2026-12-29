package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.期首残高リポジトリ;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳番号;
import com.example.accounting.journal.domain.仕訳訂正;
import com.example.accounting.journal.domain.仕訳訂正リポジトリ;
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

    private final 期首残高リポジトリ 期首の記録;

    public 訂正の経緯の照会(仕訳訂正リポジトリ 訂正の記録先, 確定仕訳リポジトリ 確定の記録先,
            期首残高リポジトリ 期首の記録) {
        this.期首の記録 = 期首の記録;
        this.訂正の記録先 = 訂正の記録先;
        this.確定の記録先 = 確定の記録先;
    }

    @Transactional(readOnly = true)
    public 訂正の経緯 見る(仕訳ID 番号) {
        return new 訂正の経緯(訂正の記録先.作った訂正を探す(番号).map(this::説明にする),
                訂正の記録先.元で探す(番号).map(this::説明にする), 訂正の記録先.赤伝である(番号) || 期首の記録.期首残高である(番号));
    }

    private 訂正の説明 説明にする(仕訳訂正 訂正) {
        return new 訂正の説明(訂正, 番号を読む(訂正.元()), 番号を読む(訂正.赤伝()), 訂正.黒伝().map(this::番号を読む));
    }

    private 仕訳番号 番号を読む(仕訳ID 番号) {
        return 確定の記録先.確定した仕訳(番号).orElseThrow(仕訳の不在::new).通し番号();
    }
}
