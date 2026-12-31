package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.取込の記録;
import com.example.accounting.journal.domain.取込の記録一覧;
import com.example.accounting.journal.domain.取込リポジトリ;
import com.example.accounting.journal.domain.取込番号;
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
 * 取り込みの管理（US-13）。
 * 取り込みの一覧と、確定前の取り消し。
 */
@Service
public class 取込の管理 {

    private final 取込リポジトリ 取込の記録先;
    private final 監査ログ 監査;

    public 取込の管理(取込リポジトリ 取込の記録先, 監査ログ 監査) {
        this.取込の記録先 = 取込の記録先;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 取込の記録一覧 一覧() {
        return 取込の記録先.一覧();
    }

    @Transactional
    public void 取り消す(取込番号 番号, 操作者 操作者) {
        取込の記録 記録 = 取込の記録先.取込を押さえる(番号)
                .orElseThrow(() -> new 業務ルール違反("取り込みの記録がありません。"));
        記録.取り消しを確かめる();
        取込の記録先.取り消しを残す(番号, 操作者);
        監査.残す(監査の記録.操作だけ(操作者, 監査操作.取込取消, new 監査の対象("取込データ", 番号.値(),
                Optional.of("%s %d 件".formatted(記録.ファイル名(), 記録.件数())))));
    }
}
