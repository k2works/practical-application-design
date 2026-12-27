package com.example.accounting.master.application;

import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先の変更内容;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.取引先リポジトリ;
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
 * 取引先の変更と無効化（US-05）。
 */
@Service
public class 取引先の変更 {

    private static final String 対象の表 = "取引先マスタ";
    private final 取引先リポジトリ 取引先の記録;
    private final 監査ログ 監査;

    public 取引先の変更(取引先リポジトリ 取引先の記録, 監査ログ 監査) {
        this.取引先の記録 = 取引先の記録;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 版のある取引先 読む(取引先コード コード) {
        // 版を先に読む。間にほかの人が更新した場合に、古い版で競合になるようにする（上書きしない）。
        Optional<Integer> 版 = 取引先の記録.版を読む(コード);
        return new 版のある取引先(探す(コード), 版.orElse(0));
    }

    @Transactional
    public void 変更する(取引先コード コード, 取引先の変更内容 内容, int 版, 操作者 操作者) {
        取引先 前 = 探す(コード);
        取引先 後 = 前.変える(内容.名称(), 内容.区分(), 内容.番号());
        取引先の記録.変更を残す(後, 版, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.変更,
                new 監査の対象(対象の表, コード.値()), 変更の前後.変えた(前.記録の内容(), 後.記録の内容())));
    }

    @Transactional
    public void 無効にする(取引先コード コード, int 版, 操作者 操作者) {
        取引先 前 = 探す(コード);
        取引先 後 = 前.無効にする();
        取引先の記録.変更を残す(後, 版, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.無効化,
                new 監査の対象(対象の表, コード.値()), 変更の前後.変えた(前.記録の内容(), 後.記録の内容())));
    }

    @Transactional
    public void 有効に戻す(取引先コード コード, int 版, 操作者 操作者) {
        取引先 前 = 探す(コード);
        取引先 後 = 前.有効に戻す();
        取引先の記録.変更を残す(後, 版, 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 監査操作.変更,
                new 監査の対象(対象の表, コード.値()), 変更の前後.変えた(前.記録の内容(), 後.記録の内容())));
    }

    private 取引先 探す(取引先コード コード) {
        return 取引先の記録.すべての取引先().探す(コード)
                .orElseThrow(() -> new 業務ルール違反("取引先 " + コード.値() + " は登録されていません。"));
    }
}
