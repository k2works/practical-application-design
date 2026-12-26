package com.example.productionmanagement.planning.domain;

import java.util.stream.Stream;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/** 生産ロットの並び。 */
@ValueObject
public record ロット一覧(List<生産ロット> 値) {

    public ロット一覧 {
        値 = List.copyOf(値);
    }

    /** 1 つでも工程が対象週に入るロット。 */
    public ロット一覧 週のロット(対象週 週) {
        return new ロット一覧(値.stream().filter(ロット -> ロット.工程().週に入る(週)).toList());
    }

    /** まだ確定していないロット。 */
    public ロット一覧 計画中() {
        return new ロット一覧(値.stream().filter(ロット -> ロット.状態() == 生産ロット状態.計画).toList());
    }

    /** まだ含まれていないロットを足す。 */
    public ロット一覧 合わせる(ロット一覧 足す) {
        return new ロット一覧(Stream.concat(
                値.stream(), 足す.値.stream().filter(一つ -> 値.stream().noneMatch(済 -> 済.番号().equals(一つ.番号()))))
                .toList());
    }

    /** 計画を確定し、現場に出したロット。 */
    public ロット一覧 確定済() {
        return new ロット一覧(値.stream().filter(ロット -> ロット.状態() != 生産ロット状態.計画 && ロット.状態() != 生産ロット状態.取消).toList());
    }

    public ロット一覧 納期超過(出荷期限一覧 期限) {
        return new ロット一覧(値.stream().filter(ロット -> ロット.納期を超える(期限)).toList());
    }

    public boolean 対応する(受注明細番号 番号) {
        return 値.stream().anyMatch(ロット -> ロット.対応().値().stream().anyMatch(一つ -> 一つ.番号().equals(番号)));
    }

    /** 納期を超える予定は、承知したうえでなければ確定しない。 */
    public void 納期超過がないことを確かめる(出荷期限一覧 期限) {
        ロット一覧 超過 = 納期超過(期限);
        if (!超過.空()) {
            throw new 業務ルール違反(超過.番号の並び() + " は、予定が出荷日を超えます。予定を直すか、"
                    + "営業に納期の調整を依頼して「納期超過を承知して確定する」を選んでください");
        }
    }

    /** その日にその設備で行う作業を、段取順に並べる。 */
    public 段取の並び 段取の並び(LocalDate 日, 設備コード 設備) {
        return new 段取の並び(値.stream()
                .flatMap(ロット -> ロット.工程().値().stream()
                        .filter(一工程 -> 日.equals(一工程.予定().予定日()) && 設備.equals(一工程.予定().設備())
                                && 一工程.予定().段取順() != null)
                        .map(一工程 -> 段取の行.作る(ロット, 一工程)))
                .sorted(Comparator.comparing((段取の行 行) -> 行.予定().段取順()))
                .toList());
    }

    public boolean 空() {
        return 値.isEmpty();
    }

    ロット一覧 予定がそろわない() {
        return new ロット一覧(値.stream().filter(ロット -> !ロット.工程().予定がそろっている()).toList());
    }

    String 番号の並び() {
        return 値.stream().map(ロット -> ロット.番号().値()).collect(Collectors.joining("、"));
    }

    /** 対象週に入る工程を、計画の版に載せる形にする。 */
    計画行一覧 計画行(対象週 週) {
        return new 計画行一覧(値.stream()
                .flatMap(ロット -> ロット.工程().値().stream()
                        .filter(一工程 -> 一工程.予定().週に入る(週))
                        .map(一工程 -> new 計画行(ロット.番号(), 一工程.工順(), ロット.数量(), 一工程.予定())))
                .toList());
    }
}
