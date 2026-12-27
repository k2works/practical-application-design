package com.example.accounting.master.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.新しい製品;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.master.domain.製品コードの重複;
import com.example.accounting.master.domain.製品系列;
import com.example.accounting.master.domain.製品系列の指定;
import com.example.accounting.master.domain.製品系列コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.testsupport.監査の読み取り;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 製品の登録が、H2 と PostgreSQL で同じに動く（US-04）。 */
interface 製品の登録の契約 {

    操作者 経理 = new 操作者("keiri");

    製品の登録 登録();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 製品と追加した系列が残り_監査にも残る() {
        登録().登録する(追加する("P-001", "W 製品", "基礎化粧品"), 経理);

        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', p."製品名", p."製品系列コード", f."製品系列名", p."有効", p."作成者", f."作成者")
                FROM "製品マスタ" p JOIN "製品系列マスタ" f ON f."製品系列コード" = p."製品系列コード"
                WHERE p."製品コード" = 'P-001'""", String.class))
                .isIn("W 製品/F-01/基礎化粧品/TRUE/keiri/keiri", "W 製品/F-01/基礎化粧品/t/keiri/keiri");
        assertThat(監査の読み取り.すべて(jdbcTemplate())).containsExactlyInAnyOrder(
                "keiri/登録/成功/製品系列マスタ/F-01/INSERT", "keiri/登録/成功/製品マスタ/P-001/INSERT");
        assertThat(jdbcTemplate().queryForList(
                "SELECT CAST(\"操作後データ\" AS VARCHAR) FROM \"変更ログ\"", String.class))
                .anySatisfy(内容 -> assertThat(内容).contains("W 製品", "F-01"))
                .anySatisfy(内容 -> assertThat(内容).contains("基礎化粧品"));
    }

    @Test
    default void 系列を選んで登録し_既定の税区分も残る() {
        登録().登録する(追加する("P-001", "W 製品", "基礎化粧品"), 経理);
        登録().登録する(new 新しい製品(new 製品コード("P-002"), new マスタ名("X 製品"),
                new 製品系列の指定(Optional.of(new 製品系列コード("F-01")), Optional.empty()),
                Optional.of(new 税区分コード("10"))), 経理);

        assertThat(登録().製品系列の一覧を見る().値()).extracting(製品系列::名称).containsExactly(new マスタ名("基礎化粧品"));
        assertThat(登録().製品の一覧を見る().値()).extracting(製品 -> 製品.コード().値() + "/" + 製品.系列().値()
                        + "/" + 製品.既定の税区分().map(税区分コード::値).orElse("-"))
                .containsExactly("P-001/F-01/-", "P-002/F-01/10");
    }

    @Test
    default void 同じ名称の系列は追加せず_今ある系列を使う() {
        登録().登録する(追加する("P-001", "W 製品", "基礎化粧品"), 経理);
        登録().登録する(追加する("P-002", "X 製品", "基礎化粧品"), 経理);
        登録().登録する(追加する("P-003", "Y 製品", "サプリメント"), 経理);

        assertThat(登録().製品系列の一覧を見る().値()).extracting(系列 -> 系列.コード().値() + "/" + 系列.名称().値())
                .containsExactly("F-01/基礎化粧品", "F-02/サプリメント");
        assertThat(登録().製品の一覧を見る().値()).extracting(製品 -> 製品.系列().値()).containsExactly("F-01", "F-01", "F-02");
    }

    @Test
    default void 登録済みのコードは断り_追加しかけた系列も残さない() {
        登録().登録する(追加する("P-001", "W 製品", "基礎化粧品"), 経理);
        var 窓口 = 登録();
        var 重複 = 追加する("P-001", "別の製品", "サプリメント");

        assertThatThrownBy(() -> 窓口.登録する(重複, 経理))
                .isInstanceOf(製品コードの重複.class)
                .hasMessage("コード P-001 は、すでに登録されています。別のコードを入力してください。");
        assertThat(登録().製品系列の一覧を見る().値()).hasSize(1);
        assertThat(監査の読み取り.すべて(jdbcTemplate())).hasSize(2);
    }

    @Test
    default void ない系列や税区分は断る() {
        var 窓口 = 登録();
        var ない系列 = new 新しい製品(new 製品コード("P-001"), new マスタ名("W 製品"),
                new 製品系列の指定(Optional.of(new 製品系列コード("F-99")), Optional.empty()), Optional.empty());
        var ない税区分 = new 新しい製品(new 製品コード("P-001"), new マスタ名("W 製品"),
                new 製品系列の指定(Optional.empty(), Optional.of(new マスタ名("基礎化粧品"))),
                Optional.of(new 税区分コード("98")));

        assertThatThrownBy(() -> 窓口.登録する(ない系列, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessage("製品系列を選び直してください。");
        assertThatThrownBy(() -> 窓口.登録する(ない税区分, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessage("税区分を選んでください。");
        assertThat(登録().製品の一覧を見る().値()).isEmpty();
        assertThat(登録().製品系列の一覧を見る().値()).isEmpty();
    }

    @Test
    default void 同じコードを同時に登録しても1件だけ残る() throws InterruptedException {
        登録().登録する(追加する("P-000", "もとの製品", "基礎化粧品"), 経理);
        var 同じ製品 = new 新しい製品(new 製品コード("P-001"), new マスタ名("W 製品"),
                new 製品系列の指定(Optional.of(new 製品系列コード("F-01")), Optional.empty()), Optional.empty());

        assertThat(二人で同時に(() -> 登録().登録する(同じ製品, 経理), () -> 登録().登録する(同じ製品, 経理)))
                .hasSize(1).allMatch(理由 -> 理由 instanceof 製品コードの重複);
        assertThat(登録().製品の一覧を見る().値()).hasSize(2);
    }

    @Test
    default void 同じ名称の系列を同時に追加しても_系列は1つだけ() throws InterruptedException {
        二人で同時に(() -> 登録().登録する(追加する("P-001", "W 製品", "基礎化粧品"), 経理),
                () -> 登録().登録する(追加する("P-002", "X 製品", "基礎化粧品"), 経理));

        assertThat(登録().製品系列の一覧を見る().値()).hasSize(1);
    }

    /** 失敗した方の理由を返す。 */
    private static List<Throwable> 二人で同時に(Runnable 一人目, Runnable 二人目) throws InterruptedException {
        CyclicBarrier 合図 = new CyclicBarrier(2);
        List<Callable<Object>> 作業 = Stream.of(一人目, 二人目).<Callable<Object>>map(作業一つ -> () -> {
            合図.await();
            作業一つ.run();
            return null;
        }).toList();
        try (ExecutorService 二人 = Executors.newFixedThreadPool(2)) {
            List<Throwable> 理由 = new ArrayList<>();
            for (Future<Object> 結果 : 二人.invokeAll(作業)) {
                try {
                    結果.get();
                } catch (ExecutionException e) {
                    理由.add(e.getCause());
                }
            }
            return 理由;
        }
    }

    private static 新しい製品 追加する(String コード, String 名称, String 系列名) {
        return new 新しい製品(new 製品コード(コード), new マスタ名(名称),
                new 製品系列の指定(Optional.empty(), Optional.of(new マスタ名(系列名))), Optional.empty());
    }
}
