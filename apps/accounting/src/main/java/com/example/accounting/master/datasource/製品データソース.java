package com.example.accounting.master.datasource;

import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.更新の競合;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.製品;
import com.example.accounting.master.domain.製品の一覧;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.master.domain.製品コードの重複;
import com.example.accounting.master.domain.製品リポジトリ;
import com.example.accounting.master.domain.製品系列;
import com.example.accounting.master.domain.製品系列の一覧;
import com.example.accounting.master.domain.製品系列コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 製品のデータソース。
 */
@Repository
public class 製品データソース implements 製品リポジトリ {

    private final 製品Mapper mapper;

    public 製品データソース(製品Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 製品の一覧 すべての製品() {
        return new 製品の一覧(mapper.すべての製品().stream().map(製品データソース::製品にする).toList());
    }

    @Override
    public 製品系列の一覧 すべての系列() {
        return new 製品系列の一覧(mapper.すべての系列().stream()
                .map(行 -> new 製品系列(new 製品系列コード(行.製品系列コード()), new マスタ名(行.製品系列名())))
                .toList());
    }

    @Override
    public void 新しい系列を残す(製品系列 系列, 操作者 操作者) {
        try {
            mapper.系列を足す(系列.コード().値(), 系列.名称().値(), 操作者.ログインID());
        } catch (DuplicateKeyException e) {
            throw new 業務ルール違反("ほかの人が同時に製品系列を追加しました。もう一度登録してください。", e);
        }
    }

    @Override
    public void 新しい製品を残す(製品 製品, 操作者 操作者) {
        try {
            mapper.製品を足す(行にする(製品), 操作者.ログインID());
        } catch (DuplicateKeyException e) {
            throw new 製品コードの重複(製品.コード(), e);
        }
    }

    @Override
    public Optional<Integer> 版を読む(製品コード コード) {
        return Optional.ofNullable(mapper.版を読む(コード.値()));
    }

    @Override
    public void 変更を残す(製品 対象, int 版, 操作者 操作者) {
        if (mapper.製品を変える(行にする(対象), 版, 操作者.ログインID()) == 0) {
            throw new 更新の競合();
        }
    }

    private static 製品の行 行にする(製品 製品) {
        return new 製品の行(製品.コード().値(), 製品.名称().値(), 製品.系列().値(),
                製品.既定の税区分().map(税区分コード::値).orElse(null), 製品.有効());
    }

    private static 製品 製品にする(製品の行 行) {
        return new 製品(
                new 製品コード(行.製品コード()),
                new マスタ名(行.製品名()),
                new 製品系列コード(行.製品系列コード()),
                Optional.ofNullable(行.課税取引コード()).map(税区分コード::new),
                行.有効());
    }
}
