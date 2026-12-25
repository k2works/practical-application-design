package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * 同時 30 人が、ログイン・在庫の照会・期限の通知・引当を繰り返したときの応答時間と失敗の数を、本番と同じ PostgreSQL で計る
 * （判断 8。Bolt 99-1）。JDK の HTTP クライアントだけを使い、外のツールを足さない。
 * `./gradlew measureLoad` で実行し（Docker が必要）、結果を標準出力に出す。結果の読み方は、運用手順書（load_test.md）に書く。
 */
@Tag("measure")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class 同時利用の負荷の計測 {

    private static final Logger LOG = LoggerFactory.getLogger(同時利用の負荷の計測.class);
    private static final int 同時の人数 = 30;
    private static final int 繰り返し = 10;
    /** 実測（IT25）の最大は約 0.8 秒。その 3 倍強を、遅くなったのに気づくための上限にする。 */
    private static final long 応答時間の上限ミリ秒 = 3000;
    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private Clock 時計;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("measureload");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
        // 開発用のプロファイル（H2）は使わず、渡した初期パスワードだけでログインする。手元の HTTP でも、セッションのクッキーを送れるようにする。
        registry.add("sales.initial-passwords-random", () -> "false");
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
        registry.add("server.servlet.session.cookie.secure", () -> "false");
        // 接続の数は、本番の既定（10）にする。監査は専用のプールで書くので、詰まらない（ADR-021）。比べるときは SALES_MEASURE_POOL で変える。
        registry.add("spring.datasource.hikari.maximum-pool-size",
                () -> Objects.requireNonNullElse(System.getenv("SALES_MEASURE_POOL"), "10"));
    }

    @Test
    void 同時30人が_照会と引当を繰り返しても_失敗せず_応答が遅くならない() throws Exception {
        String 商品 = 商品と在庫を用意する();
        Queue<負荷の計測値> 計測 = new ConcurrentLinkedQueue<>();
        long 開始 = System.nanoTime();

        全員を同時に動かす(商品, 計測);

        long 経過 = (System.nanoTime() - 開始) / 1_000_000;
        報告する(計測, 経過);
        assertThat(計測.stream().filter(値 -> !値.成功()).count()).as("失敗した要求の数").isZero();
        assertThat(計測).hasSize(同時の人数 * 繰り返し * 負荷の利用者.一巡の要求数);
        assertThat(計測.stream().map(負荷の計測値::種類).distinct().toList())
                .allSatisfy(種類 -> assertThat(p95(時間(計測, 種類)))
                        .as("%s の 95 パーセンタイル（ミリ秒）。性能の目標ではなく、遅くなったのに気づくための上限", 種類)
                        .isLessThanOrEqualTo(応答時間の上限ミリ秒));
    }

    private static List<Long> 時間(Queue<負荷の計測値> 計測, String 種類) {
        return 計測.stream().filter(値 -> 値.種類().equals(種類)).map(負荷の計測値::ミリ秒)
                .sorted(Comparator.naturalOrder()).toList();
    }

    private static long p95(List<Long> 時間) {
        return 時間.get(Math.min(時間.size() - 1, (int) (時間.size() * 0.95)));
    }

    private void 全員を同時に動かす(String 商品, Queue<負荷の計測値> 計測) throws Exception {
        CountDownLatch 合図 = new CountDownLatch(1);
        List<Future<?>> 結果 = new ArrayList<>();
        try (ExecutorService 作業 = Executors.newFixedThreadPool(同時の人数)) {
            for (int 番 = 0; 番 < 同時の人数; 番++) {
                負荷の利用者 利用者 = new 負荷の利用者("http://localhost:" + port, PASSWORD, 番, 計測);
                結果.add(作業.submit(() -> {
                    合図.await();
                    利用者.繰り返す(商品, 繰り返し);
                    return null;
                }));
            }
            合図.countDown();
            for (Future<?> 一人 : 結果) {
                一人.get(10, TimeUnit.MINUTES);
            }
        }
    }

    private void 報告する(Queue<負荷の計測値> 計測, long 経過ミリ秒) {
        if (!LOG.isInfoEnabled()) {
            return;
        }
        LOG.info("負荷の計測（同時 {} 人、{} 回ずつ。全体で {} ms、要求 {} 件）", 同時の人数, 繰り返し, 経過ミリ秒, 計測.size());
        計測.stream().map(負荷の計測値::種類).distinct().sorted().forEach(種類 -> {
            List<Long> 時間 = 時間(計測, 種類);
            long 失敗 = 計測.stream().filter(値 -> 値.種類().equals(種類) && !値.成功()).count();
            LOG.info("{}: 件数 {}、中央値 {} ms、95 パーセンタイル {} ms、最大 {} ms、失敗 {}", 種類, 時間.size(),
                    時間.get(時間.size() / 2), p95(時間), 時間.get(時間.size() - 1), 失敗);
        });
    }

    private String 商品と在庫を用意する() {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '負荷の計測の仕入先（ダミー）', CAST('仕入先' AS \"取引先区分\"), 'measure', 'measure')", 仕入先);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            String 商品 = 商品登録.登録する(
                    new 商品の内容(
                            new 商品名("負荷の計測 " + UUID.randomUUID(), "よみ"),
                            new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度帯.冷蔵),
                            new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                    new 単価(new 金額(800))).商品コード().値();
            入荷記録.記録する(new 入荷の入力(
                    仕入先, new 商品コード(商品), LocalDate.now(時計), 100_000, 100_000, LocalDate.now(時計).plusDays(365), null,
                    "LOT-LOAD-" + UUID.randomUUID().toString().substring(0, 6), "FACTORY-COLD"));
            return 商品;
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
