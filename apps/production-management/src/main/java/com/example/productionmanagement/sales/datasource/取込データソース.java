package com.example.productionmanagement.sales.datasource;

import java.time.LocalDateTime;
import com.example.productionmanagement.master.domain.顧客側製品コード;
import com.example.productionmanagement.sales.domain.取込済みの行;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.sales.domain.取込の履歴一覧;
import com.example.productionmanagement.sales.domain.取込の明細;
import com.example.productionmanagement.sales.domain.取込の結果;
import com.example.productionmanagement.sales.domain.取込リポジトリ;
import com.example.productionmanagement.sales.domain.取込済みの行一覧;
import com.example.productionmanagement.sales.domain.取込番号;
import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.発注ファイル取込;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.stereotype.Repository;

/** 発注ファイル取込のデータソース。 */
@Repository
public class 取込データソース implements 取込リポジトリ {

    private static final String 取込の採番コード = "IMPORT";

    private final 取込Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 取込データソース(取込Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 取込番号 取込番号を採番する(LocalDate 今日) {
        return new 取込番号(発番.発番する(取込の採番コード, 今日));
    }

    @Override
    public void 顧客を押さえる(顧客コード 顧客) {
        mapper.顧客を押さえる(顧客.値());
    }

    @Override
    public Optional<取込の結果> 要求の取込(確定要求ID 要求) {
        return Optional.ofNullable(mapper.要求の取込(要求.値()));
    }

    @Override
    public boolean 取込済み(顧客コード 顧客, String ハッシュ) {
        return mapper.取込済み(顧客.値(), ハッシュ);
    }

    @Override
    public boolean 発注日の取込がある(顧客コード 顧客, LocalDate 発注日) {
        return mapper.発注日の取込がある(顧客.値(), 発注日);
    }

    @Override
    public 取込済みの行一覧 取込済みの行(顧客コード 顧客, LocalDate 発注日) {
        return new 取込済みの行一覧(mapper.取込済みの行(顧客.値(), 発注日).stream()
                .map(行 -> new 取込済みの行(new 顧客側製品コード(行.コード()), 行.数量()))
                .toList());
    }

    @Override
    public boolean 登録する(発注ファイル取込 取込, 受注 受注, List<取込の明細> 明細) {
        String 登録者 = 操作者.ログインID();
        if (mapper.取込を登録する(取込, 登録者) == 0) {
            return false;
        }
        mapper.受注を登録する(受注, 取込, 登録者);
        IntStream.range(0, 明細.size()).forEach(位置 ->
                mapper.明細を登録する(受注, 受注.明細().値().get(位置), 明細.get(位置), 登録者));
        return true;
    }

    @Override
    public 取込の履歴一覧 履歴(顧客コード 顧客) {
        return new 取込の履歴一覧(mapper.履歴(顧客.値()));
    }

    @Override
    public boolean 取込がある(LocalDateTime 以後) {
        return mapper.取込がある(以後);
    }
}
