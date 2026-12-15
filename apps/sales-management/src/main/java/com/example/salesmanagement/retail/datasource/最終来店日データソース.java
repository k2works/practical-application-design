package com.example.salesmanagement.retail.datasource;

import com.example.salesmanagement.shared.最終来店日の照会;
import com.example.salesmanagement.shared.最終来店日の集まり;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** 店頭販売の記録から、顧客の最終来店日を 1 回の照会で調べる。 */
@Repository
public class 最終来店日データソース implements 最終来店日の照会 {

    private final 店頭販売Mapper mapper;

    public 最終来店日データソース(店頭販売Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 最終来店日の集まり 照会する(List<顧客番号> 顧客番号の一覧) {
        if (顧客番号の一覧.isEmpty()) {
            return new 最終来店日の集まり(Map.of());
        }
        return new 最終来店日の集まり(mapper.最終来店日(顧客番号の一覧.stream().map(顧客番号::値).toList()).stream()
                .collect(Collectors.toMap(行 -> new 顧客番号(行.顧客コード()), 最終来店日の行::最終来店日)));
    }
}
