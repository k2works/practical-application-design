package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.基準日程;
import com.example.productionmanagement.master.domain.工程の基準;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.標準工程の設定;
import com.example.productionmanagement.master.domain.標準工程の選択肢;
import com.example.productionmanagement.master.domain.標準段取時間;
import com.example.productionmanagement.master.domain.段取の基準;
import com.example.productionmanagement.master.domain.設備;
import com.example.productionmanagement.master.domain.設備候補;
import com.example.productionmanagement.master.domain.金型コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.IntStream;

/** 標準工程の画面で入力された値。工程ごとの項目は、画面の行の順に並ぶ。順番が空の工程は使わない。 */
public record 標準工程の入力(
        Integer version, List<String> process, List<String> order, List<String> capacity, List<String> setup,
        List<String> mold, List<String> machine) {

    public 標準工程の入力 {
        version = Objects.requireNonNullElse(version, 0);
        process = List.copyOf(Objects.requireNonNullElse(process, List.of()));
        order = List.copyOf(Objects.requireNonNullElse(order, List.of()));
        capacity = List.copyOf(Objects.requireNonNullElse(capacity, List.of()));
        setup = List.copyOf(Objects.requireNonNullElse(setup, List.of()));
        mold = List.copyOf(Objects.requireNonNullElse(mold, List.of()));
        machine = List.copyOf(Objects.requireNonNullElse(machine, List.of()));
    }

    標準工程の設定 設定(標準工程の選択肢 選択肢) {
        Map<Integer, 工程の基準> 並び = new TreeMap<>();
        IntStream.range(0, process.size()).filter(行 -> !値(order, 行).isEmpty()).forEach(行 -> {
            if (並び.put(整数にする(値(order, 行), "工程の順番"), 基準(行, 選択肢)) != null) {
                throw 順番の誤り();
            }
        });
        if (!List.copyOf(並び.keySet()).equals(IntStream.rangeClosed(1, 並び.size()).boxed().toList())) {
            throw 順番の誤り();
        }
        return new 標準工程の設定(List.copyOf(並び.values()));
    }

    /** 送られなかった項目は、空とみなす。 */
    static String 値(List<String> 項目, int 行) {
        return 行 >= 0 && 行 < 項目.size() ? 項目.get(行).strip() : "";
    }

    private 工程の基準 基準(int 行, 標準工程の選択肢 選択肢) {
        工程コード 工程 = new 工程コード(値(process, 行));
        String 加工数 = 値(capacity, 行);
        String 時間 = 値(setup, 行);
        String 金型 = 値(mold, 行);
        return new 工程の基準(工程, 候補(工程, 選択肢),
                加工数.isEmpty() ? null : new 基準日程(整数にする(加工数, "1 日の加工数")),
                new 段取の基準(金型.isEmpty() ? null : new 金型コード(金型),
                        時間.isEmpty() ? null : new 標準段取時間(整数にする(時間, "標準段取時間"))));
    }

    private 設備候補 候補(工程コード 工程, 標準工程の選択肢 選択肢) {
        return new 設備候補(選択肢.設備().工程の設備(工程).値().stream().map(設備::コード)
                .filter(コード -> machine.contains(コード.値())).toList());
    }

    private static int 整数にする(String 入力, String 項目名) {
        try {
            return Integer.parseInt(入力);
        } catch (NumberFormatException 例外) {
            throw (業務ルール違反) new 業務ルール違反(項目名 + "は、整数で入力してください").initCause(例外);
        }
    }

    private static 業務ルール違反 順番の誤り() {
        return new 業務ルール違反("工程の順番は、1 から続けて、重ならないように入力してください");
    }
}
