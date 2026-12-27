package com.example.accounting.security.presentation;

/**
 * 氏名と連絡先の入力。
 */
public record 氏名と連絡先の入力(String name, String contact, int version) {

    public 氏名と連絡先の入力 {
        name = name == null ? "" : name;
        contact = contact == null ? "" : contact;
    }
}
