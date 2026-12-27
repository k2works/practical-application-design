package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳の確定済み;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定仕訳リポジトリ;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.更新の競合;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 仕訳の確定。
 * 仕訳番号、仕訳の状態、残高を、1 つのトランザクションで変える。
 *
 * <p>行は、仕訳、会計期間、採番、残高の順に押さえる。どの確定も同じ順なので、待ち合いにならない。
 */
@Service
public class 仕訳の確定 {

    private final 下書きリポジトリ 下書きの記録;
    private final 確定仕訳リポジトリ 確定の記録先;
    private final 確定の検査 検査;
    private final 確定の記帳 記帳;

    public 仕訳の確定(下書きリポジトリ 下書きの記録, 確定仕訳リポジトリ 確定の記録先, 確定の検査 検査, 確定の記帳 記帳) {
        this.下書きの記録 = 下書きの記録;
        this.確定の記録先 = 確定の記録先;
        this.検査 = 検査;
        this.記帳 = 記帳;
    }

    /**
     * 仕訳の状態は、期間を押さえた後に読む。同時に届いた同じ確定は、先の確定の結果を返す。
     * 版は、利用者が確かめた下書きの版。確定できた要求の再送では見ない。
     */
    @Transactional
    public 確定仕訳 確定する(仕訳ID 番号, int 版, 確定要求ID 要求, 操作者 操作者) {
        // 下書きの修正と同時に届いても、残高と明細がずれないように、先に仕訳を押さえる。
        下書きの記録.押さえる(番号);
        起票日 日付 = 確定の記録先.仕訳の日付(番号).orElseThrow(仕訳の不在::new);
        Optional<会計期間> 期間 = 検査.期間を押さえる(日付);
        Optional<確定仕訳> 確定済み = 確定の記録先.確定した仕訳(番号);
        if (確定済み.isPresent()) {
            return 再送に答える(確定済み.get(), 要求);
        }
        下書き仕訳 下書き = 下書きの記録.確定前の下書き(番号).orElseThrow(仕訳の不在::new);
        確かめた版と比べる(番号, 版);
        検査.確かめる(下書き.内容(), 期間);
        return 記帳.記帳する(下書き, 要求, 操作者);
    }

    @Transactional(readOnly = true)
    public Optional<確定仕訳> 確定した仕訳(仕訳ID 番号) {
        return 確定の記録先.確定した仕訳(番号);
    }

    /** 仕訳の行は押さえてあるので、ここで読んだ版は確定まで変わらない。 */
    private void 確かめた版と比べる(仕訳ID 番号, int 版) {
        if (下書きの記録.版を読む(番号).orElseThrow(仕訳の不在::new) != 版) {
            throw new 更新の競合("ほかの人が直しました。開き直して確かめてください。");
        }
    }

    private static 確定仕訳 再送に答える(確定仕訳 確定済み, 確定要求ID 要求) {
        if (!確定済み.この要求で確定した(要求)) {
            throw new 仕訳の確定済み(確定済み.通し番号());
        }
        return 確定済み;
    }
}
