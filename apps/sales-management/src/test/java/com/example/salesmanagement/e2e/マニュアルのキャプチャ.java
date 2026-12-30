package com.example.salesmanagement.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.customer.application.ギフト送付先の管理;
import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.ギフト送付先;
import com.example.salesmanagement.customer.domain.住所;
import com.example.salesmanagement.customer.application.案内可否の変更;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.retail.application.店頭販売の確定;
import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの行;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.customer.domain.宛名;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.proposal.application.提案の依頼;
import com.example.salesmanagement.proposal.application.提案の記録;
import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.反応の記録;
import com.example.salesmanagement.proposal.domain.提案の内容;
import com.example.salesmanagement.proposal.domain.提案商品の一覧;
import com.example.salesmanagement.sales.domain.顧客別の購入実績の一覧;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicBoolean;
import com.example.salesmanagement.product.application.ギフトセットの内容;
import com.example.salesmanagement.product.application.ギフトセットの構成の変更;
import com.example.salesmanagement.product.application.ギフトセットの登録;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.取扱の指定;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.課税の指定;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.productplan.domain.試作の記録;
import com.example.salesmanagement.productplan.domain.試作の写真;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.FilePayload;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * マニュアルの画面キャプチャを撮る（creating-manual）。`./gradlew manualCapture` で実行する。
 * 専用の H2 とダミーの商品・販売だけを使う。実在の顧客や本番には触れない。
 * 既定の検証には入れない（画像を勝手に上書きしないため）。
 */
@Tag("manual")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "sales.test.database=manual-capture")
@ActiveProfiles("dev")
class マニュアルのキャプチャ {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private ギフトセットの登録 ギフトの登録;

    @Autowired
    private ギフトセットの構成の変更 構成の変更;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 提案の記録 提案記録;

    @Autowired
    private ギフト送付先の管理 送付先の管理;

    @Autowired
    private 店頭販売の確定 確定;

    @Autowired
    private 案内可否の変更 案内可否変更;

    @Autowired
    private com.example.salesmanagement.stock.application.入荷の記録 入荷記録;

    @Autowired
    private com.example.salesmanagement.stock.application.期限の確認 期限確認;

    @Autowired
    private com.example.salesmanagement.ecorder.application.EC注文の取込 EC取込;

    @Autowired
    private com.example.salesmanagement.ecorder.application.EC商品対応の登録 ECの商品対応;

    @Autowired
    private com.example.salesmanagement.ecorder.application.EC顧客の統合 EC統合;

    @Autowired
    private com.example.salesmanagement.productplan.application.商品企画の記録 企画記録;

    @Autowired
    private com.example.salesmanagement.productplan.application.企画のロットの紐づけ 企画ロット;

    @Autowired
    private com.example.salesmanagement.productplan.application.企画の商品登録 企画商品登録;

    @Autowired
    private com.example.salesmanagement.productplan.application.企画の判断の記録 企画判断;

    @Autowired
    private com.example.salesmanagement.ecorder.domain.EC注文リポジトリ EC注文一覧;

    @Autowired
    private com.example.salesmanagement.ecorder.domain.出荷後キャンセルリポジトリ 出荷後キャンセル一覧;

    @Autowired
    private com.example.salesmanagement.ecorder.domain.配送依頼出力リポジトリ 配送依頼の出力一覧;

    @Autowired
    private com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ EC出荷一覧;

