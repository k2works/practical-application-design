package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.下書きの変更;
import com.example.accounting.journal.application.版のある下書き;
import com.example.accounting.journal.application.仕訳に使う科目の照会;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.presentation.確認の明細.確認の名称;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

/**
 * 確認の内容の組み立て。
 * 仕訳の明細を、画面の名称で出せる形にする。
 */
@Component
class 確認の内容の組み立て {

    private final 下書きの変更 下書き;
    private final 仕訳に使う科目の照会 照会;

    確認の内容の組み立て(下書きの変更 下書き, 仕訳に使う科目の照会 照会) {
        this.下書き = 下書き;
        this.照会 = 照会;
    }

    List<確認の下書き> 組み立てる(List<一覧の行の表示> 対象) {
        確認の名称 名称 = 名称();
        return 対象.stream()
                .map(行 -> 読む(行, 名称))
                .toList();
    }

    private 確認の下書き 読む(一覧の行の表示 行, 確認の名称 名称) {
        版のある下書き 読んだ = 下書き.読む(new 仕訳ID(行.id()));
        return new 確認の下書き(行, 読んだ.版(), 明細(読んだ.下書き().内容(), 名称));
    }

    List<確認の明細> 明細(仕訳の内容 内容) {
        return 明細(内容, 名称());
    }

    private static List<確認の明細> 明細(仕訳の内容 内容, 確認の名称 名称) {
        return 画面の明細.内容から作る(内容).stream().map(一つ -> 確認の明細.画面の明細から作る(一つ, 名称)).toList();
    }

    private 確認の名称 名称() {
        return new 確認の名称(
                引く(照会.すべての科目().値().stream().map(科目の選択肢::科目から作る), 科目の選択肢::code, 科目の選択肢::label),
                引く(照会.選べる税区分().値().stream().map(選択肢::税区分から作る), 選択肢::code, 選択肢::label),
                引く(照会.すべての取引先().値().stream().map(選択肢::取引先から作る), 選択肢::code, 選択肢::label),
                引く(照会.すべての製品().値().stream().map(製品の選択肢::製品から作る), 製品の選択肢::code, 製品の選択肢::label));
    }

    private static <T> UnaryOperator<String> 引く(
            Stream<T> 候補, Function<T, String> コード, Function<T, String> 名称) {
        return 確認の名称.引く(候補.collect(Collectors.toMap(コード, 名称)));
    }
}
