package com.example.accounting.master.application;

import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.税区分リポジトリ;
import com.example.accounting.master.domain.製品;
import com.example.accounting.master.domain.製品の変更内容;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.master.domain.製品リポジトリ;
import com.example.accounting.master.domain.製品系列コード;
import com.example.accounting.shared.変更の前後;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 製品の変更と無効化（US-04）。
 */
@Service
public class 製品の変更 {

    private static final String 対象の表 = "製品マスタ";
    private final 製品リポジトリ 製品の記録;
    private final 税区分リポジトリ 税区分の記録;
    private final 監査ログ 監査;
    private final 製品系列の決定 系列の決定;

    public 製品の変更(製品リポジトリ 製品の記録, 税区分リポジトリ 税区分の記録, 監査ログ 監査) {
        this.製品の記録 = 製品の記録;
        this.税区分の記録 = 税区分の記録;
        this.監査 = 監査;
        this.系列の決定 = new 製品系列の決定(製品の記録, 監査);
    }

    @Transactional(readOnly = true)
    public 版のある製品 読む(製品コード コード) {
        // 版を先に読む。間にほかの人が更新した場合に、古い版で競合になるようにする（上書きしない）。
        Optional<Integer> 版 = 製品の記録.版を読む(コード);
        return new 版のある製品(探す(コード), 版.orElse(0));
    }

    /** 版が違えば、追加した系列も取り消す。 */
    @Transactional
    public void 変更する(製品コード コード, 製品の変更内容 内容, int 版, 操作者 操作者) {
        製品 前 = 探す(コード);
        前.変えられることを確かめる();
        内容.既定の税区分().filter(区分 -> !前.既定の税区分().equals(Optional.of(区分)))
                .ifPresent(this::使える税区分か確かめる);
        製品系列コード 系列 = 系列の決定.決める(内容.系列(), 操作者);
        製品 後 = 前.変える(内容.名称(), 系列, 内容.既定の税区分());
        製品の記録.変更を残す(後, 版, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.変更,
                new 監査の対象(対象の表, コード.値()), 変更の前後.変えた(前.記録の内容(), 後.記録の内容())));
    }

    @Transactional
    public void 無効にする(製品コード コード, int 版, 操作者 操作者) {
        製品 前 = 探す(コード);
        製品 後 = 前.無効にする();
        製品の記録.変更を残す(後, 版, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.無効化,
                new 監査の対象(対象の表, コード.値()), 変更の前後.変えた(前.記録の内容(), 後.記録の内容())));
    }

    @Transactional
    public void 有効に戻す(製品コード コード, int 版, 操作者 操作者) {
        製品 前 = 探す(コード);
        製品 後 = 前.有効に戻す();
        製品の記録.変更を残す(後, 版, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.変更,
                new 監査の対象(対象の表, コード.値()), 変更の前後.変えた(前.記録の内容(), 後.記録の内容())));
    }

    private 製品 探す(製品コード コード) {
        return 製品の記録.すべての製品().探す(コード)
                .orElseThrow(() -> new 業務ルール違反("製品 " + コード.値() + " は登録されていません。"));
    }

    private void 使える税区分か確かめる(税区分コード コード) {
        if (!税区分の記録.有効な税区分().含む(コード)) {
            throw new 業務ルール違反("税区分を選んでください。");
        }
    }
}
