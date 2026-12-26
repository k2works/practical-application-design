package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.重複の候補がある;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客の窓口;
import com.example.salesmanagement.shared.顧客の表示;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** EC 注文へ、顧客の登録と照会を答える。共有の窓口を、顧客のコンテキストで満たす。 */
@Component
public class 顧客の窓口の受け口 implements 顧客の窓口 {

    private final 顧客の登録 登録;
    private final 顧客リポジトリ 顧客一覧;

    public 顧客の窓口の受け口(顧客の登録 登録, 顧客リポジトリ 顧客一覧) {
        this.登録 = 登録;
        this.顧客一覧 = 顧客一覧;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean 実在する(顧客番号 顧客) {
        return 顧客一覧.顧客番号で探す(顧客).isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public Stream<顧客番号> 電話で探す(String 電話番号) {
        return 顧客一覧.同じ識別の顧客を探す(new 顧客識別(new 電話番号(電話番号), null)).顧客番号の一覧().map(顧客番号::new);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<顧客の表示> 表示(顧客番号 顧客) {
        return 顧客一覧.顧客番号で探す(顧客).map(見つけた -> new 顧客の表示(顧客, 見つけた.顧客名().値(),
                顧客一覧.読みを探す(顧客).orElse(""),
                Optional.ofNullable(見つけた.識別().電話番号()).map(電話番号::伏せた表示).orElse("")));
    }

    @Override
    @Transactional
    public 顧客番号 登録する(String 氏名, String 電話番号, boolean 案内を希望) {
        try {
            return 登録.登録する(new 顧客名(氏名), new 顧客識別(new 電話番号(電話番号), null), 案内を希望 ? 案内可否.可 : 案内可否.不可)
                    .顧客番号();
        } catch (重複の候補がある 重複) {
            // 顧客の登録画面の案内（会員番号を入れて登録する）は、EC の統合の画面ではできないので、言い換える。
            throw new 業務ルール違反("同じ電話番号の顧客がいます。同一人物なら、候補の顧客に統合してください", 重複);
        }
    }
}
