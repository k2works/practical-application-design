package com.example.productionmanagement.inventory.presentation;

import com.example.productionmanagement.inventory.domain.棚卸明細;
import com.example.productionmanagement.inventory.domain.棚卸明細一覧;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import org.springframework.util.MultiValueMap;

/** 棚卸の画面から送る内容。同じ位置の値が、1 つの製品。 */
public record 棚卸の入力(String version, List<String> product, List<String> counted, List<String> reason) {

    public 棚卸の入力 {
        product = List.copyOf(Objects.requireNonNullElse(product, List.of()));
        counted = List.copyOf(Objects.requireNonNullElse(counted, List.of()));
        reason = List.copyOf(Objects.requireNonNullElse(reason, List.of()));
    }

    /** 区切り文字で値が分かれないように、送られた値をそのまま受け取る。 */
    static 棚卸の入力 読む(MultiValueMap<String, String> 値) {
        return new 棚卸の入力(値.getFirst("version"), 値.get("product"), 値.get("counted"), 値.get("reason"));
    }

    棚卸明細一覧 明細() {
        return new 棚卸明細一覧(IntStream.range(0, product.size())
                .mapToObj(位置 -> new 棚卸明細(new 製品コード(product.get(位置)), 0,
                        数(値(counted, 位置)), 値(reason, 位置)))
                .toList());
    }

    int 版() {
        Integer 番号 = 数(Objects.requireNonNullElse(version, ""));
        return 番号 == null ? -1 : 番号;
    }

    private static String 値(List<String> 一覧, int 位置) {
        return 位置 < 一覧.size() ? 一覧.get(位置).strip() : "";
    }

    private static Integer 数(String 文字) {
        if (文字.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(文字);
        } catch (NumberFormatException _) {
            throw new 業務ルール違反("実在庫数は、整数で入力してください");
        }
    }
}
