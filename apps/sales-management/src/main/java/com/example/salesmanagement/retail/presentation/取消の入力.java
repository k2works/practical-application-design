package com.example.salesmanagement.retail.presentation;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** 取消の画面から送られる値。日付は、一覧を出していた日（専務が選んだ日）。 */
public record 取消の入力(
        String number, String reason, String note, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
}
