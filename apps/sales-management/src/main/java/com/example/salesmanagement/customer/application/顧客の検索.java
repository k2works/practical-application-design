package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.customer.domain.顧客の一覧;
import com.example.salesmanagement.customer.domain.顧客の検索語;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.shared.最終来店日の照会;
import com.example.salesmanagement.shared.最終来店日の集まり;
import java.util.List;
import java.util.stream.StreamSupport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 顧客を特定する（US-08）。見つかった顧客は、表示したものとして閲覧を監査に残す。 */
@Service
public class 顧客の検索 {

    private final 顧客リポジトリ 顧客一覧;
    private final 最終来店日の照会 来店日;
    private final 顧客の閲覧の記録 閲覧;

    public 顧客の検索(顧客リポジトリ 顧客一覧, 最終来店日の照会 来店日, 顧客の閲覧の記録 閲覧) {
        this.顧客一覧 = 顧客一覧;
        this.来店日 = 来店日;
        this.閲覧 = 閲覧;
    }

    @Transactional
    public 検索結果 探す(顧客の検索語 検索語) {
        顧客の一覧 見つかった = 顧客一覧.探す(検索語);
        閲覧.検索の候補として表示した(見つかった);
        List<顧客> 顧客たち = StreamSupport.stream(見つかった.spliterator(), false).toList();
        最終来店日の集まり 来店日の集まり = 来店日.照会する(顧客たち.stream().map(顧客::顧客番号).toList());
        return new 検索結果(顧客たち.stream()
                .map(顧客 -> new 検索された顧客(顧客, 来店日の集まり.顧客の(顧客.顧客番号()).orElse(null)))
                .toList());
    }
}
