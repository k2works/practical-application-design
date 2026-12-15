package com.example.salesmanagement.retail.datasource;

import com.example.salesmanagement.shared.最終来店日の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** 店頭販売の記録から、顧客の最終来店日を調べる。 */
@Repository
public class 最終来店日データソース implements 最終来店日の照会 {

    private final 店頭販売Mapper mapper;

    public 最終来店日データソース(店頭販売Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Optional<LocalDate> 照会する(顧客番号 顧客番号) {
        return Optional.ofNullable(mapper.最終来店日(顧客番号.値()));
    }
}
