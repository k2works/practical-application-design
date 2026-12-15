package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.security.domain.役割操作権限;
import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.security.domain.権限設定リポジトリ;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/**
 * 役割と操作の対応のデータソース。
 */
@Repository
public class 権限データソース implements 権限設定リポジトリ {

    private final 権限Mapper mapper;

    public 権限データソース(権限Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 役割操作権限 役割操作権限を読む() {
        return new 役割操作権限(mapper.対応を読む().stream().collect(Collectors.groupingBy(
                行 -> 役割.名称から(行.役割()),
                Collectors.mapping(行 -> 操作.valueOf(行.操作()), Collectors.toSet()))));
    }
}
