package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定仕訳リポジトリ;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 仕訳の詳細の照会。
 * 下書きと確定した仕訳の 1 件を見る（US-12）。
 */
@Service
public class 仕訳の詳細の照会 {

    private final 下書きリポジトリ 下書きの記録;
    private final 確定仕訳リポジトリ 確定の記録先;

    public 仕訳の詳細の照会(下書きリポジトリ 下書きの記録, 確定仕訳リポジトリ 確定の記録先) {
        this.下書きの記録 = 下書きの記録;
        this.確定の記録先 = 確定の記録先;
    }

    @Transactional(readOnly = true)
    public 仕訳の詳細 見る(仕訳ID 番号) {
        return 下書きの記録.確定前の下書き(番号)
                .map(下書き -> new 仕訳の詳細(番号, 下書き.内容(), 下書き.入力者(), Optional.empty()))
                .orElseGet(() -> 確定した詳細(番号));
    }

    private 仕訳の詳細 確定した詳細(仕訳ID 番号) {
        確定仕訳 仕訳 = 確定の記録先.確定した仕訳(番号).orElseThrow(仕訳の不在::new);
        return new 仕訳の詳細(番号, 仕訳.内容(), 確定の記録先.入力者(番号).orElseThrow(仕訳の不在::new), Optional.of(仕訳));
    }
}
