package com.example.accounting.master.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.更新の競合;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.科目の変更内容;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.監査の読み取り;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 勘定科目の変更と無効化が、H2 と PostgreSQL で同じに働き、前後が監査に残る（US-01・02・26）。 */
interface 勘定科目の変更の契約 {

    操作者 経理 = new 操作者("keiri");
    勘定科目コード 広告費 = new 勘定科目コード("62100");

    勘定科目の登録 登録();

    勘定科目の変更 変更();

    JdbcTemplate jdbcTemplate();

    @BeforeEach
    default void 科目を登録しておく() {
        登録().登録する(勘定科目.新しく作る(広告費, new 勘定科目名("広告宣伝費"),
                new 科目の分類(取引要素区分.費用, Optional.of(費用区分.固定費)), new 表示順(62100)), 経理);
    }

    @Test
    default void 変更の前後が残り_版が進む() {
        変更().変更する(広告費, 内容("販売促進費", 費用区分.変動費), 1, 経理);

        assertThat(変更().読む(広告費).版()).isEqualTo(2);
        assertThat(変更().読む(広告費).科目().名称().値()).isEqualTo("販売促進費");
        assertThat(監査の読み取り.すべて(jdbcTemplate())).last().isEqualTo("keiri/変更/成功/勘定科目マスタ/62100/UPDATE");
        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', CAST("操作前データ" AS VARCHAR), CAST("操作後データ" AS VARCHAR))
                FROM "変更ログ" WHERE "操作種別" = 'UPDATE'""", String.class))
                .contains("固定費", "変動費", "販売促進費");
    }

    @Test
    default void 表示順の変更が残る() {
        変更().変更する(広告費, new 科目の変更内容(new 勘定科目名("広告宣伝費"), Optional.of(費用区分.固定費), new 表示順(7), false), 1, 経理);

        assertThat(変更().読む(広告費).科目().表示順().値()).isEqualTo(7);
    }

    @Test
    default void 無効にすると_記録は残り_仕訳には使えない() {
        変更().無効にする(広告費, 1, 経理);

        assertThat(変更().読む(広告費).科目().仕訳に使える()).isFalse();
        assertThat(監査の読み取り.すべて(jdbcTemplate())).last().isEqualTo("keiri/無効化/成功/勘定科目マスタ/62100/UPDATE");
    }

    @Test
    default void 古い版からの変更は_断って何も残さない() {
        変更().変更する(広告費, 内容("販売促進費", 費用区分.固定費), 1, 経理);
        勘定科目の変更 窓口 = 変更();
        科目の変更内容 古い画面の内容 = 内容("上書き", 費用区分.固定費);

        assertThatThrownBy(() -> 窓口.変更する(広告費, 古い画面の内容, 1, 経理)).isInstanceOf(更新の競合.class);

        assertThat(窓口.読む(広告費).科目().名称().値()).isEqualTo("販売促進費");
        assertThat(監査の読み取り.すべて(jdbcTemplate())).hasSize(2);
    }

    private static 科目の変更内容 内容(String 名称, 費用区分 区分) {
        return new 科目の変更内容(new 勘定科目名(名称), Optional.of(区分), new 表示順(62100), false);
    }
}
