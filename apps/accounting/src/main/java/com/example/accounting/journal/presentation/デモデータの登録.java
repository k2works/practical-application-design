package com.example.accounting.journal.presentation;

import com.example.accounting.period.application.会計年度の作成;
import com.example.accounting.shared.操作者;
import java.util.List;
import java.util.stream.IntStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * デモデータの登録。
 *
 * <p>デモ環境の起動時に、D 社の業務を再現した科目と、2026 年 4 月から 12 月までの期首残高と仕訳を登録する。
 * 利用者が画面から入力するのと同じ処理（下書きの保存、仕訳の確定、期首残高の登録）を通すので、残高も仕訳番号も、
 * 実際の操作でできるものと同じになる。デモ環境のデータは再起動で消えるので、起動のたびに登録する。
 * 本物の取引のデータは入れない（ADR-011）。
 */
@Component
@Profile("demo")
public class デモデータの登録 implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(デモデータの登録.class);
    private static final 操作者 経理担当者 = new 操作者("keiri");
    private static final 操作者 責任者 = new 操作者("sekinin");

    private final デモのマスタの登録 マスタの登録;
    private final 会計年度の作成 年度の作成;
    private final デモの記帳 記帳;

    public デモデータの登録(デモのマスタの登録 マスタの登録, 会計年度の作成 年度の作成, デモの記帳 記帳) {
        this.マスタの登録 = マスタの登録;
        this.年度の作成 = 年度の作成;
        this.記帳 = 記帳;
    }

    /** 登録に失敗したら、起動を止める。中途半端なデモのデータで公開しない。 */
    @Override
    public void run(ApplicationArguments args) {
        List<デモの業務データ.科目> 科目 = デモの業務データ.科目の一覧();
        科目.forEach(一件 -> マスタの登録.科目を登録する(一件, 経理担当者));
        デモの業務データ.取引先の一覧().forEach(相手 -> マスタの登録.取引先を登録する(相手, 経理担当者));
        年度の作成.作る(デモの業務データ.最初の年度の開始日, 責任者);
        年度の作成.作る(デモの業務データ.次の年度の開始日, 責任者);
        List<デモの業務データ.取引> 取引 = デモの業務データ.取引の一覧();
        記帳.期首残高を登録する(デモの業務データ.期首残高(), 経理担当者);
        IntStream.range(0, 取引.size()).forEach(番号 -> 記帳.記帳する(番号 + 1, 取引.get(番号), 経理担当者));
        if (LOG.isInfoEnabled()) {
            LOG.info("デモデータを登録しました: 勘定科目 {} 件、確定した仕訳 {} 件", 科目.size(), 取引.size() + 1);
        }
    }
}
