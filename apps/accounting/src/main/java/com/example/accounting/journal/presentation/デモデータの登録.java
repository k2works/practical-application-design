package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.摘要;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.行番号;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.master.application.勘定科目の登録;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.period.application.会計年度の作成;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.金額;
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
 * <p>デモ環境の起動時に、D 社の業務を再現した科目と、2026 年 4 月から 12 月までの仕訳を登録する。
 * 利用者が画面から入力するのと同じ処理（下書きの保存、仕訳の確定）を通すので、残高も仕訳番号も、
 * 実際の操作でできるものと同じになる。デモ環境のデータは再起動で消えるので、起動のたびに登録する。
 * 本物の取引のデータは入れない（ADR-011）。
 */
@Component
@Profile("demo")
public class デモデータの登録 implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(デモデータの登録.class);
    private static final 操作者 経理担当者 = new 操作者("keiri");
    private static final 操作者 責任者 = new 操作者("sekinin");

    private final 勘定科目の登録 科目の登録;
    private final 会計年度の作成 年度の作成;
    private final 下書きの保存 保存;
    private final 仕訳の確定 確定;

    public デモデータの登録(勘定科目の登録 科目の登録, 会計年度の作成 年度の作成, 下書きの保存 保存, 仕訳の確定 確定) {
        this.科目の登録 = 科目の登録;
        this.年度の作成 = 年度の作成;
        this.保存 = 保存;
        this.確定 = 確定;
    }

    /** 登録に失敗したら、起動を止める。中途半端なデモのデータで公開しない。 */
    @Override
    public void run(ApplicationArguments args) {
        List<デモの業務データ.科目> 科目 = デモの業務データ.科目の一覧();
        科目.forEach(this::科目を登録する);
        年度の作成.作る(デモの業務データ.最初の年度の開始日, 責任者);
        年度の作成.作る(デモの業務データ.次の年度の開始日, 責任者);
        List<デモの業務データ.取引> 取引 = デモの業務データ.取引の一覧();
        IntStream.range(0, 取引.size()).forEach(番号 -> 記帳する(番号 + 1, 取引.get(番号)));
        if (LOG.isInfoEnabled()) {
            LOG.info("デモデータを登録しました: 勘定科目 {} 件、確定した仕訳 {} 件", 科目.size(), 取引.size());
        }
    }

    private void 科目を登録する(デモの業務データ.科目 科目) {
        科目の登録.登録する(勘定科目.新しく作る(
                new 勘定科目コード(科目.コード()), new 勘定科目名(科目.名称()),
                new 科目の分類(科目.区分(), 科目.費用の区分()), 表示順.コードと同じ(new 勘定科目コード(科目.コード()))),
                経理担当者);
    }

    /** 要求 ID は、取引の通し番号から作る。同じ番号で再び登録しても、1 件のままにする。 */
    private void 記帳する(int 通し番号, デモの業務データ.取引 取引) {
        仕訳ID 番号 = 保存.保存する(new 保存要求ID("demo-save-" + 通し番号), 内容にする(取引), 経理担当者).下書き().番号();
        確定.確定する(番号, new 確定要求ID("demo-confirm-" + 通し番号), 経理担当者);
    }

    private static 仕訳の内容 内容にする(デモの業務データ.取引 取引) {
        List<仕訳明細> 明細 = IntStream.range(0, 取引.行().size())
                .mapToObj(番号 -> 明細にする(番号 + 1, 取引.行().get(番号)))
                .toList();
        return new 仕訳の内容(new 起票日(取引.日付()), new 摘要(取引.摘要()), new 仕訳明細の集まり(明細));
    }

    private static 仕訳明細 明細にする(int 行番号, デモの業務データ.行 行) {
        return 仕訳明細.片側(new 行番号(行番号), new 仕訳貸借明細(
                行.側(), new 勘定科目コード(行.科目のコード()), new 仕訳金額(金額.円(行.円())), new 税区分コード(行.税区分())));
    }
}
