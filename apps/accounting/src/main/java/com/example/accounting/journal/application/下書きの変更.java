package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳の分類;
import com.example.accounting.journal.domain.仕訳の確定済み;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定仕訳リポジトリ;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.変更の前後;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.更新の競合;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 下書きの変更。
 * 下書きの修正と削除、入力の元にする仕訳の読み出し（US-08）。確定した仕訳は変えない。
 */
@Service
public class 下書きの変更 {

    private final 下書きリポジトリ 下書きの記録;
    private final 確定仕訳リポジトリ 確定の記録先;
    private final 仕訳内容の受け入れ 受け入れ;
    private final 監査ログ 監査;

    public 下書きの変更(下書きリポジトリ 下書きの記録, 確定仕訳リポジトリ 確定の記録先, 仕訳内容の受け入れ 受け入れ, 監査ログ 監査) {
        this.下書きの記録 = 下書きの記録;
        this.確定の記録先 = 確定の記録先;
        this.受け入れ = 受け入れ;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 版のある下書き 読む(仕訳ID 番号) {
        // 版を先に読む。間にほかの人が更新した場合に、古い版で競合になるようにする（上書きしない）。
        Optional<Integer> 版 = 下書きの記録.版を読む(番号);
        下書き仕訳 下書き = 探す(番号);
        return new 版のある下書き(下書き, 版.orElseThrow(仕訳の不在::new));
    }

    /** 複製の元は、下書きでも確定した仕訳でもよい。 */
    @Transactional(readOnly = true)
    public 仕訳の内容 複製元(仕訳ID 番号) {
        return 下書きの記録.確定前の下書き(番号).map(下書き仕訳::内容)
                .or(() -> 確定の記録先.確定した仕訳(番号).map(下書きの変更::複製する内容))
                .orElseThrow(仕訳の不在::new);
    }

    /** 決算整理の仕訳の黒伝は、区分が訂正でも、決算整理として複製する。 */
    private static 仕訳の内容 複製する内容(確定仕訳 仕訳) {
        return 仕訳.分類().決算仕訳() ? 仕訳.内容().決算整理にする() : 仕訳.内容();
    }

    /** 同じ内容の送り直しは、版が古くても、変えずに今の下書きを返す。 */
    @Transactional
    public 版のある下書き 直す(仕訳ID 番号, int 版, 仕訳の内容 内容, 操作者 操作者) {
        下書きの記録.押さえる(番号);
        下書き仕訳 前 = 探す(番号);
        if (今の版(番号) != 版 && 前.内容().equals(内容)) {
            return new 版のある下書き(前, 今の版(番号));
        }
        版を確かめる(番号, 版);
        会計期間ID 期間 = 受け入れ.受け入れる(内容);
        下書き仕訳 後 = new 下書き仕訳(番号, 期間, 内容, 前.入力者(), 仕訳の分類.入力した仕訳(内容));
        下書きの記録.書き換える(後, 操作者);
        残す(番号, 監査操作.変更, 操作者, 変更の前後.変えた(前.内容().記録の内容(), 内容.記録の内容()));
        return new 版のある下書き(後, 今の版(番号));
    }

    @Transactional
    public void 削除する(仕訳ID 番号, int 版, 操作者 操作者) {
        下書きの記録.押さえる(番号);
        下書き仕訳 前 = 探す(番号);
        版を確かめる(番号, 版);
        下書きの記録.削除する(番号);
        残す(番号, 監査操作.削除, 操作者, 変更の前後.削除した(前.内容().記録の内容()));
    }

    private int 今の版(仕訳ID 番号) {
        return 下書きの記録.版を読む(番号).orElseThrow(仕訳の不在::new);
    }

    private void 版を確かめる(仕訳ID 番号, int 版) {
        if (今の版(番号) != 版) {
            throw new 更新の競合();
        }
    }

    private 下書き仕訳 探す(仕訳ID 番号) {
        return 下書きの記録.確定前の下書き(番号).orElseThrow(() -> 確定の記録先.確定した仕訳(番号)
                .<RuntimeException>map(仕訳 -> new 仕訳の確定済み(仕訳.通し番号()))
                .orElseGet(仕訳の不在::new));
    }

    private void 残す(仕訳ID 番号, 監査操作 操作, 操作者 操作者, 変更の前後 変更) {
        監査.残す(監査の記録.変更を含む(操作者, 操作, new 監査の対象("仕訳", String.valueOf(番号.値())), 変更));
    }
}
