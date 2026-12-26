package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.shared.顧客の窓口;
import com.example.salesmanagement.shared.顧客の表示;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Optional;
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
    public Optional<顧客の表示> 表示(顧客番号 顧客) {
        return 顧客一覧.顧客番号で探す(顧客).map(見つけた -> new 顧客の表示(顧客, 見つけた.顧客名().値(),
                Optional.ofNullable(見つけた.識別().電話番号()).map(電話番号::伏せた表示).orElse("")));
    }

    @Override
    @Transactional
    public 顧客番号 登録する(String 氏名, String 電話番号, boolean 案内を希望) {
        return 登録.登録する(new 顧客名(氏名), new 顧客識別(new 電話番号(電話番号), null), 案内を希望 ? 案内可否.可 : 案内可否.不可)
                .顧客番号();
    }
}
