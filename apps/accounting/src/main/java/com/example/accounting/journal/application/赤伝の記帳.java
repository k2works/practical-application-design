package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳訂正リポジトリ;
import com.example.accounting.journal.domain.新しい赤伝;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.操作者;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 赤伝の記帳。
 * 打ち消しの下書きを残し、続けて確定する。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 赤伝の記帳 {

    private final 仕訳訂正リポジトリ 訂正の記録先;
    private final 下書きリポジトリ 下書きの記録;
    private final 確定の記帳 記帳;

    public 赤伝の記帳(仕訳訂正リポジトリ 訂正の記録先, 下書きリポジトリ 下書きの記録, 確定の記帳 記帳) {
        this.訂正の記録先 = 訂正の記録先;
        this.下書きの記録 = 下書きの記録;
        this.記帳 = 記帳;
    }

    /** 確定の要求は利用者からは来ないので、ここで付ける。再送は、訂正の要求で見分ける。 */
    public 確定仕訳 記帳する(新しい赤伝 赤伝, 操作者 操作者) {
        仕訳ID 番号 = 訂正の記録先.赤伝の下書きを残す(赤伝, 操作者);
        下書き仕訳 下書き = 下書きの記録.確定前の下書き(番号).orElseThrow(仕訳の不在::new);
        return 記帳.記帳する(下書き, new 確定要求ID(UUID.randomUUID().toString()), 操作者);
    }
}
