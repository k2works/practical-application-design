package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.identity.domain.パスワード;
import com.example.productionmanagement.identity.domain.パスワードハッシュ;

/** 人に渡す値と、保存するハッシュ。 */
record 渡すパスワード(パスワード 値, パスワードハッシュ ハッシュ) {
}
