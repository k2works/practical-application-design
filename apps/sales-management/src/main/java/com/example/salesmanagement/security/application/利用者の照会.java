package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者;
import com.example.salesmanagement.security.domain.利用者リポジトリ;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * 利用者の照会。
 */
@Service
public class 利用者の照会 {

    private final 利用者リポジトリ repository;

    public 利用者の照会(利用者リポジトリ repository) {
        this.repository = repository;
    }

    public Optional<利用者> 利用者を探す(ログインID ログインID) {
        return repository.利用者を探す(ログインID);
    }
}
