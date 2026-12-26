package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.master.domain.設備一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットの工程。工順に並ぶ。 */
@ValueObject
public record ロット工程一覧(List<ロット工程> 値) {

    public ロット工程一覧 {
        値 = List.copyOf(値);
    }

    /** 標準工程の並びを写す。 */
    static ロット工程一覧 作る(標準工程 標準工程) {
        List<工程コード> 並び = 標準工程.値();
        return new ロット工程一覧(IntStream.range(0, 並び.size())
                .mapToObj(位置 -> new ロット工程(位置 + 1, 並び.get(位置), 工程の予定.未定))
                .toList());
    }

    ロット工程一覧 予定する(ロットの予定 予定, 工程一覧 工程, 設備一覧 設備) {
        設備を割り当てられることを確かめる(予定, 工程, 設備);
        ロット工程一覧 予定した工程 = new ロット工程一覧(値.stream()
                .map(一工程 -> 一工程.予定を(予定.工順の(一工程.工順())))
                .toList());
        予定した工程.順番どおりであることを確かめる(工程);
        return 予定した工程;
    }

    /** その工程の予定日の上限。後の工程の予定日が決まっていればその日、なければ出荷期限。 */
    public LocalDate 予定日の上限(int 工順, LocalDate 期限) {
        return 値.stream()
                .filter(一工程 -> 一工程.工順() > 工順)
                .map(一工程 -> 一工程.予定().予定日())
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(期限);
    }

    /** 期限より後の予定がある。仕上は最後なので、仕上も間に合わない。 */
    boolean 超える(LocalDate 期限) {
        return 値.stream().map(一工程 -> 一工程.予定().予定日()).filter(Objects::nonNull)
                .anyMatch(日 -> 日.isAfter(期限));
    }

    public boolean 予定がそろっている() {
        return 値.stream().allMatch(一工程 -> 一工程.予定().そろっている());
    }

    public Optional<ロット工程> 選ぶ(int 工順) {
        return 値.stream().filter(一工程 -> 一工程.工順() == 工順).findFirst();
    }

    boolean 最後である(int 工順) {
        return 値.getLast().工順() == 工順;
    }

    boolean 週に入る(対象週 週) {
        return 値.stream().anyMatch(一工程 -> 一工程.予定().週に入る(週));
    }

    ロット工程一覧 最後の工程を手直しにする(int 数) {
        return new ロット工程一覧(値.stream()
                .map(一工程 -> 一工程.手直し数を(最後である(一工程.工順()) ? 数 : 一工程.手直し数()))
                .toList());
    }

    /** 検査の不合格で、手直しに戻したことがある。 */
    public boolean 手直しがある() {
        return 値.stream().anyMatch(一工程 -> 一工程.手直し数() > 0);
    }

    ロット工程一覧 続行にする(int 続ける工順) {
        return new ロット工程一覧(値.stream()
                .map(一工程 -> 一工程.続行を(一工程.続行() || 一工程.工順() == 続ける工順))
                .toList());
    }

    /** 完了を登録した工程の、続行の印を外す。 */
    ロット工程一覧 続行を閉じる(int 閉じる工順) {
        return new ロット工程一覧(値.stream()
                .map(一工程 -> 一工程.続行を(一工程.続行() && 一工程.工順() != 閉じる工順))
                .toList());
    }

    ロット工程一覧 続行をすべて閉じる() {
        return new ロット工程一覧(値.stream().map(一工程 -> 一工程.続行を(false)).toList());
    }

    public boolean 続行中() {
        return 値.stream().anyMatch(ロット工程::続行);
    }

    boolean 最後の工程が続行中() {
        return 値.getLast().続行();
    }

    ロット工程一覧 予定を外す() {
        return new ロット工程一覧(値.stream()
                .map(一工程 -> new ロット工程(一工程.工順(), 一工程.工程コード(), 工程の予定.未定))
                .toList());
    }

    void 終わった工程を変えないことを確かめる(ロットの予定 予定, 完了工順 終わった工順) {
        if (値.stream().filter(一工程 -> 終わった工順.含む(一工程.工順()))
                .anyMatch(一工程 -> !予定.工順の(一工程.工順()).equals(一工程.予定()))) {
            throw new 業務ルール違反("完了した工程の予定は、変えられません");
        }
    }

    boolean 残っている(LocalDate より前, 完了工順 終わった工順) {
        return 値.stream().filter(一工程 -> !終わった工順.含む(一工程.工順()))
                .map(一工程 -> 一工程.予定().予定日()).filter(Objects::nonNull)
                .anyMatch(日 -> 日.isBefore(より前));
    }

    private void 設備を割り当てられることを確かめる(ロットの予定 予定, 工程一覧 工程, 設備一覧 設備) {
        値.stream()
                .filter(一工程 -> !一工程.割り当てられる(予定.工順の(一工程.工順()).設備(), 設備))
                .findFirst()
                .ifPresent(一工程 -> {
                    throw new 業務ルール違反(工程.名称(一工程.工程コード()) + "の設備を選び直してください");
                });
    }

    /** 予定日の決まった工程を隣どうしで比べる。間に未定の工程があっても、前後の順番は守る。 */
    private void 順番どおりであることを確かめる(工程一覧 工程) {
        List<ロット工程> 決まった工程 = 値.stream().filter(一工程 -> 一工程.予定().予定日() != null).toList();
        IntStream.range(1, 決まった工程.size())
                .filter(位置 -> 決まった工程.get(位置).予定().予定日().isBefore(決まった工程.get(位置 - 1).予定().予定日()))
                .findFirst()
                .ifPresent(位置 -> {
                    throw new 業務ルール違反(工程.名称(決まった工程.get(位置).工程コード()) + "の予定日は、"
                            + 工程.名称(決まった工程.get(位置 - 1).工程コード()) + "の予定日より前にできません");
                });
    }
}
