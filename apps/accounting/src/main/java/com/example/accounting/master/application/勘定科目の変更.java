package com.example.accounting.master.application;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.master.domain.科目の変更内容;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.変更の前後;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.util.Optional;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 勘定科目の変更と無効化（US-01・02）。
 */
@Service
public class 勘定科目の変更 {

    private final 勘定科目リポジトリ 科目の記録;
    private final 監査ログ 監査;

    public 勘定科目の変更(勘定科目リポジトリ 科目の記録, 監査ログ 監査) {
        this.科目の記録 = 科目の記録;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 版のある勘定科目 読む(勘定科目コード コード) {
        // 版を先に読む。間にほかの人が更新した場合に、古い版で競合になるようにする（上書きしない）。
        Optional<Integer> 版 = 科目の記録.版を読む(コード);
        return new 版のある勘定科目(探す(コード), 版.orElse(0));
    }

    @Transactional
    public void 変更する(勘定科目コード コード, 科目の変更内容 内容, int 版, 操作者 操作者) {
        残す(new 版のある勘定科目(探す(コード), 版), 監査操作.変更, 操作者,
                科目 -> 科目.変える(内容.名称(), 内容.費用の区分(), 内容.表示順()).取引先の要否(内容.取引先必須()));
    }

    @Transactional
    public void 無効にする(勘定科目コード コード, int 版, 操作者 操作者) {
        残す(new 版のある勘定科目(探す(コード), 版), 監査操作.無効化, 操作者, 勘定科目::無効にする);
    }

    @Transactional
    public void 有効に戻す(勘定科目コード コード, int 版, 操作者 操作者) {
        残す(new 版のある勘定科目(探す(コード), 版), 監査操作.変更, 操作者, 勘定科目::有効に戻す);
    }

    private 勘定科目 探す(勘定科目コード コード) {
        return 科目の記録.すべての科目().探す(コード)
                .orElseThrow(() -> new 業務ルール違反("科目 " + コード.値() + " は登録されていません。"));
    }

    private void 残す(版のある勘定科目 前, 監査操作 操作, 操作者 操作者, UnaryOperator<勘定科目> 変え方) {
        勘定科目 後 = 変え方.apply(前.科目());
        科目の記録.変更を残す(後, 前.版(), 操作者);
        監査.残す(監査の記録.変更を含む(操作者, 操作, new 監査の対象("勘定科目マスタ", 後.コード().値()),
                変更の前後.変えた(前.科目().記録の内容(), 後.記録の内容())));
    }
}
