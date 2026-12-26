package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.sales.domain.受注の内容;
import com.example.productionmanagement.sales.domain.明細の内容一覧;
import com.example.productionmanagement.sales.domain.確かめた重複;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.springframework.util.MultiValueMap;

/** 受注登録の画面で入力された値。送られなかった項目は、空として扱う。 */
public record 受注の入力(String customer, String destination, List<明細の入力行> lines, List<String> acknowledged) {

    public 受注の入力 {
        lines = List.copyOf(lines);
        acknowledged = List.copyOf(acknowledged);
    }

    /** 同じ名前の項目を、並んだ順に行へ組み立てる。何も入力していない行は除く。 */
    static 受注の入力 読む(MultiValueMap<String, String> 項目) {
        int 行数 = Stream.of("product", "quantity", "deliveryDate")
                .mapToInt(名前 -> 並び(項目, 名前).size()).max().orElse(0);
        List<明細の入力行> 行 = IntStream.range(0, 行数)
                .mapToObj(番目 -> new 明細の入力行(値(項目, "product", 番目), 値(項目, "quantity", 番目),
                        値(項目, "deliveryDate", 番目)))
                .filter(明細の入力行::入力がある).toList();
        return new 受注の入力(値(項目, "customer", 0), 値(項目, "destination", 0),
                行.isEmpty() ? List.of(明細の入力行.空) : 行,
                項目.containsKey("confirm") ? 並び(項目, "acknowledged") : List.of());
    }

    受注の入力 行を足す() {
        return new 受注の入力(customer, destination,
                Stream.concat(lines.stream(), Stream.of(明細の入力行.空)).limit(明細の内容一覧.行数の上限).toList(),
                acknowledged);
    }

    /** 画面から使う。 */
    public boolean isExtendable() {
        return lines.size() < 明細の内容一覧.行数の上限;
    }

    顧客コード 顧客コード() {
        return new 顧客コード(customer);
    }

    確かめた重複 確かめた重複() {
        return new 確かめた重複(acknowledged);
    }

    受注の内容 内容(製品一覧 選べる製品) {
        return new 受注の内容(納品先番号(), new 明細の内容一覧(IntStream.rangeClosed(1, lines.size())
                .mapToObj(行番号 -> 明細の内容一覧.行を確かめる(行番号, () -> lines.get(行番号 - 1).内容(選べる製品)))
                .toList()));
    }

    /** 選んでいなければ、どの納品先にも当たらない番号にする。 */
    private int 納品先番号() {
        return destination.matches("\\d{1,5}") ? Integer.parseInt(destination) : 0;
    }

    private static List<String> 並び(MultiValueMap<String, String> 項目, String 名前) {
        return 項目.getOrDefault(名前, List.of());
    }

    private static String 値(MultiValueMap<String, String> 項目, String 名前, int 番目) {
        List<String> 値 = 並び(項目, 名前);
        return 番目 < 値.size() ? 値.get(番目) : "";
    }
}
