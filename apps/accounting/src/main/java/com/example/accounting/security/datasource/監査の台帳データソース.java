package com.example.accounting.security.datasource;

import com.example.accounting.security.domain.監査の一件;
import com.example.accounting.security.domain.監査の一覧;
import com.example.accounting.security.domain.監査の検索条件;
import com.example.accounting.security.domain.監査の記録の台帳;
import com.example.accounting.shared.記録の内容;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * 監査の記録の台帳のデータソース。
 */
@Repository
public class 監査の台帳データソース implements 監査の記録の台帳 {

    private static final JsonMapper json = JsonMapper.builder().build();

    private final 監査ログ照会Mapper mapper;

    public 監査の台帳データソース(監査ログ照会Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 監査の一覧 探す(監査の検索条件 条件, int 読み飛ばす件数, int 件数) {
        return 一覧にする(mapper.一覧(指定にする(条件), 件数, 読み飛ばす件数));
    }

    @Override
    public 監査の一覧 すべて探す(監査の検索条件 条件) {
        return 一覧にする(mapper.一覧(指定にする(条件), null, 0));
    }

    @Override
    public int 数える(監査の検索条件 条件) {
        return mapper.件数(指定にする(条件));
    }

    @Override
    public Optional<監査の一件> 番号で探す(int 番号) {
        return Optional.ofNullable(mapper.一件(番号)).map(this::一件にする);
    }

    private 監査の一覧 一覧にする(List<監査の一件の行> 行) {
        return new 監査の一覧(行.stream().map(this::一件にする).toList());
    }

    /** 終了日は、その日の終わりまでを含める。 */
    private static 監査の検索の指定 指定にする(監査の検索条件 条件) {
        return new 監査の検索の指定(
                条件.開始日().map(LocalDate::atStartOfDay).orElse(null),
                条件.終了日().map(日 -> 日.plusDays(1).atStartOfDay()).orElse(null),
                条件.ログインID().orElse(null),
                条件.操作().map(Enum::name).orElse(null),
                条件.対象().orElse(null),
                条件.対象().map(値 -> "%" + 値.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%").orElse(null));
    }

    private 監査の一件 一件にする(監査の一件の行 行) {
        return new 監査の一件(行.id(), 行.at(), 行.loginId(), 行.operation(), 行.result(),
                Objects.toString(行.table(), ""), Objects.toString(行.key(), ""), Objects.toString(行.note(), ""),
                内容にする(行.before()), 内容にする(行.after()));
    }

    private Optional<記録の内容> 内容にする(String 文字列) {
        return Optional.ofNullable(文字列)
                .map(値 -> new 記録の内容(json.readValue(値, new TypeReference<Map<String, String>>() { })));
    }
}
