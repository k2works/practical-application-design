package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.変更履歴;
import com.example.salesmanagement.security.domain.変更履歴リポジトリ;
import org.springframework.stereotype.Repository;

@Repository
public class 変更履歴データソース implements 変更履歴リポジトリ {

    private final 変更履歴Mapper mapper;

    public 変更履歴データソース(変更履歴Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void 記録する(変更履歴 履歴) {
        mapper.追記する(履歴);
    }
}
