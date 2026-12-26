package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.inventory.domain.在庫引当;
import com.example.productionmanagement.inventory.domain.引当の割り当て一覧;
import com.example.productionmanagement.inventory.domain.引当の希望;
import com.example.productionmanagement.inventory.domain.引当の希望一覧;
import com.example.productionmanagement.inventory.domain.引当の残り;
import com.example.productionmanagement.inventory.domain.引当の残り一覧;
import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.引当契機;
import com.example.productionmanagement.inventory.domain.製品在庫;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.引当の選択;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.計画中の数一覧;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注残;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品在庫を、受注明細の割り当て待ちの数に引き当てる。どこかで断ると、すべて元に戻る。 */
@Service
public class 在庫の引当 {

    private final 受注リポジトリ 受注の保管庫;
    private final 製品在庫リポジトリ 在庫の保管庫;
    private final 生産ロットリポジトリ ロットの保管庫;
    private final Clock 時計;

    public 在庫の引当(受注リポジトリ 受注の保管庫, 製品在庫リポジトリ 在庫の保管庫, 生産ロットリポジトリ ロットの保管庫,
            Clock 時計) {
        this.受注の保管庫 = 受注の保管庫;
        this.在庫の保管庫 = 在庫の保管庫;
        this.ロットの保管庫 = ロットの保管庫;
        this.時計 = 時計;
    }

    /** 受注明細、在庫の順に押さえてから数えるので、2 人が同時に引き当てても、受注の数も在庫の数も超えない。 */
    @Transactional
    public void 引き当てる(引当の選択 選択) {
        受注残 選んだ明細 = new 受注残(選択.明細().値().stream().map(番号 -> 押さえて読む(番号, 選択.製品())).toList());
        if (受付済み(選択)) {
            return;
        }
        選んだ明細.値().forEach(受注明細::引き当てられることを確かめる);
        引当の割り当て一覧 割り当て = 在庫の保管庫.押さえて探す(選択.製品()).すべてに割り当てる(希望(選んだ明細));
        LocalDateTime 今 = LocalDateTime.now(時計);
        選んだ明細.値().forEach(明細 -> 記録する(選択, 明細, 割り当て.先の割り当て(引当先(明細.番号())), 今));
    }

    @Transactional
    public void 取り消す(製品コード 製品, 受注明細番号 番号) {
        受注明細 明細 = 押さえて読む(番号, 製品);
        明細.引当を取り消せることを確かめる();
        引当の残り一覧 引当 = 在庫の保管庫.引当の内訳(引当先(番号));
        if (引当.値().isEmpty()) {
            throw new 登録済み("この受注明細の引当は、すでに取り消しています");
        }
        LocalDateTime 今 = LocalDateTime.now(時計);
        引当.値().forEach(残り -> {
            製品在庫 取消後の在庫 = 在庫の保管庫.押さえて読む(残り.鍵(), 今.toLocalDate()).引当を解く(残り.数());
            在庫の保管庫.引当の取消を記録する(new 引当の残り(残り.引当(), 取消後の在庫.鍵(), 残り.数()), 今);
        });
        割り当てを反映する(明細);
    }

    private 受注明細 押さえて読む(受注明細番号 番号, 製品コード 製品) {
        return 受注の保管庫.押さえて読む(番号).filter(明細 -> 明細.製品コード().equals(製品))
                .orElseThrow(() -> new 業務ルール違反("受注明細を選び直してください"));
    }

    /** どの受注明細にも 1 つは引当が残るので、1 つめの番号だけを調べれば、送り直しと分かる。 */
    private boolean 受付済み(引当の選択 選択) {
        long 記録済みの数 = 選択.明細().値().stream()
                .filter(番号 -> 在庫の保管庫.引当を記録済み(選択.引当の要求(番号, 0))).count();
        if (記録済みの数 > 0 && 記録済みの数 < 選択.明細().値().size()) {
            throw 登録済み.違う内容();
        }
        return 記録済みの数 > 0;
    }

    private 引当の希望一覧 希望(受注残 選んだ明細) {
        計画中の数一覧 計画中 = ロットの保管庫.受注明細ごとの計画中の数();
        return new 引当の希望一覧(選んだ明細.値().stream().sorted(Comparator.comparing(受注明細::納期))
                .map(明細 -> new 引当の希望(引当先(明細.番号()),
                        明細.割り当て待ちの数(
                        在庫の保管庫.引当数(引当先(明細.番号())), 計画中.数(明細.番号()))))
                .toList());
    }

    private void 記録する(引当の選択 選択, 受注明細 明細, 引当の割り当て一覧 割り当て, LocalDateTime 今) {
        IntStream.range(0, 割り当て.値().size()).forEach(順番 -> 在庫の保管庫.引当を記録する(new 在庫引当(
                割り当て.値().get(順番), 引当契機.手動, 選択.引当の要求(明細.番号(), 順番), 今)));
        割り当てを反映する(明細);
    }

    private void 割り当てを反映する(受注明細 明細) {
        受注明細 反映後 = 明細.割り当てを反映する(在庫の保管庫.引当数(引当先(明細.番号())),
                ロットの保管庫.受注明細ごとの計画中の数().数(明細.番号()));
        if (!反映後.equals(明細)) {
            受注の保管庫.状態を保存する(反映後);
        }
    }

    private static 引当先 引当先(受注明細番号 番号) {
        return new 引当先(番号.受注番号().値(), 番号.行番号());
    }
}
