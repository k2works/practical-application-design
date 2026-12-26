package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.ロットの計画;
import com.example.productionmanagement.planning.domain.対応受注明細;
import com.example.productionmanagement.planning.domain.対応受注明細一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/** 作るロットとして、画面から送られた値。quantities は、受注明細（受注番号/行）ごとの、このロットで作る数。 */
public record ロットの入力(String request, Map<String, String> quantities, String forecast) {

    private static final String 数の項目 = "quantity:";
    private static final String 数の形 = "\\d{0,6}";

    public ロットの入力 {
        quantities = Map.copyOf(quantities);
        forecast = Objects.requireNonNullElse(forecast, "");
    }

    static ロットの入力 初めて() {
        return new ロットの入力(UUID.randomUUID().toString(), Map.of(), "");
    }

    static ロットの入力 読む(Map<String, String> 送られた値) {
        return new ロットの入力(送られた値.getOrDefault("request", ""), 送られた値.entrySet().stream()
                .filter(項目 -> 項目.getKey().startsWith(数の項目))
                .collect(Collectors.toMap(項目 -> 項目.getKey().substring(数の項目.length()), Map.Entry::getValue)),
                送られた値.get("forecast"));
    }

    /** 断ったときは何も記録していないので、要求の番号を新しくする。 */
    ロットの入力 入れ直す() {
        return new ロットの入力(UUID.randomUUID().toString(), quantities, forecast);
    }

    ロットの計画 計画(製品コード 製品) {
        return new ロットの計画(製品, new 対応受注明細一覧(quantities.entrySet().stream()
                .map(項目 -> new 対応受注明細(引当の入力.番号を読む(項目.getKey()), 数を読む(項目.getValue())))
                .filter(対応 -> 対応.対応数量() > 0).toList()), 数を読む(forecast));
    }

    確定要求ID 要求() {
        return 確定要求ID.読む(request);
    }

    /** 空欄は 0 とみなす。 */
    private static int 数を読む(String 入力) {
        if (!入力.strip().matches(数の形)) {
            throw new 業務ルール違反("ロットで作る数は、0〜999,999 の整数で入力してください");
        }
        return Integer.parseInt("0" + 入力.strip());
    }
}
