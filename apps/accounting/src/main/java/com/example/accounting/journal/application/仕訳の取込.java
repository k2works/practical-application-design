package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.取込の伝票;
import com.example.accounting.journal.domain.取込の検証;
import com.example.accounting.journal.domain.取込の検証結果;
import com.example.accounting.journal.domain.取込の誤り一覧;
import com.example.accounting.journal.domain.取込ファイル;
import com.example.accounting.journal.domain.取込種別;
import com.example.accounting.journal.domain.取込番号;
import com.example.accounting.journal.domain.新しい取込;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 仕訳の取込（US-13）。
 * CSV を確かめて、すべて正しいときだけ「取込」の区分の下書きを作る。
 */
@Service
public class 仕訳の取込 {

    private final 取込の下書きの記録 記録;
    private final 仕訳内容の受け入れ 受け入れ;
    private final 仕訳に使う科目の照会 科目;
    private final 監査ログ 監査;

    public 仕訳の取込(取込の下書きの記録 記録, 仕訳内容の受け入れ 受け入れ, 仕訳に使う科目の照会 科目, 監査ログ 監査) {
        this.記録 = 記録;
        this.受け入れ = 受け入れ;
        this.科目 = 科目;
        this.監査 = 監査;
    }

    /** 取り込む前に確かめる。何も残さない。 */
    @Transactional(readOnly = true)
    public 取込の検証結果 確かめる(取込種別 種別, String ファイル名, byte[] 内容) {
        return 検証する(取込ファイル.読む(ファイル名, 内容));
    }

    @Transactional
    public 取込の結果 取り込む(取込種別 種別, String ファイル名, byte[] 内容, 操作者 操作者) {
        取込ファイル ファイル = 取込ファイル.読む(ファイル名, 内容);
        取込の検証結果 結果 = 検証する(ファイル);
        if (!結果.取り込める()) {
            return new 取込の結果(Optional.empty(), 結果);
        }
        取込番号 番号 = 記録.取込を残す(new 新しい取込(種別, ファイル.名前(), ファイル.ハッシュ(),
                結果.伝票().件数(), 結果.伝票().合計金額()), 操作者);
        結果.伝票().値().forEach(伝票 -> 下書きにする(伝票, 番号, 操作者));
        監査.残す(監査の記録.操作だけ(操作者, 監査操作.取込, new 監査の対象("取込データ", 番号.値(),
                Optional.of("%s %s %d 件".formatted(種別.name(), ファイル.名前(), 結果.伝票().件数())))));
        return new 取込の結果(Optional.of(番号), 結果);
    }

    private void 下書きにする(取込の伝票 伝票, 取込番号 番号, 操作者 操作者) {
        記録.下書きを残す(伝票, 受け入れ.受け入れる(伝票.内容()), 番号, 操作者);
    }

    private 取込の検証結果 検証する(取込ファイル ファイル) {
        取込の検証結果 結果 = new 取込の検証(科目.今の科目で確認する(), 受け入れ::記帳する期間).検証する(ファイル);
        return 記録.取込済の番号(ファイル.ハッシュ())
                .map(番号 -> new 取込の検証結果(結果.伝票(),
                        取込の誤り一覧.一件(0, "同じ内容のファイルは取り込み済みです（%s）。".formatted(番号.値()))))
                .orElse(結果);
    }
}
