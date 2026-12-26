package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.ロット工程;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 登録済みの完了の実績。工程が終わったかどうかは、状態として持たず、ここから導く。 */
@ValueObject
public record 工程実績一覧(List<工程実績> 値) {

    private static final int 最初の工順 = 1;

    public 工程実績一覧 {
        値 = List.copyOf(値);
    }

    public Optional<工程実績> 完了(ロット番号 ロット, int 工順) {
        return 値.stream().filter(実績 -> 実績.ロット().equals(ロット) && 実績.工順() == 工順).findFirst();
    }

    public 工程の進み 進み(生産ロット ロット, int 工順) {
        if (完了(ロット.番号(), 工順).isPresent()) {
            return 工程の進み.完了;
        }
        return 工順 == 最初の工順 || 完了(ロット.番号(), 工順 - 1).isPresent() ? 工程の進み.着手できる : 工程の進み.前工程未完了;
    }

    /** その日に予定のある、確定済みのロットの工程。 */
    public 生産指示一覧 生産指示(ロット一覧 ロット, LocalDate 日) {
        return new 生産指示一覧(ロット.確定済().値().stream()
                .flatMap(一つ -> 一つ.工程().値().stream()
                        .filter(工程 -> 日.equals(工程.予定().予定日()))
                        .map(工程 -> 生産指示.作る(一つ, 工程, 進み(一つ, 工程.工順()))))
                .sorted(Comparator.comparing((生産指示 指示) -> 指示.予定().設備().値())
                        .thenComparing(指示 -> 指示.予定().段取順()))
                .toList());
    }

    /** 確定済みのロットの、1 つの工程。 */
    public Optional<生産指示> 工程の指示(生産ロット ロット, int 工順) {
        return new ロット一覧(List.of(ロット)).確定済().値().stream()
                .flatMap(一つ -> 一つ.工程().選ぶ(工順).stream())
                .map(工程 -> 生産指示.作る(ロット, 工程, 進み(ロット, 工順)))
                .findFirst();
    }

    /** 工程の完了を受け付ける。受け付けられないときは、理由を示して断る。 */
    public 工程実績 完了する(生産ロット ロット, int 工順, 完了の内容 内容, 実績の証 証) {
        ロット工程 工程 = ロット.工程().選ぶ(工順).orElseThrow(() -> new 業務ルール違反("工程を選び直してください"));
        順番どおりであることを確かめる(進み(ロット, 工順));
        段取時間を確かめる(工程, 内容);
        加工数を確かめる(期待数量(ロット, 工順), 内容);
        return new 工程実績(証.番号(), ロット.番号(), 工順, 証.日時(), 内容);
    }

    /** 最初の工程はロット数量、次からは前の工程の加工数を引き継ぐ。 */
    private int 期待数量(生産ロット ロット, int 工順) {
        return 完了(ロット.番号(), 工順 - 1).map(前 -> 前.内容().加工数().値()).orElseGet(ロット::数量);
    }

    private static void 順番どおりであることを確かめる(工程の進み 進み) {
        if (進み == 工程の進み.完了) {
            throw new 登録済み("この工程の完了は、すでに登録されています");
        }
        if (進み == 工程の進み.前工程未完了) {
            throw new 業務ルール違反("前の工程が完了していないので、登録できません");
        }
    }

    private static void 段取時間を確かめる(ロット工程 工程, 完了の内容 内容) {
        boolean 記録する = 工程.工程コード().段取時間を記録する();
        if (記録する && 内容.段取時間() == null) {
            throw new 業務ルール違反("段取時間を入力してください");
        }
        if (!記録する && 内容.段取時間() != null) {
            throw new 業務ルール違反("段取時間は、プレス加工だけに入力できます");
        }
    }

    /** 多いときの確認は Bolt 12、少ないときの理由は Bolt 13 で足す。 */
    private static void 加工数を確かめる(int 期待数量, 完了の内容 内容) {
        if (内容.加工数().値() != 期待数量) {
            throw new 業務ルール違反("加工数が予定の " + 期待数量 + " 個と違います。違う数の登録は、まだできません");
        }
    }
}
