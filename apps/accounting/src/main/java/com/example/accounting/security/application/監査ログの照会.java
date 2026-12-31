package com.example.accounting.security.application;

import com.example.accounting.security.domain.監査の一件;
import com.example.accounting.security.domain.監査の一覧;
import com.example.accounting.security.domain.監査の検索条件;
import com.example.accounting.security.domain.監査の記録の台帳;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 監査ログの照会（US-27）。
 * 開いたことと持ち出したことも、監査ログに残す。残せなければ、見せない。
 */
@Service
@Transactional
public class 監査ログの照会 {

    public static final int 一ページの件数 = 50;

    private static final String 対象の種類 = "監査ログ";

    private final 監査の記録の台帳 台帳;
    private final 監査ログ 監査;

    public 監査ログの照会(監査の記録の台帳 台帳, 監査ログ 監査) {
        this.台帳 = 台帳;
        this.監査 = 監査;
    }

    /** 検索の 1 ページ分と、条件に合う全体の件数。 */
    public record 検索の結果(監査の一覧 一覧, int 件数) {
    }

    public 検索の結果 探す(監査の検索条件 条件, int ページ, 操作者 操作者) {
        残す(操作者, 監査操作.照会, "一覧", Optional.of(条件.指定の表記()));
        return new 検索の結果(台帳.探す(条件, (ページ - 1) * 一ページの件数, 一ページの件数), 台帳.数える(条件));
    }

    public Optional<監査の一件> 一件を見る(int 番号, 操作者 操作者) {
        Optional<監査の一件> 一件 = 台帳.番号で探す(番号);
        一件.ifPresent(_ -> 残す(操作者, 監査操作.照会, String.valueOf(番号), Optional.empty()));
        return 一件;
    }

    public 監査の一覧 出力する(監査の検索条件 条件, 操作者 操作者) {
        監査の一覧 一覧 = 台帳.すべて探す(条件);
        残す(操作者, 監査操作.出力, "一覧", Optional.of(条件.指定の表記()));
        return 一覧;
    }

    private void 残す(操作者 操作者, 監査操作 操作, String キー, Optional<String> 指定) {
        監査.残す(監査の記録.操作だけ(操作者, 操作,
                new 監査の対象(対象の種類, キー, 指定.filter(値 -> !値.isEmpty()))));
    }
}
