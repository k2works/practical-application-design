package com.example.accounting.period.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.period.domain.会計年度;
import com.example.accounting.period.domain.会計年度の重複;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.testsupport.監査の読み取り;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 会計年度の作成が、H2 と PostgreSQL で同じに動く（US-03）。 */
interface 会計年度の作成の契約 {

    操作者 経理 = new 操作者("keiri");
    LocalDate 期首 = LocalDate.of(2027, 4, 1);

    会計年度の作成 作成();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 年度と12期間が一緒に残る() {
        作成().作る(期首, 経理);

        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', "決算期", "開始日", "終了日", "会計年度状態", "作成者", "更新者")
                FROM "会計年度マスタ\"""", String.class)).isEqualTo("2027/2027-04-01/2028-03-31/稼働中/keiri/keiri");
        assertThat(jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', "月度", "開始日", "終了日", "会計期間状態", "作成者")
                FROM "会計期間マスタ" WHERE "決算期" = 2027 ORDER BY "月度\"""", String.class))
                .hasSize(12)
                .startsWith("1/2027-04-01/2027-04-30/記帳可/keiri")
                .endsWith("11/2028-02-01/2028-02-29/記帳可/keiri", "12/2028-03-01/2028-03-31/記帳可/keiri");
    }

    @Test
    default void 作った人と年度が監査に残る() {
        作成().作る(期首, 経理);

        assertThat(監査の読み取り.すべて(jdbcTemplate())).containsExactly("keiri/登録/成功/会計年度マスタ/2027");
    }

    @Test
    default void 作った年度と期間を_日付の順に読み出せる() {
        作成().作る(期首, 経理);
        作成().作る(期首.plusYears(1), 経理);

        assertThat(作成().年度の一覧を見る().値())
                .containsExactly(会計年度.始める(期首), 会計年度.始める(期首.plusYears(1)));
        assertThat(作成().期間の一覧を見る().値()).hasSize(24)
                .startsWith(会計年度.始める(期首).月ごとの期間().値().getFirst())
                .endsWith(会計年度.始める(期首.plusYears(1)).月ごとの期間().値().getLast());
    }

    @Test
    default void 同じ決算期は二重に作れず_元の年度は変わらない() {
        作成().作る(期首, 経理);

        var 作成器 = 作成();
        var 同じ年の開始日 = LocalDate.of(2027, 1, 1);
        assertThatThrownBy(() -> 作成器.作る(同じ年の開始日, 経理))
                .isInstanceOf(会計年度の重複.class)
                .hasMessage("2027 年に始まる会計年度は、すでに作られています。");
        assertThat(作成().年度の一覧を見る().値()).containsExactly(会計年度.始める(期首));
        assertThat(作成().期間の一覧を見る().値()).hasSize(12);
    }

    @Test
    default void 期間が重なる年度と離れた年度は作れず_続きの年度は作れる() {
        作成().作る(期首, 経理);

        var 作成器 = 作成();
        var 重なる開始日 = LocalDate.of(2028, 3, 1);
        assertThatThrownBy(() -> 作成器.作る(重なる開始日, 経理))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("2028 年 3 月期と期間が重なります。開始日を直してください。");
        var 前の開始日 = LocalDate.of(2026, 5, 1);
        assertThatThrownBy(() -> 作成器.作る(前の開始日, 経理)).isInstanceOf(業務ルール違反.class);
        assertThat(作成().期間の一覧を見る().値()).hasSize(12);

        var 離れた開始日 = LocalDate.of(2029, 4, 1);
        assertThatThrownBy(() -> 作成器.作る(離れた開始日, 経理))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("2028 年 3 月期に続くように、開始日は 2028-04-01 にしてください。");

        作成().作る(LocalDate.of(2028, 4, 1), 経理);
        assertThat(作成().期間の一覧を見る().値()).hasSize(24);
    }
}
