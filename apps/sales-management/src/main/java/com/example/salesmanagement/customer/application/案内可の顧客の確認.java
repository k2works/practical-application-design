package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.shared.案内可の顧客;
import com.example.salesmanagement.shared.案内可の顧客の集まり;
import com.example.salesmanagement.shared.案内可の顧客の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** 候補の顧客のうち、案内可の顧客だけを答える。案内可の判定は、ここの 1 か所だけにする（ADR-017）。 */
@Service
public class 案内可の顧客の確認 implements 案内可の顧客の照会 {

    private final 顧客リポジトリ 顧客一覧;

    public 案内可の顧客の確認(顧客リポジトリ 顧客一覧) {
        this.顧客一覧 = 顧客一覧;
    }

    @Override
    public 案内可の顧客の集まり 絞る(List<顧客番号> 候補) {
        return new 案内可の顧客の集まり(顧客一覧.案内可の顧客を探す(候補).顧客().stream()
                .map(顧客 -> new 案内可の顧客(顧客.顧客番号(), 顧客.顧客名().値(), 電話番号(顧客)))
                .toList());
    }

    private static String 電話番号(顧客 顧客) {
        return Optional.ofNullable(顧客.識別().電話番号()).map(電話番号::値).orElse(null);
    }
}
