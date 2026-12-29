package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC出荷;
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
