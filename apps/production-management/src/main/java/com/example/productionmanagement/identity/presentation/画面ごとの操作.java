package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.操作;
import java.util.List;
import org.springframework.http.HttpMethod;

/** URL と操作の対応（NFR-S-10）。画面を足すときは、ここに 1 行ずつ足す。書いていない URL は、誰も使えない。 */
record 画面ごとの操作(HttpMethod 方式, 操作 許す操作, List<String> 場所) {

    static final List<画面ごとの操作> 対応表 = List.of(
            開く(操作.受注の登録, "/orders/new", "/imports"),
            送る(操作.受注の登録, "/orders", "/imports", "/imports/check"),
            開く(操作.受注の参照, "/orders", "/orders/*/*"),
            開く(操作.受注の変更, "/orders/*/*/change"),
            送る(操作.受注の変更, "/orders/*/*/change", "/orders/*/*/cancel"),
            開く(操作.受注残の参照, "/order-balance"),
            開く(操作.在庫の引当, "/order-balance/*"),
            送る(操作.計画の作成, "/order-balance/*/lots"),
            送る(操作.在庫の引当, "/order-balance/*/allocations", "/order-balance/*/releases"),
            開く(操作.計画の作成, "/production-plans", "/production-plans/*",
                    "/production-plans/*/versions/*"),
            送る(操作.計画の作成, "/production-lots", "/production-lots/*/schedule",
                    "/production-lots/*/cancel", "/production-lots/*/remainder-cancel",
                    "/production-lots/*/remainder-split",
                    "/production-lots/*/remainder-continue"),
            送る(操作.計画の確定, "/production-plans/*/confirm"),
            開く(操作.計画の作成, "/setup-orders/*"),
            送る(操作.計画の作成, "/setup-orders/*"),
            開く(操作.生産指示の参照, "/work-instructions", "/work-instructions/*",
                    "/work-instructions/*/print"),
            開く(操作.実績の入力, "/production-lots/*/results/*",
                    "/production-lots/*/results/*/corrections/*"),
            送る(操作.実績の入力, "/production-lots/*/results/*", "/production-lots/*/results/*/start",
                    "/production-lots/*/results/*/start-cancel",
                    "/production-lots/*/results/*/corrections/*"),
            開く(操作.検査の登録, "/inspections", "/production-lots/*/inspection"),
            送る(操作.検査の登録, "/production-lots/*/inspection"),
            開く(操作.不合格の処置, "/dispositions"),
            送る(操作.不合格の処置, "/production-lots/*/discard", "/production-lots/*/rework"),
            開く(操作.製品在庫の参照, "/stocks", "/stocks/print"),
            開く(操作.棚卸, "/stocktakings", "/stocktakings/*"),
            送る(操作.棚卸, "/stocktakings", "/stocktakings/*"),
            開く(操作.導入時の移行, "/stocks/opening", "/orders/opening"),
            送る(操作.導入時の移行, "/stocks/opening", "/orders/opening"),
            開く(操作.出荷の指示, "/shipping-instructions", "/shipping-instructions/*/*",
                    "/shipments/*/delivery-note"),
            送る(操作.出荷の指示, "/shipping-instructions/*/*", "/shipments/*/cancel"),
            開く(操作.納品実績の登録, "/deliveries", "/deliveries/*"),
            送る(操作.納品実績の登録, "/deliveries/*", "/deliveries/*/delay-reason"),
            開く(操作.進捗の参照, "/progress", "/progress/daily-report", "/progress/lots/*"),
            開く(操作.不良の参照, "/defects"),
            送る(操作.不良の記録, "/defects"),
            開く(操作.原価データの出力, "/exports"),
            送る(操作.原価データの出力, "/exports"),
            開く(操作.技能の参照, "/skills", "/skills/*", "/ojt", "/ojt/*"),
            送る(操作.技能の記録, "/skills", "/skills/levels", "/skills/*/standard",
                    "/ojt", "/ojt/*/cancel", "/ojt/*/records", "/ojt/*/records/*/cancel"),
            開く(操作.指標の参照, "/indicators"),
            開く(操作.製品の参照, "/masters/products"),
            開く(操作.製品の登録, "/masters/products/new", "/masters/products/import", "/masters/products/*/edit",
                    "/masters/products/*/routing"),
            送る(操作.製品の登録, "/masters/products", "/masters/products/*", "/masters/products/*/*"),
            開く(操作.工程と設備の登録, "/masters/processes", "/masters/processes/new", "/masters/processes/*/edit",
                    "/masters/machines", "/masters/machines/new", "/masters/machines/*/edit"),
            送る(操作.工程と設備の登録, "/masters/processes", "/masters/processes/*",
                    "/masters/machines", "/masters/machines/*", "/masters/machines/*/*"),
            開く(操作.顧客の登録, "/masters/customers", "/masters/customers/new", "/masters/customers/*/edit",
                    "/masters/customers/*/destinations/new", "/masters/customers/*/destinations/*/edit",
                    "/masters/customers/*/products"),
            送る(操作.顧客の登録, "/masters/customers", "/masters/customers/*", "/masters/customers/*/destinations",
                    "/masters/customers/*/destinations/*", "/masters/customers/*/products",
                    "/masters/customers/*/products/remove"),
            開く(操作.資材の管理, "/materials", "/materials/structures", "/materials/requirements",
                    "/materials/orders", "/materials/orders/*/print",
                    "/materials/stocks"),
            送る(操作.資材の管理, "/materials", "/materials/structures/*", "/materials/structures/*/remove",
                    "/materials/orders", "/materials/orders/*/cancel",
                    "/materials/orders/*/receipts", "/materials/stocks/*"),
            開く(操作.販売予測の取込, "/demand/forecasts"),
            送る(操作.販売予測の取込, "/demand/forecasts"),
            開く(操作.需要計画の管理, "/demand/plans", "/demand/capacity"),
            送る(操作.需要計画の管理, "/demand/plans/*/*"),
            開く(操作.金型案件の参照, "/die-cases", "/die-cases/*"),
            送る(操作.金型案件の受付, "/die-cases", "/die-cases/*/specification-start", "/die-cases/*/cancel"),
            送る(操作.仕様の確定, "/die-cases/*/specification"),
            送る(操作.設計変更の記録, "/die-cases/*/changes"),
            送る(操作.工程の予定, "/die-cases/*/plans/*"),
            送る(操作.設計の実績, "/die-cases/*/design-result", "/die-cases/*/design-result/cancel"),
            送る(操作.工程の実績, "/die-cases/*/results/*", "/die-cases/*/results/*/cancel"),
            送る(操作.試作の確認, "/die-cases/*/trial"),
            送る(操作.金型の台帳登録, "/die-cases/*/die"),
            送る(操作.量産への移行, "/die-cases/*/production"),
            開く(操作.利用者の管理, "/users", "/users/new", "/users/*/edit"),
            送る(操作.利用者の管理, "/users", "/users/*", "/users/*/*"));

    private static 画面ごとの操作 開く(操作 許す操作, String... 場所) {
        return new 画面ごとの操作(HttpMethod.GET, 許す操作, List.of(場所));
    }

    private static 画面ごとの操作 送る(操作 許す操作, String... 場所) {
        return new 画面ごとの操作(HttpMethod.POST, 許す操作, List.of(場所));
    }
}
