package com.example.salesmanagement.security.presentation;

import com.example.salesmanagement.security.domain.操作;
import java.util.List;
import org.springframework.http.HttpMethod;

/**
 * URL と、使うために必要な操作。ここにない URL は拒否する（ADR-014）。
 */
final class 画面の権限 {

    static final List<要求の権限> 一覧 = List.of(
            get("/retail-sales", 操作.店頭販売),
            get("/api/v1/products", 操作.店頭販売),
            post("/api/v1/retail-sales", 操作.店頭販売),
            post("/api/v1/retail-sales/preview", 操作.店頭販売),
            post("/api/v1/retail-sales/backfill", 操作.後入力),
            get("/retail-sales/backfill", 操作.後入力),
            post("/retail-sales/backfill", 操作.後入力),
            post("/retail-sales/backfill/customer-check", 操作.後入力),
            get("/retail-sales/cancel", 操作.販売の取消),
            post("/retail-sales/cancel", 操作.販売の取消),
            get("/customers/**", 操作.顧客),
            get("/proposals", 操作.提案),
            get("/api/v1/proposals", 操作.提案),
            post("/proposals", 操作.提案),
            post("/proposals/**", 操作.提案),
            post("/api/v1/proposals/**", 操作.提案),
            post("/api/v1/proposals", 操作.提案),
            get("/campaigns", 操作.案内),
            get("/campaigns/drafts", 操作.案内),
            get("/campaigns/labels", 操作.案内),
            post("/campaigns/drafts", 操作.案内),
            post("/campaigns/drafts/*/discard", 操作.案内),
            get("/products/**", 操作.商品の管理),
            post("/customers", 操作.顧客),
            post("/customers/*/guidance", 操作.顧客),
            post("/customers/*/gifts", 操作.顧客),
            post("/customers/*/gifts/*", 操作.顧客),
            post("/customers/*/gifts/*/disable", 操作.顧客),
            post("/customers/*/gifts/*/enable", 操作.顧客),
            post("/products", 操作.商品の管理),
            post("/products/**", 操作.商品の管理),
            get("/gift-sets/**", 操作.商品の管理),
            post("/gift-sets", 操作.商品の管理),
            post("/gift-sets/*", 操作.商品の管理),
            get("/stock/arrivals/new", 操作.入荷の記録),
            post("/stock/arrivals", 操作.入荷の記録),
            get("/stock/allocations/**", 操作.引当と出庫),
            post("/stock/allocations", 操作.引当と出庫),
            post("/stock/allocations/**", 操作.引当と出庫),
            get("/stock/productions/new", 操作.補充入庫),
            post("/stock/productions", 操作.補充入庫),
            get("/stock/inventory", 操作.在庫照会),
            get("/stock/expiry-alerts", 操作.期限の通知),
            post("/stock/expiry-alerts/**", 操作.期限の通知),
            get("/stock/expiry-thresholds", 操作.期限閾値の設定),
            post("/stock/expiry-thresholds", 操作.期限閾値の設定),
            get("/product-plans", 操作.商品企画),
            get("/product-plans/*", 操作.商品企画),
            post("/product-plans", 操作.商品企画),
            post("/product-plans/*/adopt", 操作.商品企画),
            post("/product-plans/*/reject", 操作.商品企画),
            post("/product-plans/*/store-evaluation", 操作.商品企画),
            post("/product-plans/*/lots", 操作.商品企画),
            post("/product-plans/*/product", 操作.商品企画),
            post("/product-plans/*/gift-set", 操作.商品企画),
            get("/product-plans/*/photos/*", 操作.商品企画),
            get("/sales-responses", 操作.販売反応),
            get("/sales-responses/*", 操作.販売反応),
            post("/sales-responses/*/decision", 操作.販売反応),
            get("/ec-orders", 操作.EC注文),
            get("/ec-product-mappings", 操作.EC注文),
            post("/ec-product-mappings", 操作.EC注文),
            get("/ec-customers", 操作.顧客統合),
            get("/ec-customers/*", 操作.顧客統合),
            post("/ec-customers/*/preview", 操作.顧客統合),
        post("/ec-customers/*/match", 操作.顧客統合),
            post("/ec-customers/*/new", 操作.顧客統合),
            post("/ec-customers/*/unmatch", 操作.顧客統合),
            get("/ec-shipments", 操作.EC出荷),
            post("/ec-shipments/allocate", 操作.EC出荷),
            post("/ec-shipments/*/instruct", 操作.EC出荷),
            post("/ec-shipments/*/handled", 操作.EC出荷),
            get("/ec-deliveries", 操作.EC出荷),
            post("/ec-deliveries/requests.csv", 操作.EC出荷),
            post("/ec-deliveries/*/ship", 操作.EC出荷),
            post("/ec-deliveries/*/confirm", 操作.EC出荷),
            post("/ec-deliveries/*/correct", 操作.EC出荷),
            get("/prototypes", 操作.試作の記録),
            post("/prototypes/*", 操作.試作の記録),
            get("/stock/stocktakes/**", 操作.棚卸),
            post("/stock/stocktakes", 操作.棚卸),
            post("/stock/stocktakes/**", 操作.棚卸),
            get("/sales-dashboard", 操作.売上の参照),
            get("/api/v1/sales/**", 操作.売上の参照),
            get("/api/v1/audit-logs/**", 操作.監査ログの参照),
            get("/api/v1/audit-logs", 操作.監査ログの参照),
            get("/users/**", 操作.利用者の管理),
            post("/users/**", 操作.利用者の管理),
            get("/permissions", 操作.利用者の管理),
            post("/permissions", 操作.利用者の管理),
            get("/audit-logs", 操作.監査ログの参照));

    private 画面の権限() {
    }

    private static 要求の権限 get(String パス, 操作 操作) {
        return new 要求の権限(HttpMethod.GET, パス, 操作);
    }

    private static 要求の権限 post(String パス, 操作 操作) {
        return new 要求の権限(HttpMethod.POST, パス, 操作);
    }

    record 要求の権限(HttpMethod 方式, String パス, 操作 操作) {
    }
}
