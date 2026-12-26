package com.example.productionmanagement.planning.domain;

import java.util.stream.Stream;
import java.util.Optional;
import java.util.Objects;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 計画の版の中身。ロット番号と工順の順に並ぶ。 */
@ValueObject
public record 計画行一覧(List<計画行> 値) {

    public 計画行一覧 {
        値 = List.copyOf(値);
    }

    boolean 含まない(ロット番号 ロット, int 工順) {
        return 値.stream().noneMatch(行 -> 行.ロット番号().equals(ロット) && 行.工順() == 工順);
    }

    /** 前の版の行と比べた違い。同じ工程は、ロット番号と工順で見分ける。 */
    計画差分 差分(計画行一覧 前) {
        Stream<計画差分の行> 今の行 = 値.stream().flatMap(行 -> 前.同じ工程(行)
                .map(元 -> 比べる(元, 行))
                .orElseGet(() -> Stream.of(new 計画差分の行(差分区分.追加, null, 行))));
        Stream<計画差分の行> 消えた行 = 前.値.stream()
                .filter(元 -> 同じ工程(元).isEmpty())
                .map(元 -> new 計画差分の行(差分区分.削除, 元, null));
        return new 計画差分(Stream.concat(今の行, 消えた行).toList());
    }

    private Optional<計画行> 同じ工程(計画行 相手) {
        return 値.stream()
                .filter(行 -> 行.ロット番号().equals(相手.ロット番号()) && 行.工順() == 相手.工順())
                .findFirst();
    }

    private static Stream<計画差分の行> 比べる(計画行 前, 計画行 後) {
        if (前.equals(後)) {
            return Stream.empty();
        }
        return Stream.of(new 計画差分の行(違いの区分(前.予定(), 後.予定()), 前, 後));
    }

    private static 差分区分 違いの区分(工程の予定 前, 工程の予定 後) {
        if (!Objects.equals(前.予定日(), 後.予定日()) || !Objects.equals(前.設備(), 後.設備())) {
            return 差分区分.予定日変更;
        }
        return Objects.equals(前.段取順(), 後.段取順()) ? 差分区分.数量変更 : 差分区分.段取順変更;
    }

    public int ロット数() {
        return (int) 値.stream().map(計画行::ロット番号).distinct().count();
    }
}
