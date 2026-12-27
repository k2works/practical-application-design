package com.example.accounting.master.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先の変更内容;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.取引先区分;
import com.example.accounting.master.domain.更新の競合;
import com.example.accounting.master.domain.登録番号;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.監査の読み取り;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 取引先の変更と無効化が、H2 と PostgreSQL で同じに動く（US-05）。 */
interface 取引先の変更の契約 {

    操作者 経理 = new 操作者("keiri");

    取引先の登録 登録();

    取引先の変更 変更();

    JdbcTemplate jdbcTemplate();

    取引先コード コード = new 取引先コード("C-001");

    @Test
    default void 名称と区分と登録番号を変えると_前後が監査に残る() {
        用意する();
        int 版 = 変更().読む(コード).版();

        変更().変更する(コード, new 取引先の変更内容(new マスタ名("仕入先 B"), 取引先区分.仕入先,
                Optional.of(new 登録番号("T1234567890123"))), 版, 経理);

        assertThat(変更().読む(コード).相手()).isEqualTo(new 取引先(コード, new マスタ名("仕入先 B"), 取引先区分.仕入先,
                Optional.of(new 登録番号("T1234567890123")), true));
        assertThat(監査の読み取り.すべて(jdbcTemplate())).contains("keiri/変更/成功/取引先マスタ/C-001/UPDATE");
        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT(CAST("操作前データ" AS VARCHAR), CAST("操作後データ" AS VARCHAR)) FROM "変更ログ"
                WHERE "操作種別" = 'UPDATE'""", String.class)).contains("取り扱い店 A", "仕入先 B", "T1234567890123");
    }

    @Test
    default void 無効にすると_状態が変わり_もう変えられない() {
        用意する();

        変更().無効にする(コード, 変更().読む(コード).版(), 経理);

        assertThat(変更().読む(コード).相手().有効()).isFalse();
        assertThat(監査の読み取り.すべて(jdbcTemplate())).contains("keiri/無効化/成功/取引先マスタ/C-001/UPDATE");
        var 窓口 = 変更();
        int 版 = 窓口.読む(コード).版();
        assertThatThrownBy(() -> 窓口.無効にする(コード, 版, 経理)).hasMessage("無効にした取引先は変えられません。");
    }

    @Test
    default void 古い版では変えられない() {
        用意する();
        var 窓口 = 変更();
        int 版 = 窓口.読む(コード).版();
        窓口.無効にする(コード, 版, 経理);
        var 内容 = new 取引先の変更内容(new マスタ名("後の変更"), 取引先区分.その他, Optional.empty());

        assertThatThrownBy(() -> 窓口.変更する(コード, 内容, 版, 経理)).hasMessage("無効にした取引先は変えられません。");
    }

    @Test
    default void ほかの人が先に変えていたら競合にする() {
        用意する();
        var 窓口 = 変更();
        int 版 = 窓口.読む(コード).版();
        窓口.変更する(コード, new 取引先の変更内容(new マスタ名("先の変更"), 取引先区分.その他, Optional.empty()), 版, 経理);
        var 後の内容 = new 取引先の変更内容(new マスタ名("後の変更"), 取引先区分.その他, Optional.empty());

        assertThatThrownBy(() -> 窓口.変更する(コード, 後の内容, 版, 経理)).isInstanceOf(更新の競合.class);
        assertThat(窓口.読む(コード).相手().名称()).isEqualTo(new マスタ名("先の変更"));
    }

    @Test
    default void 登録されていないコードは断る() {
        var 窓口 = 変更();
        var ない = new 取引先コード("NONE");

        assertThatThrownBy(() -> 窓口.読む(ない)).hasMessage("取引先 NONE は登録されていません。");
    }

    private void 用意する() {
        登録().登録する(new 取引先(コード, new マスタ名("取り扱い店 A"), 取引先区分.取り扱い店, Optional.empty(), true), 経理);
    }
}
