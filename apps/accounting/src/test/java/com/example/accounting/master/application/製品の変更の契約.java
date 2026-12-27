package com.example.accounting.master.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.新しい製品;
import com.example.accounting.master.domain.更新の競合;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.製品;
import com.example.accounting.master.domain.製品の変更内容;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.master.domain.製品系列の指定;
import com.example.accounting.master.domain.製品系列コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.監査の読み取り;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 製品の変更と無効化が、H2 と PostgreSQL で同じに動く（US-04）。 */
interface 製品の変更の契約 {

    操作者 経理 = new 操作者("keiri");

    製品の登録 登録();

    製品の変更 変更();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 名称と系列と税区分を変えると_前後が監査に残る() {
        用意する();
        int 版 = 変更().読む(コード).版();

        変更().変更する(コード, new 製品の変更内容(new マスタ名("W 製品 改"), 新しい系列("サプリメント"),
                Optional.of(new 税区分コード("10"))), 版, 経理);

        製品 後 = 変更().読む(コード).製品();
        assertThat(後.名称()).isEqualTo(new マスタ名("W 製品 改"));
        assertThat(後.系列()).isEqualTo(new 製品系列コード("F-02"));
        assertThat(後.既定の税区分()).contains(new 税区分コード("10"));
        assertThat(変更().読む(コード).版()).isEqualTo(版 + 1);
        assertThat(監査の読み取り.すべて(jdbcTemplate())).contains(
                "keiri/変更/成功/製品マスタ/P-001/UPDATE", "keiri/登録/成功/製品系列マスタ/F-02/INSERT");
        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT(CAST("操作前データ" AS VARCHAR), CAST("操作後データ" AS VARCHAR)) FROM "変更ログ"
                WHERE "操作種別" = 'UPDATE'""", String.class)).contains("W 製品 改", "F-01", "F-02");
    }

    @Test
    default void 無効にすると_状態が変わり_もう変えられない() {
        用意する();

        変更().無効にする(コード, 変更().読む(コード).版(), 経理);

        assertThat(変更().読む(コード).製品().有効()).isFalse();
        assertThat(監査の読み取り.すべて(jdbcTemplate())).contains("keiri/無効化/成功/製品マスタ/P-001/UPDATE");
        var 窓口 = 変更();
        int 版 = 窓口.読む(コード).版();
        assertThatThrownBy(() -> 窓口.無効にする(コード, 版, 経理)).hasMessage("無効にした製品は変えられません。");
    }

    @Test
    default void 古い版では変えられず_系列も残さない() {
        用意する();
        var 窓口 = 変更();
        int 版 = 窓口.読む(コード).版();
        窓口.変更する(コード, 内容("先の変更", 今の系列()), 版, 経理);
        var 後の内容 = 内容("後の変更", 新しい系列("サプリメント"));

        assertThatThrownBy(() -> 窓口.変更する(コード, 後の内容, 版, 経理)).isInstanceOf(更新の競合.class);

        assertThat(窓口.読む(コード).製品().名称()).isEqualTo(new マスタ名("先の変更"));
        assertThat(登録().製品系列の一覧を見る().値()).hasSize(1);
    }

    @Test
    default void 登録されていないコードは断る() {
        var 窓口 = 変更();
        var ない = new 製品コード("NONE");

        assertThatThrownBy(() -> 窓口.読む(ない)).hasMessage("製品 NONE は登録されていません。");
    }

    製品コード コード = new 製品コード("P-001");

    private void 用意する() {
        登録().登録する(new 新しい製品(コード, new マスタ名("W 製品"), 新しい系列("基礎化粧品"), Optional.empty()), 経理);
    }

    private static 製品系列の指定 新しい系列(String 名称) {
        return new 製品系列の指定(Optional.empty(), Optional.of(new マスタ名(名称)));
    }

    private static 製品系列の指定 今の系列() {
        return new 製品系列の指定(Optional.of(new 製品系列コード("F-01")), Optional.empty());
    }

    private static 製品の変更内容 内容(String 名称, 製品系列の指定 系列) {
        return new 製品の変更内容(new マスタ名(名称), 系列, Optional.empty());
    }
}
