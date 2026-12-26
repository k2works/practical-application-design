package com.example.salesmanagement.ecorder.presentation;

import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDateTime;
import java.util.List;

/**
 * EC から受け取る注文の形（製品に依存しない共通の形。決定 F2）。個人情報を含むので、文字列表現（ログ）に出さない。
 */
record 受信した注文(
        String orderNumber, LocalDateTime orderedAt, String shippingAddress, 顧客 customer, List<明細> lines) {

    record 顧客(String name, String email, String phone, boolean consent) {
    }

    record 明細(String productCode, int quantity, long amount) {
    }

    EC注文の内容 内容にする() {
        if (customer == null || lines == null) {
            throw new 業務ルール違反("顧客と明細は必須です");
        }
        EC顧客 ec顧客 = EC顧客.作る(customer.name(), customer.email(), customer.phone(), customer.consent());
        List<EC注文明細> 明細一覧 = lines.stream()
                .map(行 -> EC注文明細.作る(行.productCode(), 行.quantity(), 行.amount())).toList();
        return EC注文の内容.作る(orderedAt, shippingAddress, ec顧客, 明細一覧);
    }

    @Override
    public String toString() {
        return "受信した注文(個人情報は出さない)";
    }
}
