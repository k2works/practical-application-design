package com.example.productionmanagement.inventory.application;

import com.example.productionmanagement.master.domain.取引のある製品;
import com.example.productionmanagement.master.domain.受注した製品の照会;
import com.example.productionmanagement.master.domain.製品の対応;
import com.example.productionmanagement.master.domain.製品の対応リポジトリ;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.master.domain.顧客一覧;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 顧客と取引のある製品。受注した製品と、顧客別の製品コードを付けた製品。 */
@Service
public class 顧客の製品 {

    private final 顧客リポジトリ 顧客の保管庫;
    private final 製品の対応リポジトリ 対応の保管庫;
    private final 受注した製品の照会 受注の照会;

    public 顧客の製品(顧客リポジトリ 顧客の保管庫, 製品の対応リポジトリ 対応の保管庫, 受注した製品の照会 受注の照会) {
        this.顧客の保管庫 = 顧客の保管庫;
        this.対応の保管庫 = 対応の保管庫;
        this.受注の照会 = 受注の照会;
    }

    @Transactional(readOnly = true)
    public 顧客一覧 顧客() {
        return 顧客の保管庫.すべての顧客();
    }

    @Transactional(readOnly = true)
    public 取引のある製品 取引のある製品(顧客コード 顧客) {
        return new 取引のある製品(Stream.concat(
                受注の照会.受注した製品(顧客).値().stream(),
                対応の保管庫.顧客の対応(顧客).値().stream().map(製品の対応::製品)).distinct().toList());
    }
}
