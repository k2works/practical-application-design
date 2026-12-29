package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.planning.domain.ロット工程;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 登録済みの完了の実績。工程が終わったかどうかは、状態として持たず、ここから導く。 */
@ValueObject
public record 工程実績一覧(List<工程の記録> 値) {

    private static final int 最初の工順 = 1;

    public 工程実績一覧 {
        値 = List.copyOf(値);
    }

    public Optional<工程実績> 完了(ロット番号 ロット, int 工順) {
        return 完了の行(ロット, 工順).filter(実績 -> !実績.手直し()).reduce((前, 後) -> 後.合わせる(前));
    }

    /** いちばん後の手直しの完了。工程の加工数には足さない。 */
    public Optional<工程実績> 手直しの完了(ロット番号 ロット, int 工順) {
        return 完了の行(ロット, 工順).filter(工程実績::手直し).reduce((前, 後) -> 後);
    }

    Stream<工程実績> 完了の行(ロット番号 ロット, int 工順) {
        return 記録(ロット, 工順).filter(工程実績.class::isInstance).map(工程実績.class::cast);
    }

    public boolean 良品がある(ロット番号 ロット, int 工順) {
        return 完了(ロット, 工順).filter(実績 -> 実績.内容().加工数().値() > 0).isPresent();
    }

    /** 完了していない工程の着手は、取り消せる。 */
    public void 着手を取り消せることを確かめる(ロット番号 ロット, int 工順) {
        if (!着手済(ロット, 工順) || 完了の行(ロット, 工順).findAny().isPresent()) {
            throw new 業務ルール違反("この工程には、取り消せる着手がありません");
        }
    }

    /** この工程の着手を除いても、ロットに記録が残るかどうか。 */
    public boolean 着手を除いても記録がある(ロット番号 ロット, int 工順) {
        return 値.stream().anyMatch(一つ -> 一つ.ロット().equals(ロット) && 一つ.工順() != 工順);
    }

    public 工程の進み 進み(生産ロット ロット, int 工順) {
        if (ロット.手直し中(工順)) {
            return 工程の進み.手直し中;
        }
        if (続行中(ロット, 工順)) {
            return 工程の進み.続行中;
        }
        if (完了(ロット.番号(), 工順).isPresent()) {
            return 終わった工程の進み(ロット, 工順);
        }
        if (着手済(ロット.番号(), 工順)) {
            return 工程の進み.仕掛;
        }
        return 前が終わった(ロット, 工順) ? 工程の進み.着手できる : 工程の進み.前工程未完了;
    }

    private 工程の進み 終わった工程の進み(生産ロット ロット, int 工順) {
        return 残数(ロット, 工順) > 0 ? 工程の進み.一部完了 : 工程の進み.完了;
    }

    private boolean 前が終わった(生産ロット ロット, int 工順) {
        return 工順 == 最初の工順 || 良品がある(ロット.番号(), 工順 - 1) && !続行中(ロット, 工順 - 1);
    }

    /** 予定の数に足りない分。残りを分けたロットは、ロット数量まで作れていれば足りている。 */
    public int 残数(生産ロット ロット, int 工順) {
        return 完了(ロット.番号(), 工順)
                .map(実績 -> Math.max(0,
                        Math.min(期待数量(ロット, 工順), ロット.数量()) - 実績.内容().加工数().値()))
                .orElse(0);
    }

    /** 残りを続行できるのは、いちばん後に完了した一部完了の工程で、後の工程が始まっていないときだけ。 */
    public Optional<Integer> 続行できる工順(生産ロット ロット) {
        return ロット.工程().値().stream()
                .map(ロット工程::工順)
                .filter(工順 -> 完了(ロット.番号(), 工順).isPresent())
                .reduce((前, 後) -> 後)
                .filter(工順 -> !続行中(ロット, 工順) && 残数(ロット, 工順) > 0 && !始まっている(ロット.番号(), 工順 + 1));
    }

    /** いま登録する予定の数。続行している工程では、残りの数。 */
    public int 登録する予定の数(生産ロット ロット, int 工順) {
        if (ロット.手直し中(工順)) {
            return ロット.手直しの数(工順);
        }
        return 続行中(ロット, 工順) ? 残数(ロット, 工順) : 期待数量(ロット, 工順);
    }

    private static boolean 続行中(生産ロット ロット, int 工順) {
        return ロット.工程().選ぶ(工順).map(ロット工程::続行).orElse(false);
    }

    private boolean 始まっている(ロット番号 ロット, int 工順) {
        return 記録(ロット, 工順).findAny().isPresent();
    }

    private Stream<工程の記録> 記録(ロット番号 ロット, int 工順) {
        return 値.stream().filter(一つ -> 一つ.ロット().equals(ロット) && 一つ.工順() == 工順);
    }

    private boolean 着手済(ロット番号 ロット, int 工順) {
        return 記録(ロット, 工順).anyMatch(工程の着手.class::isInstance);
    }

    /** 同じ要求で記録した着手。送り直しを見分ける。 */
    public boolean 着手した要求である(ロット番号 ロット, int 工順, 確定要求ID 要求) {
        return 記録(ロット, 工順)
                .anyMatch(一つ -> 一つ instanceof 工程の着手 着手 && 着手.要求().equals(要求));
    }

    /** 着手を受け付ける。始められないときは、理由を示して断る。 */
    public 工程の着手 着手する(生産ロット ロット, 工程の着手 着手) {
        int 工順 = 着手.工順();
        工程を確かめる(ロット, 工順);
        順番どおりであることを確かめる(進み(ロット, 工順));
        if (着手済(ロット.番号(), 工順)) {
            throw new 登録済み("この工程の着手は、すでに記録されています");
        }
        return 着手;
    }

