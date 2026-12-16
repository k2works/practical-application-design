package com.example.salesmanagement.proposal.presentation;

/** 画面を開く条件。顧客と、引き継ぐ販売。記録・追記の直後は、結果の番号が付く。 */
public record 開く条件(String customer, String sale, String done, String added) {
}
