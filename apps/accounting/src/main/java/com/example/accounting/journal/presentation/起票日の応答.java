package com.example.accounting.journal.presentation;

/**
 * 起票日の応答。
 * その日付に記帳できるか。できなければ理由を持つ。
 */
public record 起票日の応答(boolean open, String reason) {
}