    private static void 工程を確かめる(生産ロット ロット, int 工順) {
        if (ロット.工程().選ぶ(工順).isEmpty()) {
            throw new 業務ルール違反("工程を選び直してください");
        }
    }

    /** その日に予定のある、確定済みのロットの工程。 */
    public 生産指示一覧 生産指示(ロット一覧 ロット, LocalDate 日) {
        return new 生産指示一覧(ロット.確定済().値().stream()
                .flatMap(一つ -> 一つ.工程().値().stream()
                        .filter(工程 -> 日.equals(工程.予定().予定日()) || 一つ.手直し中(工程.工順()))
                        .map(工程 -> 指示を作る(一つ, 工程)))
                .sorted(Comparator.comparing((生産指示 指示) -> 指示.予定().設備().値())
                        .thenComparing(指示 -> 指示.予定().段取順()))
                .toList());
    }

    /** その日より前の予定で、まだ終わっていない工程。手直し中は、その日の指示に出るので含めない。 */
    public 生産指示一覧 残っている指示(ロット一覧 ロット, LocalDate 日) {
        return new 生産指示一覧(ロット.確定済().値().stream()
                .flatMap(一つ -> 一つ.工程().値().stream()
                        .filter(工程 -> 工程.予定().予定日() != null && 工程.予定().予定日().isBefore(日))
                        .filter(工程 -> !一つ.手直し中(工程.工順()) && !進み(一つ, 工程.工順()).終わった())
                        .map(工程 -> 指示を作る(一つ, 工程)))
                .sorted(Comparator.comparing((生産指示 指示) -> 指示.予定().予定日())
                        .thenComparing(指示 -> 指示.予定().設備().値())
                        .thenComparing(指示 -> 指示.予定().段取順()))
                .toList());
    }

    /** 確定済みのロットの、1 つの工程。 */
    public Optional<生産指示> 工程の指示(生産ロット ロット, int 工順) {
        return new ロット一覧(List.of(ロット)).確定済().値().stream()
                .flatMap(一つ -> 一つ.工程().選ぶ(工順).stream())
                .map(工程 -> 指示を作る(ロット, 工程))
                .findFirst();
    }

    private 生産指示 指示を作る(生産ロット ロット, ロット工程 工程) {
        int 工順 = 工程.工順();
        boolean 前が一部完了 = 工順 != 最初の工順 && 完了(ロット.番号(), 工順 - 1).isPresent()
                && 進み(ロット, 工順 - 1) == 工程の進み.一部完了;
        return 生産指示.作る(ロット, 工程, 進み(ロット, 工順), 
                new 指示の数(指示の残数(ロット, 工順), 期待数量(ロット, 工順), 前が一部完了));
    }

    /** 指示に出す残りの数。手直し中は、手直しの数。 */
    private int 指示の残数(生産ロット ロット, int 工順) {
        return ロット.手直し中(工順) ? ロット.手直しの数(工順) : 残数(ロット, 工順);
    }

    /** 工程の完了を受け付ける。受け付けられないときは、理由を示して断る。 */
    public 工程実績 完了する(生産ロット ロット, int 工順, 完了の内容 内容, 実績の証 証) {
        工程を確かめる(ロット, 工順);
        順番どおりであることを確かめる(進み(ロット, 工順));
        加工数を確かめる(登録する予定の数(ロット, 工順), 内容);
        if (ロット.手直し中(工順) && 内容.加工数().値() == 0) {
            throw new 業務ルール違反("手直しの 0 個の完了は、登録できません");
        }
        if (ロット.手直し中(工順) && 内容.加工数().値() > ロット.手直しの数(工順)) {
            throw new 業務ルール違反("手直しの数より多くは、登録できません");
        }
        return new 工程実績(証.番号(), ロット.番号(), 工順, 証.日時(), 内容, ロット.手直し中(工順));
    }

    /** 予定より多い数は、超えた分が見込在庫になることを確かめてから登録する。 */
    public void 超過を確かめる(生産ロット ロット, int 工順, 完了の内容 内容, boolean 超過を承知) {
        int 期待 = 登録する予定の数(ロット, 工順);
        if (内容.加工数().値() > 期待 && !超過を承知) {
            throw new 超過の確認待ち(期待, 内容.加工数().値() - 期待);
        }
    }

    /** 最初の工程はロット数量、次からは前の工程の加工数を引き継ぐ。 */
    public int 期待数量(生産ロット ロット, int 工順) {
        return 完了(ロット.番号(), 工順 - 1).map(前 -> 前.内容().加工数().値()).orElseGet(ロット::数量);
    }

    private static void 順番どおりであることを確かめる(工程の進み 進み) {
        if (進み.終わった()) {
            throw new 登録済み("この工程の完了は、すでに登録されています");
        }
        if (進み == 工程の進み.前工程未完了) {
            throw new 業務ルール違反("前の工程が完了していないので、登録できません");
        }
    }

    /** 予定より少ないときは理由が要り、少なくないときは理由を付けない。 */
    static void 加工数を確かめる(int 期待数量, 完了の内容 内容) {
        int 数 = 内容.加工数().値();
        if (数 < 期待数量 && 内容.理由() == null) {
            throw new 不足理由の確認待ち(期待数量, 期待数量 - 数);
        }
        if (数 >= 期待数量 && 内容.理由() != null) {
            throw new 業務ルール違反("不足の理由は、加工数が予定より少ないときだけ選びます");
        }
    }
}
