package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.proposal.application.案内の下書きの管理;
import com.example.salesmanagement.proposal.domain.案内の下書き;
import com.example.salesmanagement.proposal.domain.案内の下書きの概要;
import com.example.salesmanagement.proposal.domain.案内下書き番号;
import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.最終購入からの期間;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.顧客番号;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * 本番と同じ PostgreSQL で、案内の下書きを保存し、読み直し、直し、破棄できる（US-18 の一部）。
 * 条件・件名・本文・除外した顧客の番号だけを持ち、氏名・住所・電話番号の列は無い。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresNoticeDraftTest {

    @Autowired
    private 案内の下書きの管理 管理;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("notice_draft");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 保存した下書きは_条件も除外もそのまま読み直せる() {
        顧客番号 外す = 顧客を登録する("外す");
        案内抽出条件 条件 = 案内抽出条件.of("PROC", 最終購入からの期間.以上前(45), ギフト実績の指定.あり, 来店回数の範囲.of(2, 5));

        案内下書き番号 番号 = 管理.新しく保存する(条件, "春のご案内", "本文\n2 行目", List.of(外す));
        案内の下書き 読んだ = 管理.開く(番号);

        assertThat(読んだ.条件()).isEqualTo(条件);
        assertThat(読んだ.件名().値()).isEqualTo("春のご案内");
        assertThat(読んだ.本文().値()).isEqualTo("本文\n2 行目");
        assertThat(読んだ.除外()).containsExactly(外す);
    }

    @Test
    void 指定しない条件は_空のまま読み直せる() {
        案内抽出条件 条件 = 案内抽出条件.of(null, 最終購入からの期間.問わない(), ギフト実績の指定.問わない, 来店回数の範囲.of(null, 3));

        案内下書き番号 番号 = 管理.新しく保存する(条件, "件名", "本文", List.of());

        assertThat(管理.開く(番号).条件()).isEqualTo(条件);
        assertThat(管理.開く(番号).除外().件数()).isZero();
    }

    @Test
    void 直して保存すると_件名と本文と除外が入れ替わり_1件のまま() {
        顧客番号 一人目 = 顧客を登録する("一人目");
        顧客番号 二人目 = 顧客を登録する("二人目");
        案内下書き番号 番号 = 管理.新しく保存する(条件(), "旧", "旧本文", List.of(一人目));
        int 前 = 一覧の件数();

        管理.直して保存する(番号, "新", "新本文", List.of(二人目));

        assertThat(一覧の件数()).isEqualTo(前);
        案内の下書き 読んだ = 管理.開く(番号);
        assertThat(読んだ.件名().値()).isEqualTo("新");
        assertThat(読んだ.除外()).containsExactly(二人目);
    }

    @Test
    void 破棄した下書きは_一覧にも再開にも出ないが_行は残る() {
        案内下書き番号 番号 = 管理.新しく保存する(条件(), "破棄する", "本文", List.of());

        管理.破棄する(番号);

        assertThat(管理.一覧().概要()).extracting(案内の下書きの概要::番号).doesNotContain(番号);
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"案内下書き\" WHERE \"案内下書きID\" = ? AND \"破棄日時\" IS NOT NULL",
                Integer.class, 番号.値())).isEqualTo(1);
    }

    @Test
    void 一覧は_件名と除外の件数を持つ() {
        顧客番号 外す = 顧客を登録する("件数");
        案内下書き番号 なし = 管理.新しく保存する(条件(), "除外なし PG", "本文", List.of());
        案内下書き番号 あり = 管理.新しく保存する(条件(), "除外あり PG", "本文", List.of(外す));

        List<案内の下書きの概要> 一覧 = 管理.一覧().概要();

        assertThat(概要(一覧, なし).除外件数()).isZero();
        assertThat(概要(一覧, あり).除外件数()).isEqualTo(1);
        assertThat(概要(一覧, あり).件名()).isEqualTo("除外あり PG");
    }

    @Test
    void 一覧は_更新の新しい順で_同じ時刻なら番号の順() {
        案内下書き番号 古い = 時刻つきで保存する("並び 古い", LocalDateTime.of(2031, 1, 1, 10, 0));
        案内下書き番号 新しい = 時刻つきで保存する("並び 新しい", LocalDateTime.of(2031, 1, 3, 10, 0));
        案内下書き番号 同時刻の一つ目 = 時刻つきで保存する("並び 同時刻 1", LocalDateTime.of(2031, 1, 2, 10, 0));
        案内下書き番号 同時刻の二つ目 = 時刻つきで保存する("並び 同時刻 2", LocalDateTime.of(2031, 1, 2, 10, 0));
        List<案内下書き番号> 同時刻の番号順 = Stream.of(同時刻の一つ目, 同時刻の二つ目)
                .sorted(Comparator.comparing(案内下書き番号::値)).toList();
        List<案内下書き番号> 対象 = List.of(古い, 新しい, 同時刻の一つ目, 同時刻の二つ目);

        List<案内下書き番号> 並び = 管理.一覧().概要().stream().map(案内の下書きの概要::番号).filter(対象::contains).toList();

        assertThat(並び).containsExactly(新しい, 同時刻の番号順.get(0), 同時刻の番号順.get(1), 古い);
    }

    @Test
    void 下書きの表には_氏名と住所と電話番号の列がない() {
        List<String> 列 = jdbc.queryForList(
                "SELECT column_name FROM information_schema.columns WHERE table_name IN ('案内下書き', '案内下書き除外')",
                String.class);

        assertThat(列).isNotEmpty().noneMatch(名前 -> 名前.contains("氏名") || 名前.contains("住所") || 名前.contains("電話")
                || 名前.contains("顧客名"));
    }

    @Test
    void 下書きの内容に_顧客の氏名は残らない() {
        顧客番号 外す = 顧客を登録する("秘密の氏名");
        管理.新しく保存する(条件(), "件名だけ", "本文だけ", List.of(外す));

        List<String> 文字 = jdbc.queryForList(
                "SELECT \"件名\" || ' ' || \"本文\" FROM \"案内下書き\"", String.class);

        assertThat(String.join(" ", 文字)).doesNotContain("秘密の氏名");
    }

    private 案内下書き番号 時刻つきで保存する(String 件名, LocalDateTime 更新日時) {
        案内下書き番号 番号 = 管理.新しく保存する(条件(), 件名, "本文", List.of());
        jdbc.update("UPDATE \"案内下書き\" SET \"更新日時\" = ? WHERE \"案内下書きID\" = ?",
                Timestamp.valueOf(更新日時), 番号.値());
        return 番号;
    }

    private static 案内の下書きの概要 概要(List<案内の下書きの概要> 一覧, 案内下書き番号 番号) {
        return 一覧.stream().filter(行 -> 行.番号().equals(番号)).findFirst().orElseThrow();
    }

    private int 一覧の件数() {
        return 管理.一覧().概要().size();
    }

    private static 案内抽出条件 条件() {
        return 案内抽出条件.of("PROC", 最終購入からの期間.以内(30), ギフト実績の指定.問わない, 来店回数の範囲.なし());
    }

    private 顧客番号 顧客を登録する(String 氏名) {
        return 顧客登録.登録する(new 顧客名(氏名 + " PG"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号();
    }
}
