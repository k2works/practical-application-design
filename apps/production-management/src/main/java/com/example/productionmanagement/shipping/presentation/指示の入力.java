package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.List;
import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.shipping.domain.指示の内容;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** 出荷の指示として、画面から送られた値。 */
public record 指示の入力(String request, String shipDate, String late, List<String> others) {

    public 指示の入力 {
        request = Objects.requireNonNullElse(request, "");
        shipDate = Objects.requireNonNullElse(shipDate, "");
        late = Objects.requireNonNullElse(late, "");
        others = others == null ? List.of() : List.copyOf(others);
    }

    static 指示の入力 既定(LocalDate 出荷日) {
        return new 指示の入力(UUID.randomUUID().toString(), 出荷日.toString(), "", List.of());
    }

    /** 断ったときは何も記録していないので、要求の番号を新しくする。遅れの承知は、日を直すかもしれないので外す。 */
    指示の入力 入れ直す() {
        return new 指示の入力(UUID.randomUUID().toString(), shipDate, "", others);
    }

    指示の内容 内容() {
        return new 指示の内容(new 入力の文字列("出荷日", shipDate).日付(), !late.isEmpty(), 確定要求ID.読む(request));
    }

    /** 一緒に出荷する明細。「受注番号/行」で届く。 */
    List<受注明細番号> 一緒の明細() {
        return others.stream().map(指示の入力::番号にする).toList();
    }

    private static 受注明細番号 番号にする(String 値) {
        String[] 部分 = 値.split("/", 2);
        if (部分.length != 2 || !部分[1].matches("\\d{1,9}")) {
            throw new 業務ルール違反("受注明細を選び直してください");
        }
        return new 受注明細番号(new 受注番号(部分[0]), Integer.parseInt(部分[1]));
    }
}
