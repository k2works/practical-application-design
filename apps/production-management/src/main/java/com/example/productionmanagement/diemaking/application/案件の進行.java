package com.example.productionmanagement.diemaking.application;

import com.example.productionmanagement.diemaking.domain.新しい金型;
import com.example.productionmanagement.diemaking.domain.案件の記録;
import com.example.productionmanagement.diemaking.domain.金型案件;
import com.example.productionmanagement.diemaking.domain.金型案件リポジトリ;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.金型コード;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 金型製作案件を進める（US-47〜49）。画面を開いた後にほかの人が変えていたら、上書きしない。 */
@Service
public class 案件の進行 {

    private final 金型案件リポジトリ 保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final 採番 番号;

    public 案件の進行(金型案件リポジトリ 保管庫, 製品リポジトリ 製品の保管庫, 採番 番号) {
        this.保管庫 = 保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.番号 = 番号;
    }

    @Transactional
    public void 進める(案件の指定 指定, UnaryOperator<金型案件> 操作) {
        保存する(操作.apply(開く(指定)));
    }

    /** 仕様の確定と、不承認の試作確認は、状態の変化と記録を一緒に残す。 */
    @Transactional
    public void 進めて記録する(案件の指定 指定, UnaryOperator<金型案件> 操作, 案件の記録 記録) {
        保存する(操作.apply(開く(指定)));
        保管庫.記録する(指定.番号(), 記録);
    }

    @Transactional
    public void 変更を記録する(案件の指定 指定, 案件の記録 記録) {
        金型案件 案件 = 開く(指定);
        案件.変更を記録できる();
        保存する(案件);
        保管庫.記録する(指定.番号(), 記録);
    }

    @Transactional
    public void 金型を登録する(案件の指定 指定, String 名称, String 保管場所) {
        金型案件 案件 = 開く(指定);
        新しい金型 金型 = new 新しい金型(new 金型コード(番号.発番する("DIE")), 名称,
                案件.進み().結果().品質確認日(), 保管場所);
        金型案件 登録後 = 案件.金型を登録する(金型.コード());
        保管庫.金型を台帳に登録する(金型);
        保存する(登録後);
    }

    @Transactional
    public void 量産へ移行する(案件の指定 指定, 製品コード 製品) {
        製品の保管庫.すべての製品().使える製品().選ぶ(製品);
        金型案件 案件 = 開く(指定);
        金型案件 移行後 = 案件.量産へ移行する(製品);
        if (!保管庫.金型を使う(製品, 案件.進み().結果().金型())) {
            throw new 業務ルール違反("先に、製品の標準工程の使用金型に、この案件の金型を設定してください");
        }
        保存する(移行後);
    }

    private 金型案件 開く(案件の指定 指定) {
        金型案件 案件 = 保管庫.探す(指定.番号()).orElseThrow(() -> new 業務ルール違反("案件がありません"));
        if (案件.進み().版() != 指定.版()) {
            throw new 登録済み("ほかの人が先に変えました。いまの内容を確かめてください");
        }
        return 案件;
    }

    private void 保存する(金型案件 案件) {
        if (!保管庫.保存する(案件)) {
            throw new 登録済み("ほかの人が先に変えました。いまの内容を確かめてください");
        }
    }
}
