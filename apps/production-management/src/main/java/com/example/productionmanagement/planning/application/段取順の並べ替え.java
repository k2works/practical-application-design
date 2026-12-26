package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.標準工程リポジトリ;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.段取の並び;
import com.example.productionmanagement.planning.domain.段取の移動;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 同じ設備と日の作業の段取順を、金型の並びを見ながら決める。 */
@Service
public class 段取順の並べ替え {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 標準工程リポジトリ 標準工程の保管庫;

    public 段取順の並べ替え(生産ロットリポジトリ ロットの保管庫, 標準工程リポジトリ 標準工程の保管庫) {
        this.ロットの保管庫 = ロットの保管庫;
        this.標準工程の保管庫 = 標準工程の保管庫;
    }

    @Transactional(readOnly = true)
    public 段取の並び 並び(LocalDate 日, 設備コード 設備) {
        return ロットの保管庫.週のロット(new 対象週(日)).段取の並び(日, 設備);
    }

    /** いまの標準工程に決めてある使用金型の名称。決めていなければ空。 */
    @Transactional(readOnly = true)
    public String 使用金型(製品コード 製品, 工程コード 工程) {
        return 標準工程の保管庫.読む(製品).使用金型の名称(工程, 標準工程の保管庫.すべての金型());
    }

    @Transactional
    public void 入れ替える(LocalDate 日, 設備コード 設備, 段取の移動 移動) {
        ロットの保管庫.段取順を入れ替える(ロットの保管庫.週のロットを押さえて読む(new 対象週(日))
                .段取の並び(日, 設備)
                .入れ替える(移動));
    }
}
