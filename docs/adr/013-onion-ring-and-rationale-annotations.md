---
type: ADR
title: "ADR-013: 層はオニオンの輪のアノテーションで宣言し、理由の ADR を指す"
description: "層のパッケージに jMolecules のオニオンの輪を宣言し、構成の理由の ADR を自前の注釈で指す。"
tags: [adr, architecture, living-documentation]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: adr-005
    resource: /adr/005-domain-model-modular-monolith-backend.md
    title: "ADR-005"
  - id: adr-012
    resource: /adr/012-jmolecules-ddd-annotations.md
    title: "ADR-012"
---

# ADR-013: 層はオニオンの輪のアノテーションで宣言し、理由の ADR を指す

日付: 2026-12-14

## ステータス

承認済み（開発者の指示による）

## コンテキスト

層はパッケージ名（`presentation`、`application`、`domain`、`datasource`）で分かり、依存の向きは ArchUnit で守っています。一方、層の役割を表す共通の語彙はなく、その構成にした理由（ADR）は、コードを読む場所からはたどれませんでした。

## 決定

- 層の語彙は、`jmolecules-onion-architecture`（簡略版）を使います。層のパッケージの `package-info.java` に宣言します。

| 層のパッケージ | 輪 |
| :--- | :--- |
| `domain`、`shared` | `@DomainRing` |
| `application` | `@ApplicationRing` |
| `presentation`、`datasource` | `@InfrastructureRing` |

- 構成の理由は、自前の `@根拠(adr)` で ADR の番号を指します。その ADR がそのパッケージを説明する場所だけに付けます（全体、商品、店頭販売、店頭販売の画面）。
- ArchUnit で、輪の宣言の付け忘れと取り違え、内側の輪から外側への依存、指す ADR の実在を検査します。

## 影響

**良い影響**

- `package-info.java` を開くと、層の役割と、理由の ADR が分かります。
- 層の依存の向きを、標準の語彙の規則でも検査できます。

**注意する点**

- 輪の宣言は、パッケージ名の繰り返しです。対応を検査で固定しています。新しいコンテキストを足すときは、4 つの層に宣言します。
- `presentation` と `datasource` は同じ輪です。互いに依存しないことは、今までの層の規則で守ります。
- ドメイン層が、外部ライブラリの注釈（`org.jmolecules.architecture.onion`）に依存します。
- ADR を置き換えるときは、指している番号も直します。番号がなくなると検査は失敗しますが、「置き換えられた ADR を指している」ことは検出しません。

## 採らなかった案

| 案 | 理由 |
| :--- | :--- |
| jMolecules のレイヤードの注釈 | 依存の向きの前提が、ドメインを中心にした今の構成と合わない |
| 自前の `@Layer` | ライブラリは増えないが、語彙と検査を自分で保守することになる |
| 理由を Javadoc に書くだけにする | 番号の誤りを検出できない |
