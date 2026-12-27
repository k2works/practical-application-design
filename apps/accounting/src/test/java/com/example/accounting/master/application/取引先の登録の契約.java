package com.example.accounting.master.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.取引先コードの重複;
import com.example.accounting.master.domain.取引先区分;
import com.example.accounting.master.domain.登録番号;
import com.example.accounting.shared.操作者;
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
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 取引先の登録が、H2 と PostgreSQL で同じに動く（US-05）。 */
interface 取引先の登録の契約 {

    操作者 経理 = new 操作者("keiri");

    取引先の登録 登録();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 取引先が残り_監査にも残る() {
        登録().登録する(取引先("C-001", "取り扱い店 A", 取引先区分.OEM委託先, "T1234567890123"), 経理);

        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', "取引先名", CAST("取引先区分" AS VARCHAR), "適格請求書発行事業者登録番号", "作成者")
                FROM "取引先マスタ" WHERE "取引先コード" = 'C-001'""", String.class))
                .isEqualTo("取り扱い店 A/OEM 委託先/T1234567890123/keiri");
        assertThat(監査の読み取り.すべて(jdbcTemplate())).containsExactly("keiri/登録/成功/取引先マスタ/C-001/INSERT");
        assertThat(jdbcTemplate().queryForObject("SELECT CAST(\"操作後データ\" AS VARCHAR) FROM \"変更ログ\"", String.class))
                .contains("取り扱い店 A", "OEM 委託先", "T1234567890123");
    }

    @Test
    default void 登録番号はなくてもよく_コードの順に読み出せる() {
        取引先 仕入先 = 取引先("C-002", "仕入先 B", 取引先区分.仕入先, null);
        取引先 取り扱い店 = 取引先("C-001", "取り扱い店 A", 取引先区分.取り扱い店, null);
        登録().登録する(仕入先, 経理);
        登録().登録する(取り扱い店, 経理);

        assertThat(登録().一覧を見る().値()).containsExactly(取り扱い店, 仕入先);
    }

    @Test
    default void 登録済みのコードは断り_元の取引先は変わらない() {
        取引先 元 = 取引先("C-001", "取り扱い店 A", 取引先区分.取り扱い店, null);
        登録().登録する(元, 経理);
        var 窓口 = 登録();
        var 重複 = 取引先("C-001", "別の相手", 取引先区分.その他, null);

        assertThatThrownBy(() -> 窓口.登録する(重複, 経理))
                .isInstanceOf(取引先コードの重複.class)
                .hasMessage("コード C-001 は、すでに登録されています。別のコードを入力してください。");
        assertThat(登録().一覧を見る().値()).containsExactly(元);
        assertThat(監査の読み取り.すべて(jdbcTemplate())).hasSize(1);
    }

    @Test
    default void 同じコードを同時に登録しても1件だけ残る() throws InterruptedException {
        CyclicBarrier 合図 = new CyclicBarrier(2);
        Callable<Object> 同時に登録する = () -> {
            合図.await();
            登録().登録する(取引先("C-001", "取り扱い店 A", 取引先区分.取り扱い店, null), 経理);
            return null;
        };
        assertThat(失敗の理由(同時に登録する, 同時に登録する))
                .hasSize(1).allMatch(取引先コードの重複.class::isInstance);
    }

    private static List<Throwable> 失敗の理由(Callable<Object> 一人目, Callable<Object> 二人目) throws InterruptedException {
        try (ExecutorService 二人 = Executors.newFixedThreadPool(2)) {
            List<Throwable> 理由 = new ArrayList<>();
            for (Future<Object> 結果 : 二人.invokeAll(List.of(一人目, 二人目))) {
                try {
                    結果.get();
                } catch (ExecutionException e) {
                    理由.add(e.getCause());
                }
            }
            return 理由;
        }
    }

    private static 取引先 取引先(String コード, String 名称, 取引先区分 区分, String 番号) {
        return new 取引先(new 取引先コード(コード), new マスタ名(名称), 区分,
                Optional.ofNullable(番号).map(登録番号::new), true);
    }
}
