package com.example.accounting.master.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目コードの重複;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.監査の読み取り;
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

/** 勘定科目の登録が、H2 と PostgreSQL で同じに動く（US-01・02）。 */
interface 勘定科目の登録の契約 {

    操作者 経理 = new 操作者("keiri");

    勘定科目の登録 登録();

    勘定科目リポジトリ 科目の記録();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 科目と階層が一緒に残る() {
        登録().登録する(科目("62100", "広告宣伝費", 取引要素区分.費用, Optional.of(費用区分.固定費)), 経理);

        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', k."勘定科目名", k."勘定科目略名", k."BSPL区分", k."貸借区分", k."取引要素区分",
                    k."集計区分", k."費用区分", k."表示順", k."作成者", k."更新者", p."勘定科目パス", p."作成者")
                FROM "勘定科目マスタ" k JOIN "勘定科目構成マスタ" p ON p."勘定科目コード" = k."勘定科目コード"
                WHERE k."勘定科目コード" = '62100'""", String.class))
                .isEqualTo("広告宣伝費/広告宣伝費/PL/借方/費用/計上科目/固定費/62100/keiri/keiri/60000~62100/keiri");
    }

    @Test
    default void 登録した人と内容が監査に残る() {
        登録().登録する(科目("62100", "広告宣伝費", 取引要素区分.費用, Optional.of(費用区分.固定費)), 経理);

        assertThat(監査の読み取り.すべて(jdbcTemplate())).containsExactly("keiri/登録/成功/勘定科目マスタ/62100/INSERT");
        assertThat(jdbcTemplate().queryForObject("SELECT CAST(\"操作後データ\" AS VARCHAR) FROM \"変更ログ\"", String.class))
                .contains("広告宣伝費", "費用", "固定費", "計上科目", "62100");
    }

    @Test
    default void 登録した科目を表示順に読み出せる() {
        勘定科目 資本金 = 科目("31110", "資本金", 取引要素区分.純資産, Optional.empty());
        勘定科目 材料費 = 科目("51100", "材料費", 取引要素区分.費用, Optional.of(費用区分.変動費));
        登録().登録する(材料費, 経理);
        登録().登録する(資本金, 経理);

        assertThat(科目の記録().すべての科目().値()).containsSubsequence(資本金, 材料費);
        assertThat(jdbcTemplate().queryForObject("""
                SELECT CAST("取引要素区分" AS VARCHAR) FROM "勘定科目マスタ" WHERE "勘定科目コード" = '31110'""",
                String.class)).isEqualTo("資本");
    }

    @Test
    default void 登録済みのコードは断り_元の科目は変わらない() {
        勘定科目 売掛金 = 科目("11410", "売掛金", 取引要素区分.資産, Optional.empty());
        登録().登録する(売掛金, 経理);

        var 登録器 = 登録();
        var 重複する科目 = 科目("11410", "別の名前", 取引要素区分.資産, Optional.empty());
        assertThatThrownBy(() -> 登録器.登録する(重複する科目, 経理))
                .isInstanceOf(勘定科目コードの重複.class)
                .hasMessage("コード 11410 は、すでに登録されています。別のコードを入力してください。");
        assertThat(科目の記録().すべての科目().値()).contains(売掛金);
        assertThat(監査の読み取り.すべて(jdbcTemplate())).hasSize(1);
    }

    @Test
    default void 同じコードを同時に登録しても1件だけ残る() throws InterruptedException {
        CyclicBarrier 合図 = new CyclicBarrier(2);
        Callable<Void> 同時に登録する = () -> {
            合図.await();
            登録().登録する(科目("11420", "未収入金", 取引要素区分.資産, Optional.empty()), 経理);
            return null;
        };
        try (ExecutorService 二人 = Executors.newFixedThreadPool(2)) {
            List<Future<Void>> 結果 = 二人.invokeAll(List.of(同時に登録する, 同時に登録する));

            assertThat(結果).filteredOn(ひとり -> 失敗の理由(ひとり) == null).hasSize(1);
            assertThat(結果).filteredOn(ひとり -> 失敗の理由(ひとり) instanceof 勘定科目コードの重複).hasSize(1);
        }
    }

    private static Throwable 失敗の理由(Future<Void> 結果) {
        try {
            結果.get();
            return null;
        } catch (ExecutionException e) {
            return e.getCause();
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    private static 勘定科目 科目(String コード, String 名称, 取引要素区分 要素, Optional<費用区分> 費用) {
        勘定科目コード 番号 = new 勘定科目コード(コード);
        return 勘定科目.新しく作る(番号, new 勘定科目名(名称), new 科目の分類(要素, 費用), 表示順.コードと同じ(番号));
    }
}
