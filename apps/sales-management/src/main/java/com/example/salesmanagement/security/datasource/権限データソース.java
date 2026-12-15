package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.security.domain.役割操作権限;
import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.security.domain.操作の集まり;
import com.example.salesmanagement.security.domain.権限設定リポジトリ;
import com.example.salesmanagement.shared.操作者の提供;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/**
 * 役割と操作の対応のデータソース。
 */
@Repository
public class 権限データソース implements 権限設定リポジトリ {

    private final 権限Mapper mapper;

    private final 操作者の提供 操作者;

    public 権限データソース(権限Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public void 役割の操作を残す(役割 役割, 操作の集まり 許す操作) {
        mapper.役割の操作を消す(役割.名称());
        許す操作.forEach(操作 -> mapper.役割の操作を足す(役割.名称(), 操作.name(), 操作者.ログインID()));
    }

    @Override
    public 役割操作権限 役割操作権限を読む() {
        return new 役割操作権限(mapper.対応を読む().stream().collect(Collectors.groupingBy(
                行 -> 役割.名称から(行.役割()),
                Collectors.mapping(行 -> 操作.valueOf(行.操作()), Collectors.toSet()))));
    }
}
