package com.example.productionmanagement.skill.application;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.master.domain.担当者リポジトリ;
import com.example.productionmanagement.master.domain.担当者一覧;
import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.skill.domain.作業標準;
import com.example.productionmanagement.skill.domain.作業標準一覧;
import com.example.productionmanagement.skill.domain.技能マップ;
import com.example.productionmanagement.skill.domain.技能リポジトリ;
import com.example.productionmanagement.skill.domain.技能番号;
import com.example.productionmanagement.skill.domain.習熟;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 技能マップと作業標準を記録し、見る（US-51）。 */
@Service
public class 技能の記録と照会 {

    private static final String 名称の項目 = "技能名";
    private static final int 名称の上限 = 50;

    private final 技能リポジトリ 保管庫;
    private final 担当者リポジトリ 担当者の保管庫;
    private final Clock 時計;

    public 技能の記録と照会(技能リポジトリ 保管庫, 担当者リポジトリ 担当者の保管庫, Clock 時計) {
        this.保管庫 = 保管庫;
        this.担当者の保管庫 = 担当者の保管庫;
        this.時計 = 時計;
    }

    @Transactional(readOnly = true)
    public 技能マップ 技能マップ() {
        return 保管庫.技能マップ().在籍者に絞る(在籍者());
    }

    @Transactional(readOnly = true)
    public 担当者一覧 担当者() {
        return 在籍者();
    }

    @Transactional(readOnly = true)
    public 作業標準一覧 作業標準(技能番号 番号) {
        return 保管庫.作業標準(番号);
    }

    @Transactional
    public void 技能を登録する(String 名称) {
        String 値 = new 入力の文字列(名称の項目, 名称).必須().以内(名称の上限).値();
        if (!保管庫.登録する(値)) {
            throw new 業務ルール違反("同じ名前の技能があります");
        }
    }

    @Transactional
    public void レベルを記録する(習熟 記録) {
        技能を確かめる(記録.技能());
        担当者を確かめる(記録.担当());
        保管庫.記録する(記録);
    }

    /** 開いた画面の版の次を足す。ほかの人が先に直していたら断る。 */
    @Transactional
    public void 作業標準を直す(作業標準 次の版) {
        技能を確かめる(次の版.技能());
        if (次の版.版() != 保管庫.作業標準(次の版.技能()).最新の版() + 1 || !保管庫.足す(次の版)) {
            throw new 業務ルール違反("ほかの人が先に直しました。画面を開き直してください");
        }
    }

    public void 担当者を確かめる(担当者コード コード) {
        if (在籍者().値().stream().noneMatch(担当者 -> 担当者.コード().equals(コード))) {
            throw new 業務ルール違反("担当者を選び直してください");
        }
    }

    public void 技能を確かめる(技能番号 番号) {
        if (保管庫.技能マップ().技能().探す(番号).isEmpty()) {
            throw new 業務ルール違反("技能を選び直してください");
        }
    }

    private 担当者一覧 在籍者() {
        return 担当者の保管庫.有効な担当者(LocalDate.now(時計));
    }
}
