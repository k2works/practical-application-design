package com.example.productionmanagement.identity.datasource;

import com.example.productionmanagement.identity.domain.パスワードハッシュ;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.利用者の内容;
import com.example.productionmanagement.identity.domain.利用者一覧;
import com.example.productionmanagement.identity.domain.利用者台帳;
import com.example.productionmanagement.identity.domain.利用者状態;
import com.example.productionmanagement.identity.domain.部門;
import com.example.productionmanagement.identity.domain.部門コード;
import com.example.productionmanagement.identity.domain.部門一覧;
import com.example.productionmanagement.shared.操作者の提供;
import java.util.List;
import org.springframework.stereotype.Repository;

/** 利用者の登録と変更のデータソース。 */
@Repository
public class 利用者台帳データソース implements 利用者台帳 {

    private final 利用者台帳Mapper mapper;
    private final 操作者の提供 操作者;

    public 利用者台帳データソース(利用者台帳Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 利用者一覧 すべての利用者() {
        return new 利用者一覧(mapper.すべての利用者().stream().map(利用者の組み立て::組み立てる).toList());
    }

    @Override
    public 部門一覧 すべての部門() {
        return new 部門一覧(mapper.すべての部門().stream()
                .map(行 -> new 部門(new 部門コード(行.部門コード()), 行.部門名())).toList());
    }

    @Override
    public void 順番を待つ() {
        mapper.順番を待つ();
    }

    @Override
    public int 有効な管理者の数() {
        return mapper.有効な管理者の数();
    }

    @Override
    public boolean 登録する(ログインID ログインID, 利用者の内容 内容, パスワードハッシュ 渡す値) {
        if (mapper.登録する(行にする(ログインID, 内容, 渡す値.値())) == 0) {
            return false;
        }
        役割を割り当てる(ログインID, 内容);
        return true;
    }

    @Override
    public void 内容を残す(ログインID ログインID, 利用者の内容 内容) {
        mapper.内容を残す(行にする(ログインID, 内容, null));
        mapper.操作者を渡す(操作者.ログインID());
        mapper.役割を外す(ログインID.値(), 役割の名前(内容));
        役割を割り当てる(ログインID, 内容);
    }

    /** すでに割り当ててある役割は、そのままにする。 */
    private void 役割を割り当てる(ログインID ログインID, 利用者の内容 内容) {
        役割の名前(内容).forEach(名前 -> mapper.役割を割り当てる(ログインID.値(), 名前, 操作者.ログインID()));
    }

    private static List<String> 役割の名前(利用者の内容 内容) {
        return 内容.役割().値().stream().map(Enum::name).toList();
    }

    private 登録する利用者 行にする(ログインID ログインID, 利用者の内容 内容, String ハッシュ) {
        return new 登録する利用者(ログインID.値(), 内容.名前().値(), 内容.部門().値(), 内容.共用端末(), ハッシュ,
                操作者.ログインID());
    }

    @Override
    public void 状態を残す(ログインID ログインID, 利用者状態 状態) {
        mapper.状態を残す(ログインID.値(), 状態.name(), 操作者.ログインID());
    }

    @Override
    public void ロックを解く(ログインID ログインID) {
        mapper.ロックを解く(ログインID.値(), 操作者.ログインID());
    }

    @Override
    public void パスワードを渡し直す(ログインID ログインID, パスワードハッシュ 渡す値) {
        mapper.パスワードを渡し直す(ログインID.値(), 渡す値.値(), 操作者.ログインID());
    }

    @Override
    public void ログインを切る(ログインID ログインID) {
        mapper.ログインを切る(ログインID.値(), 操作者.ログインID());
    }
}
