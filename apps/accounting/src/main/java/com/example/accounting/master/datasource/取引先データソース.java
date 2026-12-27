package com.example.accounting.master.datasource;

import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先の一覧;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.取引先コードの重複;
import com.example.accounting.master.domain.取引先リポジトリ;
import com.example.accounting.master.domain.取引先区分;
import com.example.accounting.master.domain.更新の競合;
import com.example.accounting.master.domain.登録番号;
import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 取引先のデータソース。
 */
@Repository
public class 取引先データソース implements 取引先リポジトリ {

    private final 取引先Mapper mapper;

    public 取引先データソース(取引先Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 取引先の一覧 すべての取引先() {
        return new 取引先の一覧(mapper.すべての取引先().stream().map(取引先データソース::取引先にする).toList());
    }

    @Override
    public void 新しい取引先を残す(取引先 相手, 操作者 操作者) {
        try {
            mapper.取引先を足す(行にする(相手), 操作者.ログインID());
        } catch (DuplicateKeyException e) {
            throw new 取引先コードの重複(相手.コード(), e);
        }
    }

    @Override
    public Optional<Integer> 版を読む(取引先コード コード) {
        return Optional.ofNullable(mapper.版を読む(コード.値()));
    }

    @Override
    public void 変更を残す(取引先 対象, int 版, 操作者 操作者) {
        if (mapper.取引先を変える(行にする(対象), 版, 操作者.ログインID()) == 0) {
            throw new 更新の競合();
        }
    }

    private static 取引先の行 行にする(取引先 相手) {
        return new 取引先の行(相手.コード().値(), 相手.名称().値(), 相手.区分().名称(),
                相手.番号().map(登録番号::値).orElse(null), 相手.有効());
    }

    private static 取引先 取引先にする(取引先の行 行) {
        return new 取引先(
                new 取引先コード(行.取引先コード()),
                new マスタ名(行.取引先名()),
                取引先区分.名称から(行.取引先区分()),
                Optional.ofNullable(行.登録番号()).map(登録番号::new),
                行.有効());
    }
}
