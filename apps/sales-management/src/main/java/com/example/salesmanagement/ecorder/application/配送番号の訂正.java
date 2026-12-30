package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC出荷;
import com.example.salesmanagement.ecorder.domain.EC出荷の一覧;
import com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.配送番号;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 出荷を記録した注文の配送番号を、取り違えたときに訂正する（G13）。出荷の記録は書き換えず、訂正を追記する（元の番号は残る）。
 * 同じ注文への操作は、注文の排他で直列にする。監査には注文番号だけを残し、配送番号（元・後とも）は書かない。
 */
@Service
public class 配送番号の訂正 {

    /** 画面に出す件数。古い出荷は出ないが、記録には残る。 */
    public static final int 出荷済の件数 = 20;

    private static final String 対象表 = "EC注文データ";

    private final EC注文リポジトリ 注文一覧;
    private final EC出荷リポジトリ 出荷一覧;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 配送番号の訂正(EC注文リポジトリ 注文一覧, EC出荷リポジトリ 出荷一覧, 監査の記録 監査, Clock 時計) {
        this.注文一覧 = 注文一覧;
        this.出荷一覧 = 出荷一覧;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    /** 出荷を記録した注文の直近の出荷を新しい順に（取り違えた番号を見つけて訂正できるように）。配送番号は、訂正があればいまの番号。顧客の情報は出さない。 */
    @Transactional(readOnly = true)
    public EC出荷の一覧 出荷済の配送番号() {
        return 出荷一覧.直近の出荷(出荷済の件数);
    }

    /** 注文番号か配送番号の一部で検索する（直近の件数より前の出荷も探せる）。空なら、直近の出荷。読み取りだけで、検索語は残さない。 */
    @Transactional(readOnly = true)
    public EC出荷の一覧 出荷済の配送番号(String 検索語) {
        String 語 = 検索語 == null ? "" : 検索語.strip();
        return 語.isEmpty() ? 出荷一覧.直近の出荷(出荷済の件数) : 出荷一覧.検索する(語, 出荷済の件数);
    }

    @Transactional
    public void 訂正する(EC注文番号 番号, 配送番号 訂正後) {
        注文一覧.押さえる(番号);
        EC出荷 出荷 = 出荷一覧.探す(番号)
                .orElseThrow(() -> new 業務ルール違反("出荷を記録していない注文は、配送番号を訂正できません（" + 番号.値() + "）"));
        if (出荷.配送番号().equals(訂正後)) {
            throw new 業務ルール違反("いまの配送番号と同じです。訂正する番号を入力してください");
        }
        出荷一覧.配送番号を訂正する(番号, 出荷.配送番号(), 訂正後, LocalDateTime.now(時計));
        監査.記録する(監査操作.更新, new 記録の対象(対象表, 番号.値()), "EC 注文の配送番号を訂正した");
    }
}
