package com.example.productionmanagement.identity.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.パスワードの暗号化;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者リポジトリ;
import com.example.productionmanagement.identity.domain.役割;
import com.example.productionmanagement.identity.domain.役割の集まり;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

/** 初期パスワードは、未設定の利用者にだけ設定する。PostgreSQL に残した値を読み直して確かめる。 */
@SpringBootTest
@Transactional
class 初期パスワードの設定Test {

    private static final ログインID 対象 = new ログインID("initial-password");
    private static final パスワード 最初 = new パスワード(対象, "correct-horse");

    @Autowired
    private 初期パスワードの設定 設定;

    @Autowired
    private 利用者リポジトリ 保管庫;

    @Autowired
    private パスワードの暗号化 暗号化;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @BeforeEach
    void 未設定の利用者を登録する() {
        jdbcTemplate.update("""
                INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "作成者", "更新者")
                VALUES (?, '初期設定', '100', '!', 'test', 'test')""", 対象.値());
        jdbcTemplate.update("""
                INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
                SELECT "利用者ID", CAST(r AS "役割"), 'test', 'test'
                FROM "利用者マスタ", unnest(ARRAY['営業', '社長']) r WHERE "ログインID" = ?""", 対象.値());
    }

    @Test
    void 未設定の利用者に設定すると_ハッシュを残してログインできるようになる() {
        assertThat(設定.未設定である(対象)).isTrue();

        設定.設定する(対象, 最初, true);

        利用者 設定後 = 読み直す();
        assertThat(設定.未設定である(対象)).isFalse();
        assertThat(設定後.パスワードが未設定である()).isFalse();
        assertThat(設定後.パスワード().仮である()).isTrue();
        assertThat(設定後.パスワード().ハッシュ().値()).startsWith("{bcrypt}").doesNotContain(最初.値());
        assertThat(暗号化.一致する(最初.値(), 設定後.パスワード().ハッシュ())).isTrue();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT \"バージョン\" FROM \"利用者マスタ\" WHERE \"ログインID\" = ?", Integer.class, 対象.値())).isEqualTo(2);
    }

    @Test
    void 設定済みの利用者のパスワードは変えない() {
        設定.設定する(対象, 最初, true);

        設定.設定する(対象, new パスワード(対象, "another-horse"), true);

        assertThat(暗号化.一致する(最初.値(), 読み直す().パスワード().ハッシュ())).isTrue();
    }

    @Test
    void 利用者の氏名と兼務の役割を読める() {
        assertThat(読み直す().内容().名前().値()).isEqualTo("初期設定");
        assertThat(読み直す().内容().役割()).isEqualTo(new 役割の集まり(Set.of(役割.営業, 役割.社長)));
    }

    @Test
    void いない利用者は見つからない() {
        assertThat(保管庫.利用者を探す(new ログインID("nobody"))).isEmpty();
    }

    private 利用者 読み直す() {
        return 保管庫.利用者を探す(対象).orElseThrow();
    }
}