    @Autowired
    private Clock 時計;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
    }

    @Test
    void 店舗スタッフの画面を撮る() throws Exception {
        販売の仕込み.仕込む(jdbc, 商品を登録する("ベーコン（見本）"), LocalDateTime.now(時計));
        撮る("staff", page -> {
            撮影(page, "/retail-sales", "04-retail-sales.png");
            撮影(page, "/retail-sales/cancel", "05-cancel-list.png");
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("選ぶ")).first().click();
            page.getByLabel("取消の理由").waitFor();
            撮る(page, "05-cancel-select.png");
            撮影(page, "/customers", "03-customers.png");
            撮影(page, "/retail-sales/backfill", "09-backfill.png");
        });
        撮れている("04-retail-sales.png", "05-cancel-list.png", "05-cancel-select.png", "03-customers.png",
                "09-backfill.png");
    }

    @Test
    void 提案の記録の画面を撮る() throws Exception {
        String 顧客 = 見本の顧客を登録する("M-MANUAL");
        String 商品 = 商品を登録する("ローストビーフ（見本）");
        提案を仕込む(顧客, 商品);
        撮る("staff", page -> 撮影(page, "/proposals?customer=" + 顧客, "07-proposal.png"));
        撮れている("07-proposal.png");
    }

    @Test
    void 顧客の詳細と送付先と確かめるの画面を撮る() throws Exception {
        String 顧客 = 見本の顧客を登録する("M-MANUAL-2");
        ギフト送付先を仕込む(顧客);
        撮る("staff", page -> {
            撮影(page, "/customers/" + 顧客, "03-customer-detail.png");
            撮影(page, "/customers/" + 顧客 + "/gifts", "03-gifts.png");
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/retail-sales/backfill"));
            page.locator("input[name=customerNumber]").fill(顧客);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("顧客を確かめる")).click();
            page.getByText("顧客：").first().waitFor();
            撮る(page, "09-backfill-check.png");
        });
        撮れている("03-customer-detail.png", "03-gifts.png", "09-backfill-check.png");
    }

    @Test
    void 案内作成の画面を撮る() throws Exception {
        String 商品 = 商品を登録する("ハム（案内の見本）");
        案内の見本を仕込む(商品, "見本 花子", "M-NOTICE-1", "0300000000");
        案内の見本を仕込む(商品, "見本 太郎", "M-NOTICE-2", null);
        撮る("staff", page -> {
            撮影(page, "/campaigns", "11-campaigns.png");
            撮影(page, "/campaigns?search=1&category=PROC&period=within&days=30", "11-campaigns-result.png");
            page.getByText("除外する").first().click();
            page.getByText("除外した顧客").first().waitFor();
            撮る(page, "11-campaigns-excluded.png");
            page.locator("input[name=subject]").fill("春のご案内");
            page.locator("textarea[name=body]").fill("いつもご利用ありがとうございます。春の新商品をご案内します。");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("下書きに保存")).click();
            page.getByText("保存した下書きです").first().waitFor();
            撮る(page, "11-campaigns-drafts.png");
            撮影(page, "/campaigns/labels?category=PROC&period=within&days=30", "11-campaigns-labels.png");
        });
        撮れている("11-campaigns.png", "11-campaigns-result.png", "11-campaigns-excluded.png",
                "11-campaigns-drafts.png", "11-campaigns-labels.png");
    }

    @Test
    void 入荷登録の画面を撮る() throws Exception {
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES ('MANUAL-SUP', '見本 仕入先（ダミー）', CAST('仕入先' AS \"取引先区分\"), 'manual', 'manual')");
        商品を登録する("ロース（入荷の見本）");
        撮る("senmu", page -> {
            撮影(page, "/stock/arrivals/new", "12-arrival-new.png");
            page.getByLabel("仕入先").selectOption("MANUAL-SUP");
            page.getByLabel("商品").selectOption(new com.microsoft.playwright.options.SelectOption().setIndex(1));
            page.getByLabel("入荷数量").fill("10");
            page.getByLabel("受入数量").fill("10");
            page.getByLabel("期限").fill("2099-12-31");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("記録する")).click();
            page.getByRole(AriaRole.STATUS).first().waitFor();
            撮る(page, "12-arrival-recorded.png");
            page.getByLabel("仕入先").selectOption("MANUAL-SUP");
            page.getByLabel("商品").selectOption(new com.microsoft.playwright.options.SelectOption().setIndex(1));
            page.getByLabel("入荷数量").fill("10");
            page.getByLabel("受入数量").fill("10");
            page.getByLabel("期限").fill("2000-01-01");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("記録する")).click();
            page.getByRole(AriaRole.ALERT).first().waitFor();
            撮る(page, "12-arrival-error.png");
        });
        撮れている("12-arrival-new.png", "12-arrival-recorded.png", "12-arrival-error.png");
    }

    @Test
    void 引当と出庫の画面を撮る() throws Exception {
        String 商品名 = "ロース（引当の見本）";
        String 商品 = 商品を登録する(商品名);
        入荷を足す(商品, "LOT-見本-1", 6, 5);
        入荷を足す(商品, "LOT-見本-2", 10, 12);
        撮る("senmu", page -> {
            撮影(page, "/stock/allocations/new", "13-allocation-new.png");
            page.getByLabel("商品").selectOption(
                    new com.microsoft.playwright.options.SelectOption().setLabel(商品名 + "（冷蔵）"));
            page.getByLabel("数量").fill("9");
            page.getByLabel("用途の伝票番号").fill("SHIP-0001");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("候補を見る")).click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("確定する")).waitFor();
            撮る(page, "13-allocation-preview.png");
            候補を見る(page, "99");
            page.getByRole(AriaRole.ALERT).first().waitFor();
            撮る(page, "13-allocation-short.png");
            候補を見る(page, "9");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("確定する")).click();
            page.getByRole(AriaRole.STATUS).first().waitFor();
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("ALLOC")).first().click();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("出庫する")).waitFor();
            撮る(page, "13-allocation-detail.png");
        });
        撮れている("13-allocation-new.png", "13-allocation-preview.png", "13-allocation-short.png",
                "13-allocation-detail.png");
    }

    private void 候補を見る(Page page, String 数量) {
        page.getByLabel("数量").fill(数量);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("候補を見る")).click();
    }

    private void 入荷を足す(String 商品, String ロット, int 数量, int 期限までの日数) {
        入荷を足す(商品, ロット, 数量, 期限までの日数, "FACTORY-COLD");
    }

    private void 入荷を足す(String 商品, String ロット, int 数量, int 期限までの日数, String 場所) {
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "SELECT 'MAN-SUP-2', '見本 仕入先（ダミー）', CAST('仕入先' AS \"取引先区分\"), 'manual', 'manual' "
                + "WHERE NOT EXISTS (SELECT 1 FROM \"取引先マスタ\" WHERE \"取引先コード\" = 'MAN-SUP-2')");
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            入荷記録.記録する(new com.example.salesmanagement.stock.application.入荷の入力(
                    "MAN-SUP-2", new 商品コード(商品), LocalDate.now(時計), 数量, 数量,
                    LocalDate.now(時計).plusDays(期限までの日数), null, ロット, 場所));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void 補充入庫の画面を撮る() throws Exception {
        String 原料名 = "ロース（補充入庫の原料）";
        String 原料 = 商品を登録する(原料名);
        String 製品名 = "ハンバーグ（補充入庫の見本）";
        商品を登録する(製品名);
        入荷を足す(原料, "LOT-原料-1", 6, 5);
        入荷を足す(原料, "LOT-原料-2", 10, 12);
        撮る("senmu", page -> {
            撮影(page, "/stock/productions/new", "13-production-new.png");
            補充入庫を入れる(page, 製品名, 原料名, "99");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("記録する")).click();
            page.getByRole(AriaRole.ALERT).first().waitFor();
            撮る(page, "13-production-short.png");
            page.getByLabel("原料 1 の数量").fill("9");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("記録する")).click();
            page.getByRole(AriaRole.STATUS).first().waitFor();
            撮る(page, "13-production-recorded.png");
        });
        撮れている("13-production-new.png", "13-production-short.png", "13-production-recorded.png");
    }

    private void 補充入庫を入れる(Page page, String 製品名, String 原料名, String 原料の数量) {
        page.getByLabel("商品（作った完成品）").selectOption(
                new com.microsoft.playwright.options.SelectOption().setLabel(製品名 + "（冷蔵）"));
        page.getByLabel("数量（個数売りは個").fill("12");
        page.getByLabel("期限").fill("2099-12-31");
        page.locator("select[name=materialProduct]").first().selectOption(
                new com.microsoft.playwright.options.SelectOption().setLabel(原料名 + "（冷蔵）"));
        page.getByLabel("原料 1 の数量").fill(原料の数量);
    }

    @Test
    void 棚卸の画面を撮る() throws Exception {
        String 場所 = 棚卸の見本を仕込む();
        撮る("senmu", page -> {
            撮影(page, "/stock/stocktakes/new", "14-stocktake-new.png");
            page.getByLabel("保管場所").selectOption(場所);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("数える表を開く")).click();
            page.waitForURL("**/stock/stocktakes/ST*");
            棚卸を数えて撮る(page);
        });
        撮れている("14-stocktake-new.png", "14-stocktake-count.png", "14-stocktake-error.png",
                "14-stocktake-sheet.png", "14-stocktake-done.png");
    }

    @Test
    void 在庫照会の画面を撮る() throws Exception {
        String 冷凍 = 商品を登録する("ロース（照会の見本・冷凍）", 温度帯.冷凍);
        String 冷蔵 = 商品を登録する("ばら（照会の見本・冷蔵）", 温度帯.冷蔵);
        入荷を足す(冷凍, "LOT-照会-1", 20, 5, "FACTORY-COLD");
        入荷を足す(冷凍, "LOT-照会-2", 12, 25, "FACTORY-COLD");
        入荷を足す(冷凍, "LOT-照会-3", 8, 120, "FACTORY-COLD");
        入荷を足す(冷蔵, "LOT-照会-4", 6, 3, "FACTORY-COLD");
        jdbc.update("UPDATE \"入出庫履歴データ\" SET \"移動日時\" = ? WHERE \"在庫ロットID\" IN "
                + "(SELECT \"ID\" FROM \"在庫ロット\" WHERE \"ロット番号\" IN ('LOT-照会-1', 'LOT-照会-4'))",
                java.time.LocalDateTime.of(2030, 3, 12, 10, 0));
        jdbc.update("UPDATE \"入出庫履歴データ\" SET \"移動日時\" = ? WHERE \"在庫ロットID\" IN "
                + "(SELECT \"ID\" FROM \"在庫ロット\" WHERE \"ロット番号\" IN ('LOT-照会-2', 'LOT-照会-3'))",
                java.time.LocalDateTime.of(2030, 3, 22, 10, 0));
        撮る("senmu", page -> {
            撮影(page, "/stock/inventory", "15-inventory.png");
            撮影(page, "/stock/inventory?temperature=%E5%86%B7%E5%87%8D&days=30", "15-inventory-filtered.png");
            撮影(page, "/stock/inventory?days=abc", "15-inventory-error.png");
        });
        撮れている("15-inventory.png", "15-inventory-filtered.png", "15-inventory-error.png");
    }

    @Test
    void 期限の通知の画面を撮る() throws Exception {
        String 冷蔵 = 商品を登録する("ばら（通知の見本・冷蔵）", 温度帯.冷蔵);
        String 冷凍 = 商品を登録する("ロース（通知の見本・冷凍）", 温度帯.冷凍);
        入荷を足す(冷蔵, "LOT-通知-1", 6, 1, "FACTORY-COLD");
        入荷を足す(冷凍, "LOT-通知-2", 12, 20, "FACTORY-COLD");
        期限の確認を流す();
        撮る("senmu", page -> {
            撮影(page, "/stock/expiry-alerts", "16-expiry-alerts.png");
            撮影(page, "/stock/expiry-thresholds", "16-expiry-thresholds.png");
        });
        撮れている("16-expiry-alerts.png", "16-expiry-thresholds.png");
    }

    @Test
    void 商品企画の画面を撮る() throws Exception {
        String 商品 = 商品を登録する("ロース（企画の見本・冷凍）", 温度帯.冷凍);
        入荷を足す(商品, "LOT-企画-1", 8, 20, "FACTORY-COLD");
        String 番号 = 企画を仕込む(商品);
        String 採用の番号 = 採用の企画を仕込む("冷凍コロッケ（見本・採用）");
        String 販売中の番号 = 販売中の企画を仕込む();
        撮る("senmu", page -> {
            撮影(page, "/product-plans", "17-product-plans.png");
            撮影(page, "/product-plans/" + 番号, "17-product-plan-detail.png");
            撮影(page, "/product-plans/" + 採用の番号, "17-product-register.png");
            撮影(page, "/product-plans/" + 販売中の番号, "17-product-selling.png");
            撮影(page, "/sales-responses", "18-sales-responses.png");
            撮影(page, "/sales-responses/" + 販売中の番号, "18-sales-response-detail.png");
            撮影(page, "/prototypes", "17-prototypes.png");
            撮影(page, "/product-plans/lot-link?product=" + 商品 + "&lot=LOT-企画-1", "17-lot-link.png");
        });
        撮れている("17-product-plans.png", "17-product-plan-detail.png", "17-prototypes.png", "17-lot-link.png",
                "17-product-register.png", "17-product-selling.png", "18-sales-responses.png",
                "18-sales-response-detail.png");
    }

    /** 見本の企画。名称・狙いはダミーで、実在の商品や人の情報は使わない。 */
    private String 企画を仕込む(String 商品) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            String 番号 = 企画記録.起こす("冷凍ハンバーグ（見本）", "在庫の冷凍肉を使い切る", "店頭・ギフト").番号().値();
            企画記録.写真つきで試作を記録する(番号, new 試作の記録("焼き色はよい", new 金額(320)), 試作の写真.作る(見本の写真()));
            企画記録.店舗評価を記録する(番号, "常連に評判がよい");
            企画ロット.紐づける(番号, 商品, "LOT-企画-1");
            企画記録.起こす("季節の惣菜セット（見本）", "夕方の売れ残りを減らす", "店頭");
            String 見送り = 企画記録.起こす("大判のギフト箱（見本）", "ギフトの単価を上げる", "ギフト").番号().値();
            企画記録.試作を記録する(見送り, "箱の強度が足りない", 900);
            企画記録.見送る(見送り, "原価が合わない");
            return 番号;
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private String 採用の企画を仕込む(String 名称) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            String 番号 = 企画記録.起こす(名称, "冷凍の総菜を増やす", "店頭").番号().値();
            企画記録.試作を記録する(番号, "衣のさくさく感がよい", 90);
            企画記録.採用する(番号, "原価が収まり、冷凍で日持ちする");
            return 番号;
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /** 商品にして、最初の売上まで仕込んだ企画（販売中の見本）。 */
    private String 販売中の企画を仕込む() {
        String 番号 = 採用の企画を仕込む("季節の惣菜セット（見本・販売中）");
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            String 商品 = 企画商品登録.登録する(番号, new 取扱の指定("加工品", 販売単位.個数売り, "冷蔵"),
                    new 課税の指定(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て), new 金額(800)).値();
            販売の仕込み.仕込む(jdbc, 商品, LocalDateTime.now(時計));
            企画判断.記録する(番号, "継続", "発売から 1 週間で、店頭の反応がよい");
            return 番号;
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /** 1 画素の PNG（見本）。 */
    private static byte[] 見本の写真() {
        return java.util.Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==");
    }

    private void 期限の確認を流す() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            期限確認.今日の状態を調べて通知する();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private String 棚卸の見本を仕込む() {
        String 商品 = 商品を登録する("ロース（棚卸の見本）");
        String 場所 = "MAN-STOCKTAKE";
        jdbc.update("INSERT INTO \"ロケーションマスタ\" (\"ロケーションコード\", \"倉庫コード\", \"保管場所区分\", \"作成者\", \"更新者\") "
                + "SELECT ?, \"倉庫コード\", '冷蔵庫', 'manual', 'manual' FROM \"ロケーションマスタ\" "
                + "WHERE \"ロケーションコード\" = 'FACTORY-COLD' AND NOT EXISTS "
                + "(SELECT 1 FROM \"ロケーションマスタ\" WHERE \"ロケーションコード\" = ?)", 場所, 場所);
        入荷を足す(商品, "LOT-棚卸-1", 10, 3, 場所);
        入荷を足す(商品, "LOT-棚卸-2", 6, 9, 場所);
        return 場所;
    }

    /** 数える表の、空のまま・数え忘れ・棚卸表・確定のあと、を順に撮る。 */
    private void 棚卸を数えて撮る(Page page) {
        String 表のURL = page.url();
        撮る(page, "14-stocktake-count.png");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("確定する")).click();
        page.getByRole(AriaRole.ALERT).first().waitFor();
        撮る(page, "14-stocktake-error.png");
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("印刷用の棚卸表")).click();
        page.waitForLoadState();
        撮る(page, "14-stocktake-sheet.png");
        Objects.requireNonNull(page.navigate(表のURL));
        page.getByLabel("ロット LOT-棚卸-1 の実数").fill("8");
        page.getByLabel("ロット LOT-棚卸-1 の差異の理由").selectOption("破損");
        page.getByLabel("ロット LOT-棚卸-2 の実数").fill("6");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("確定する")).click();
        page.getByRole(AriaRole.STATUS).first().waitFor();
        撮る(page, "14-stocktake-done.png");
    }
    @Test
    void ECの画面を撮る() throws Exception {
        ECの見本を仕込む();
        撮る("senmu", page -> {
            撮影(page, "/ec-orders", "19-ec-orders.png");
            撮影(page, "/ec-product-mappings", "19-ec-product-mappings.png");
        });
        撮れている("19-ec-orders.png", "19-ec-product-mappings.png");
    }

    /** 保留の注文（SKU-見本-A）と、対応づいた注文（SKU-見本-B）を 1 件ずつ。受信口と同じ操作者で取り込む。 */
    private void ECの見本を仕込む() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("ec-receiver", "n/a", List.of()));
        try {
            EC注文を受ける("EC-MANUAL-1", "SKU-見本-A");
            EC注文を受ける("EC-MANUAL-2", "SKU-見本-B");
            ECの商品対応.登録する(new com.example.salesmanagement.ecorder.domain.EC商品コード("SKU-見本-B"),
                    new 商品コード("PD000001"));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
    @Test
    void 顧客統合の画面を撮る() throws Exception {
        String 候補の注文 = 統合の見本を仕込む();
        撮る("senmu", page -> {
            撮影(page, "/ec-customers", "20-ec-customers.png");
            撮影(page, "/ec-customers/" + 候補の注文, "20-ec-customer-detail.png");
        });
        撮れている("20-ec-customers.png", "20-ec-customer-detail.png");
    }

    @Test
    void EC出荷の画面を撮る() throws Exception {
        統合の見本を仕込む();
        出荷後キャンセルの見本を仕込む();
        配送の見本を仕込む();
        撮る("senmu", page -> {
            撮影(page, "/ec-shipments", "21-ec-shipments.png");
            // 「対応済みにする（確認へ）」を押して、確認の画面まで写す（記録はしない）
            page.locator("#manual tr", new Page.LocatorOptions().setHasText("EC-MANUAL-5"))
                    .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("対応済みにする（確認へ）")).click();
            page.locator("#handled-target").waitFor();
            撮る(page, "21-ec-handled-confirm.png");
            配送の画面を撮る(page);
        });
        撮れている("21-ec-shipments.png", "21-ec-handled-confirm.png", "22-ec-deliveries.png");
    }

    /** 出荷後に EC 側のキャンセルが来た注文を 1 件（人が対応する注文の欄に写る）。氏名・連絡先はダミー。 */
    private void 出荷後キャンセルの見本を仕込む() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            var 番号 = new com.example.salesmanagement.ecorder.domain.EC注文番号("EC-MANUAL-5");
            if (EC注文一覧.探す(番号).isEmpty()) {
                EC注文一覧.取り込む(new com.example.salesmanagement.ecorder.domain.EC注文(番号,
                        EC注文の見本("SKU-見本-統合", "見本 次郎", "09000009999"),
                        com.example.salesmanagement.ecorder.domain.EC注文の状態.出荷済));
                EC出荷一覧.記録する(new com.example.salesmanagement.ecorder.domain.EC出荷(番号,
                        com.example.salesmanagement.ecorder.domain.配送方法.常温便,
                        new com.example.salesmanagement.ecorder.domain.配送番号("TRK-見本-0005"),
                        LocalDateTime.parse("2030-04-01T15:00:00")));
                出荷後キャンセル一覧.記録する(new com.example.salesmanagement.ecorder.domain.出荷後キャンセル(番号,
                        LocalDateTime.parse("2030-04-02T09:30:00")));
            }
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /**
     * S-26 に写す注文：出荷指示済で未出力・出力済の各 1 件、出荷済（配送番号つき）1 件と、S-25 に写す、出荷指示のあとに取り消された 1 件。
     * 氏名・連絡先はダミー。
     */
    private void 配送の見本を仕込む() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            var 未出力 = 見本の注文("EC-MANUAL-6");
            if (EC注文一覧.探す(未出力).isPresent()) {
                return;
            }
            見本を取り込む(未出力, "見本 三郎", "09000006666", com.example.salesmanagement.ecorder.domain.EC注文の状態.出荷指示済);
            var 出力済 = 見本の注文("EC-MANUAL-7");
            見本を取り込む(出力済, "見本 四郎", "09000005555", com.example.salesmanagement.ecorder.domain.EC注文の状態.出荷指示済);
            配送依頼の出力一覧.記録する(List.of(出力済));
            var 出荷済 = 見本の注文("EC-MANUAL-8");
            見本を取り込む(出荷済, "見本 五郎", "09000004444", com.example.salesmanagement.ecorder.domain.EC注文の状態.出荷済);
            EC出荷一覧.記録する(new com.example.salesmanagement.ecorder.domain.EC出荷(出荷済,
                    com.example.salesmanagement.ecorder.domain.配送方法.常温便,
                    new com.example.salesmanagement.ecorder.domain.配送番号("TRK-見本-0001"),
                    LocalDateTime.parse("2030-04-01T15:00:00")));
            var 取消 = 見本の注文("EC-MANUAL-9");
            見本を取り込む(取消, "見本 六郎", "09000003333", com.example.salesmanagement.ecorder.domain.EC注文の状態.出荷指示済);
            EC注文一覧.状態を記録する(取消, com.example.salesmanagement.ecorder.domain.EC注文の状態.キャンセル);
            // 取り消された出荷指示の表に、「未出力」と「出力済み」の両方が写るように、配送依頼を出力したあとに取り消された 1 件も仕込む
            var 出力後の取消 = 見本の注文("EC-MANUAL-10");
            見本を取り込む(出力後の取消, "見本 七郎", "09000002222", com.example.salesmanagement.ecorder.domain.EC注文の状態.出荷指示済);
            配送依頼の出力一覧.記録する(List.of(出力後の取消));
            EC注文一覧.状態を記録する(出力後の取消, com.example.salesmanagement.ecorder.domain.EC注文の状態.キャンセル);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void 見本を取り込む(com.example.salesmanagement.ecorder.domain.EC注文番号 番号, String 氏名, String 電話,
            com.example.salesmanagement.ecorder.domain.EC注文の状態 状態) {
        EC注文一覧.取り込む(new com.example.salesmanagement.ecorder.domain.EC注文(番号,
                EC注文の見本("SKU-見本-統合", 氏名, 電話), 状態));
    }

    private com.example.salesmanagement.ecorder.domain.EC注文番号 見本の注文(String 番号) {
        return new com.example.salesmanagement.ecorder.domain.EC注文番号(番号);
    }

    /** 未出力の行に配送番号を入れて「確認する」を押し、確認の欄まで写す（出荷はまだ記録しない）。 */
    private void 配送の画面を撮る(Page page) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/ec-deliveries"));
        page.getByLabel("EC-MANUAL-6の配送番号").fill("TRK-見本-0002");
        page.locator("#deliveries tr", new Page.LocatorOptions().setHasText("EC-MANUAL-6"))
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("確認する")).click();
        page.locator("#confirm-number").waitFor();
        撮る(page, "22-ec-deliveries.png");
    }

    /** 同じ DB を使う複数のキャプチャが、見本を二重に登録しないための印。 */
    private static final AtomicBoolean 見本は仕込み済み = new AtomicBoolean();

    /** 候補のある注文と、統合済みの注文を 1 件ずつ。氏名・電話・メールはダミー。候補のある注文の番号を返す。 */
    private String 統合の見本を仕込む() {
        if (見本は仕込み済み.get()) {
            return "EC-MANUAL-3";
        }
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            String 商品 = "SKU-見本-統合";
            ECの商品対応.登録する(new com.example.salesmanagement.ecorder.domain.EC商品コード(商品), new 商品コード("PD000001"));
            顧客番号 候補 = 顧客登録.登録する(new 顧客名("見本 太郎"),
                    new 顧客識別(new 電話番号("09000007777"), null)).顧客番号();
            顧客番号 済み = 顧客登録.登録する(new 顧客名("見本 花子"),
                    new 顧客識別(new 電話番号("09000008888"), null)).顧客番号();
            EC取込.取り込む(new com.example.salesmanagement.ecorder.domain.EC注文番号("EC-MANUAL-3"),
                    EC注文の見本(商品, "見本 太郎", "09000007777"));
            EC取込.取り込む(new com.example.salesmanagement.ecorder.domain.EC注文番号("EC-MANUAL-4"),
                    EC注文の見本(商品, "見本 花子", "09000008888"));
            EC統合.統合する(new com.example.salesmanagement.ecorder.domain.EC注文番号("EC-MANUAL-4"), 済み);
            assertThat(候補.値()).isNotBlank();
            見本は仕込み済み.set(true);
            return "EC-MANUAL-3";
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private com.example.salesmanagement.ecorder.domain.EC注文の内容 EC注文の見本(String EC商品, String 氏名, String 電話) {
        return com.example.salesmanagement.ecorder.domain.EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"),
                "東京都千代田区（見本）1-1",
                com.example.salesmanagement.ecorder.domain.EC顧客.作る(氏名, "sample@example.com", 電話, true),
                List.of(com.example.salesmanagement.ecorder.domain.EC注文明細.作る(EC商品, 1, 500)));
    }

    /** 見本の EC 注文。氏名・連絡先はダミーで、実在の人の情報は使わない。 */
    private void EC注文を受ける(String 番号, String EC商品) {
        EC取込.取り込む(new com.example.salesmanagement.ecorder.domain.EC注文番号(番号),
                com.example.salesmanagement.ecorder.domain.EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"),
                        "東京都千代田区（見本）1-1",
                        com.example.salesmanagement.ecorder.domain.EC顧客.作る(
                                "見本 氏名", "sample@example.com", "090-0000-0000", true),
                        List.of(com.example.salesmanagement.ecorder.domain.EC注文明細.作る(EC商品, 1, 500))));
    }

    @Test
    void 専務の画面を撮る() throws Exception {
        String 商品 = 商品を登録する("ハム（見本）");
        販売の仕込み.仕込む(jdbc, 商品, LocalDateTime.now(時計));
        販売の仕込み.仕込む(jdbc, 商品, LocalDateTime.now(時計).minusDays(1));
        // 上位 10 人と、「11 位以下」「紐づけ済み 計」の行が写るよう、上位の件数より 2 人多く仕込む。
        // 11 位以下の 2 人は、回数・金額に差が出るよう、1 人は 1 個を 1 回、もう 1 人は 1 個を 2 回買う（上位は 3 個を 1 回）
        IntStream.rangeClosed(1, 顧客別の購入実績の一覧.上位の件数)
                .forEach(番 -> 売上の見本を仕込む(商品, "見本 売上 " + 番, "M-SALES-" + 番, 3, 1));
        売上の見本を仕込む(商品, "見本 売上 " + (顧客別の購入実績の一覧.上位の件数 + 1), "M-SALES-" + (顧客別の購入実績の一覧.上位の件数 + 1), 1, 1);
        売上の見本を仕込む(商品, "見本 売上 " + (顧客別の購入実績の一覧.上位の件数 + 2), "M-SALES-" + (顧客別の購入実績の一覧.上位の件数 + 2), 1, 2);
        // 歳暮の一言が出る 12 月の画面。上の日の画面に入らず、記録の開始日も動かさないよう、翌年の 12 月の日に仕込む（大口の注文 2 件と、普段の 1 件）
        LocalDate 歳暮の日 = LocalDate.now(時計).plusYears(1).withMonth(12).withDayOfMonth(5);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 歳暮の日.atTime(10, 0), 見本の顧客を登録する("M-SEIBO-1"), 30);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 歳暮の日.atTime(11, 0), 見本の顧客を登録する("M-SEIBO-2"), 20);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 歳暮の日.atTime(12, 0), 見本の顧客を登録する("M-SEIBO-3"));
        String ギフト = ギフトセットを仕込む();
        撮る("senmu", page -> {
            撮影(page, "/gift-sets", "02-gift-sets.png");
            撮影(page, "/gift-sets/new", "02-gift-set-new.png");
            撮影(page, "/gift-sets/" + ギフト, "02-gift-set.png");
            撮影(page, "/sales-dashboard?unit=day&date=" + 歳暮の日, "08-sales-december.png");
            撮影(page, "/products", "02-products.png");
            一括登録の画面を撮る(page);
            撮影(page, "/users", "06-users.png");
            撮影(page, "/sales-dashboard?unit=day&date=" + LocalDate.now(時計), "08-sales.png");
            撮影(page, "/audit-logs", "10-audit-logs.png");
        });
        撮れている("02-products.png", "02-import.png", "02-import-errors.png", "02-gift-sets.png", "02-gift-set-new.png",
                "02-gift-set.png", "06-users.png", "08-sales.png", "08-sales-december.png", "10-audit-logs.png");
    }

    /** 誤りのある行を含むファイルを読み込む。「どの商品も登録しない」のままなので、ほかの画面の見本は変わらない。 */
    private void 一括登録の画面を撮る(Page page) {
        撮影(page, "/products/import", "02-import.png");
        String 中身 = """
                商品名,読み,商品区分,販売単位,温度帯,価格,税区分,税率区分,円未満の丸め,規格,原価
                ベーコン（見本）,べーこん,加工品,個数売り,冷蔵,800,外税,軽減税率,切り捨て,200g,
                ソーセージ（見本）,そーせーじ,加工品,個数売り,冷蔵,"1,200",外税,軽減税率,切り捨て,,
                コロッケ（見本）,ころっけ,総菜,個数売り,冷蔵,120,外税,軽減税率,切り捨て,,
                """;
        page.getByLabel("CSV ファイル").setInputFiles(
                new FilePayload("products.csv", "text/csv", 中身.getBytes(StandardCharsets.UTF_8)));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("読み込んで登録する")).click();
        assertThat(page.locator("section tbody tr").count()).isEqualTo(2);
        撮る(page, "02-import-errors.png");
    }

    private void 撮れている(String... ファイル名) throws java.io.IOException {
        for (String 名前 : ファイル名) {
            assertThat(Files.size(出力先(名前))).as(名前).isPositive();
        }
    }

    private void 撮影(Page page, String パス, String ファイル名) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + パス));
        page.waitForLoadState();
        撮る(page, ファイル名);
    }

    /** 全体の撮影では、下に固定したナビが表に重なるので、撮る間だけ固定をやめる。 */
    private void 撮る(Page page, String ファイル名) {
        page.addStyleTag(new Page.AddStyleTagOptions().setContent(".menu { position: static !important; }"));
        page.screenshot(new Page.ScreenshotOptions().setPath(出力先(ファイル名)).setFullPage(true));
    }

    private Path 出力先(String ファイル名) {
        return Path.of(System.getProperty("manual.assets", "build/manual-assets")).resolve(ファイル名);
    }

    private void 撮る(String ログインID, java.util.function.Consumer<Page> 撮影) throws Exception {
        Files.createDirectories(Objects.requireNonNull(出力先("x").getParent()));
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
            page.getByLabel("ログイン ID").fill(ログインID);
            page.getByLabel("パスワード").fill(PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
            page.waitForLoadState();
            撮影.accept(page);
        }
    }

    /** 見本の顧客。氏名はダミーで、実在の人の情報は使わない。 */
    private void ギフト送付先を仕込む(String 顧客) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            送付先の管理.足す(new 顧客番号(顧客), new ギフト送付先(
                    0, new 宛名("見本 宛名"), new 住所("東京都千代田区（見本）1-1"), new 電話番号("0312345678"), true));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /** 顧客に紐づいた販売の見本。案内可にはしない（案内の画面の見本に混ざらないようにする）。氏名はダミー。 */
    private void 売上の見本を仕込む(String 商品, String 氏名, String 会員, int 数量, int 回数) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            顧客番号 番号 = 顧客登録.登録する(new 顧客名(氏名), new 顧客識別(null, new 会員番号(会員))).顧客番号();
            for (int 回 = 0; 回 < 回数; 回++) {
                確定.確定する(UUID.randomUUID(), new 下書き(List.of(new 下書きの行(new 商品コード(商品), 数量))),
                        new 会計の付帯(番号, null));
            }
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /** 案内可の見本の顧客を作り、加工品を 1 回買った販売を足す。氏名はダミー。 */
    private void 案内の見本を仕込む(String 商品, String 氏名, String 会員, String 電話) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            顧客番号 番号 = 顧客登録.登録する(new 顧客名(氏名), new 顧客識別(電話 == null ? null : new 電話番号(電話), new 会員番号(会員))).顧客番号();
            案内可否変更.変える(番号, 案内可否.可);
            確定.確定する(UUID.randomUUID(), new 下書き(List.of(new 下書きの行(new 商品コード(商品), 1))),
                    new 会計の付帯(番号, null));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private String 見本の顧客を登録する(String 会員) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            return 顧客登録.登録する(
                    new 顧客名("見本 顧客"),
                    new 顧客識別(null, new 会員番号(会員)))
                    .顧客番号().値();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void 提案を仕込む(String 顧客, String 商品) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("staff", "n/a", List.of()));
        try {
            提案記録.記録する(new 提案の依頼(
                    UUID.randomUUID(), new 顧客番号(顧客),
                    new 提案の内容(new 提案商品の一覧(List.of(new 商品コード(商品))), "焼く", null),
                    new 反応の記録(反応.喜んだ, "家族で食べるとのこと")));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /** 版の一覧と参考原価が写るよう、原価のある見本の商品で作り、1 回変える。 */
    private String ギフトセットを仕込む() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            商品コード ロース = 原価のある商品を登録する("ロースハム（見本）", 800);
            商品コード ソーセージ = 原価のある商品を登録する("ソーセージ（見本）", 400);
            商品コード ギフト = ギフトの登録.登録する(new ギフトセットの内容(
                    new 商品名("歳暮セット（見本）", "せいぼせっと"),
                    new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て),
                    new 単価(new 金額(3000)), 規格と原価.なし(),
                    new 構成明細の一覧(List.of(new 構成明細(ロース, 1))))).商品コード();
            構成の変更.変更する(ギフト, 1,
                    new 構成明細の一覧(List.of(new 構成明細(ロース, 1), new 構成明細(ソーセージ, 2))));
            return ギフト.値();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private 商品コード 原価のある商品を登録する(String 名前, long 原価) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名(名前, "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て),
                        new 規格と原価(null, new 金額(原価))),
                new 単価(new 金額(1000))).商品コード();
    }

    private String 商品を登録する(String 名前) {
        return 商品を登録する(名前, 温度帯.冷蔵);
    }

    private String 商品を登録する(String 名前, 温度帯 温度) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            return 商品登録.登録する(
                    new 商品の内容(
                            new 商品名(名前, "よみ"),
                            new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度),
                            new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                    new 単価(new 金額(800))).商品コード().値();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
