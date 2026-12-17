package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.案内の下書き;
import com.example.salesmanagement.proposal.domain.案内の下書きの概要の一覧;
import com.example.salesmanagement.proposal.domain.案内の件名;
import com.example.salesmanagement.proposal.domain.案内の本文;
import com.example.salesmanagement.proposal.domain.案内下書きリポジトリ;
import com.example.salesmanagement.proposal.domain.案内下書き番号;
import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.除外した顧客の一覧;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.顧客番号;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 案内の下書きを、保存し、再開し、破棄する（US-18 の一部）。持つのは条件・件名・本文・除外した顧客の番号だけで、
 * 氏名・住所・電話番号は持たない。監査には、下書きの番号と操作だけを残し、件名・本文・顧客は残さない。
 */
@Service
public class 案内の下書きの管理 {

    private static final String 見つからない = "下書きが見つかりません";

    private final 案内下書きリポジトリ 置き場;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 案内の下書きの管理(案内下書きリポジトリ 置き場, 監査の記録 監査, Clock 時計) {
        this.置き場 = 置き場;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    @Transactional
    public 案内下書き番号 新しく保存する(案内抽出条件 条件, String 件名, String 本文, List<顧客番号> 除外) {
        案内の下書き 下書き = 案内の下書き.新しく(条件, new 案内の件名(件名), new 案内の本文(本文), new 除外した顧客の一覧(除外));
        置き場.登録する(下書き, 今());
        記録する(監査操作.登録, 下書き.番号(), "案内の下書きを保存");
        return 下書き.番号();
    }

    /** 同じ下書きの件名・本文・除外を直す。条件は変えない。 */
    @Transactional
    public void 直して保存する(案内下書き番号 番号, String 件名, String 本文, List<顧客番号> 除外) {
        案内の下書き 直した = 開く(番号).直す(new 案内の件名(件名), new 案内の本文(本文), new 除外した顧客の一覧(除外));
        if (!置き場.更新する(直した, 今())) {
            throw new 業務ルール違反(見つからない);
        }
        記録する(監査操作.更新, 番号, "案内の下書きを直して保存");
    }

    public 案内の下書き 開く(案内下書き番号 番号) {
        return 置き場.探す(番号).orElseThrow(() -> new 業務ルール違反(見つからない));
    }

    public 案内の下書きの概要の一覧 一覧() {
        return 置き場.一覧();
    }

    @Transactional
    public void 破棄する(案内下書き番号 番号) {
        if (!置き場.破棄する(番号, 今())) {
            throw new 業務ルール違反(見つからない);
        }
        記録する(監査操作.取消, 番号, "案内の下書きを破棄");
    }

    private LocalDateTime 今() {
        return LocalDateTime.now(時計);
    }

    private void 記録する(監査操作 操作, 案内下書き番号 番号, String 備考) {
        監査.記録する(操作, new 記録の対象("案内下書き", 番号.値()), 備考);
    }
}
