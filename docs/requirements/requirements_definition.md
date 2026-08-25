---
type: Requirements
title: "要件定義 - B 社 販売管理システム"
description: "RDRA 2.0 の 4 層（システム価値・外部環境・境界・システム）で B 社 販売管理システムの要件を整理。要求 18 件、BUC 17 件、UC 31 件、情報 22 件。"
tags: [requirements, rdra]
status: stable
generated: { by: human:kakimomokuri, at: 2026-08-22T01:50:47Z }
sources:
  - id: business-architecture
    resource: /strategy/business_architecture.md
    title: "ビジネスアーキテクチャ"
  - id: inception-deck
    resource: /strategy/inception-deck.md
    title: "インセプションデッキ"
---

# 要件定義 - B 社 販売管理システム

RDRA 2.0（リレーションシップ駆動要件分析）に基づき、B 社 販売管理システムの要件を「システム価値 → システム外部環境 → システム境界 → システム」の 4 層で整理します。各層の出力が次の層の入力になるため、要求からユースケース・情報・状態までを関連で追えるようにしています。

| 項目 | 内容 |
| :--- | :--- |
| システム名 | B 社 販売管理システム |
| 入力 | [ビジネスアーキテクチャ](../strategy/business_architecture.md)（アクター・ビジネスシナリオ・情報マップ）、[インセプションデッキ](../strategy/inception-deck.md)（スコープ・後で決めること） |
| 対象範囲 | インセプションデッキのスコープ内 8 領域すべて。MVP（Phase 1：商品管理・顧客管理・店頭販売）はユースケース・画面まで詳細化し、Phase 2（在庫・商品開発支援・EC 注文取込）と Phase 3（卸売・売上分析）は境界が分かる粒度で定義する |
| 作成日 | 2026-08-22 |
| 位置づけ | Phase 0（要件定義）の成果物。後続の `analyzing-usecases`・`analyzing-data-model`・`analyzing-domain-model`・`analyzing-ui-design` の入力 |

**前提**：インセプションデッキの「後で決めること」のうち要件定義で決めるとした 2 件は、本書では次の仮定を置きます。ステークホルダーレビューで検証し、変更があれば該当箇所を更新します。

| 後で決めること | 本書での仮定 | 根拠 |
| :--- | :--- | :--- |
| 店頭販売の入力手段 | MVP では本システムのタブレット用「店頭販売」画面で販売を記録する。市販 POS・レジ SaaS を導入する場合は販売データ取込（UC-07）で連携する | パートが短い教育で使える画面を優先し、顧客との紐づけ・提案記録を販売と同じ画面で完結させるため |
| 顧客の識別方法 | 電話番号を主キー候補とし、会員カード（番号）を任意で併用する。EC アカウントは EC 注文取込時にメールアドレス・電話番号で既存顧客に統合する（UC-21） | 新しい端末やアプリを持たない来店客を取りこぼさないため。EC 顧客との統合は Phase 2 |

## システム価値

### システムコンテキスト

システムと直接やりとりするアクター（利用者・外部システム）と、システム化の目的を示します。来店客・EC 顧客・取引先は本システムを直接操作せず、店舗スタッフ・EC 基盤・卸売営業を介して関わるため、コンテキスト図の外側（間接ステークホルダー）として扱います。

```plantuml
@startuml

title システムコンテキスト図 - B 社 販売管理システム

left to right direction
skinparam actorStyle awesome

actor "店舗スタッフ" as clerk
actor "卸売営業" as sales
actor "職人・工場スタッフ" as worker
actor "EC 担当" as ecstaff
actor "専務（経営・PO）" as exec
actor "経理" as acct

agent "POS・レジ（SaaS・任意）" as pos
agent "自社ブランド EC（SaaS）" as ec
agent "会計ソフト" as accounting
agent "配送業者システム" as carrier

usecase "B 社 販売管理システム" as sys
note top of sys
  商品・顧客・在庫・売上を一つにつなぎ、
  「誰に何を売り、何を喜ばれたか」を記録して
  次の提案と商品開発に活かす。
  卸売・小売・EC をまたいで商品と在庫を一元管理し、
  売上は販路別に追えるようにする。
  45 名（パート 21 名）の現場が短い教育で使える。
end note

clerk -- sys
sales -- sys
worker -- sys
ecstaff -- sys
exec -- sys
acct -- sys
sys -- pos
sys -- ec
sys -- accounting
sys -- carrier

@enduml
```

#### アクター一覧

| 種別 | アクター | システムとの関わり | 出典 |
| :--- | :--- | :--- | :--- |
| 利用者 | 店舗スタッフ（パート含む） | 店頭販売の記録、顧客の登録・特定、提案内容の記録、案内の送付 | シナリオ 1 |
| 利用者 | 卸売営業 | 取引先・カット仕様・提案履歴の管理、受注登録、製造指示、納品・売上計上 | シナリオ 4 |
| 利用者 | 職人・工場スタッフ | 入荷・製造完成品の入庫、引当・出庫、棚卸、製造指示の確認 | シナリオ 2・4 |
| 利用者 | EC 担当（最終消費者事業・兼務） | EC 注文の取込確認、引当、出荷指示、EC 顧客の統合、案内 | シナリオ 3 |
| 利用者 | 専務（経営・プロダクトオーナー） | 商品企画・商品登録、冷凍在庫の消化計画、販路別売上の分析、利用者・権限の管理 | シナリオ 2、組織マップ |
| 利用者 | 経理（管理部門） | 請求データの確認、会計ソフトへの連携 | ステークホルダー一覧 |
| 外部システム | POS・レジ（SaaS・任意） | 導入した場合、販売データを本システムに取り込む | 後で決めること |
| 外部システム | 自社ブランド EC（SaaS） | 注文データを本システムに渡す。商品情報を本システムから受け取る | シナリオ 3 |
| 外部システム | 会計ソフト | 売上・請求データを受け取る | スコープ外（会計） |
| 外部システム | 配送業者システム | 配送依頼を受け取り、配送状況を返す | シナリオ 3 |
| 間接 | 来店客、EC 顧客（観光客・贈答需要者）、取引先、社長 | 直接操作しないが、要求の源泉。社長はスポンサーとして販路別売上を参照する（専務と同じ画面） | ステークホルダー一覧 |

### 要求モデル

アクターごとの要求（〜したい）と、複数の要求から導かれる派生要求（〜できること）を整理します。派生要求はビジネス目標（インセプションデッキ「3. どんな価値をもたらすのか？」）に対応づけています。

```plantuml
@startuml

title 要求モデル図 - 現場（店舗スタッフ・職人・卸売営業）

left to right direction
skinparam actorStyle awesome

actor "店舗スタッフ" as clerk
note "接客の流れを止めずに販売を記録したい" as c_r1
note "目の前の来店客が前に何を買ったか、何を喜んだかを知りたい" as c_r2
note "季節商品やギフトの案内を、興味のある人に送りたい" as c_r3
note as c_dr1 #Turquoise
  計量売りを含む販売をタブレットで数タップで記録し、
  その場で顧客と紐づけ、購買履歴と提案内容を
  次回の接客・案内に使えること
end note
clerk -- c_r1
clerk -- c_r2
clerk -- c_r3
c_r1 -- c_dr1
c_r2 -- c_dr1
c_r3 -- c_dr1

actor "職人・工場スタッフ" as worker
note "製造指示が紙と二重にならず、明確に分かるようにしたい" as w_r1
note "冷蔵・冷凍の在庫と期限を現場の数え方で管理したい" as w_r2
note "冷凍在庫を使った商品の試作・仕様を残したい" as w_r3
note as w_dr1 #Turquoise
  製造指示・入出庫・棚卸を工場の端末で記録し、
  ロット・期限・温度帯ごとの在庫を
  本社・店舗と同じ数字で見られること
end note
worker -- w_r1
worker -- w_r2
worker -- w_r3
w_r1 -- w_dr1
w_r2 -- w_dr1
w_r3 -- w_dr1

actor "卸売営業" as sales
note "取引先ごとのカット仕様と提案履歴を誰でも引き継げるようにしたい" as s_r1
note "受注入力の手間を増やさず、製造指示まで一度で済ませたい" as s_r2
note "納品・請求の間違いをなくしたい" as s_r3
note as s_dr1 #Turquoise
  取引先のカット仕様と提案履歴を参照しながら受注を登録し、
  製造指示・納品書・請求データまで
  同じ受注から作れること
end note
sales -- s_r1
sales -- s_r2
sales -- s_r3
s_r1 -- s_dr1
s_r2 -- s_dr1
s_r3 -- s_dr1

@enduml
```

```plantuml
@startuml

title 要求モデル図 - 経営・最終消費者事業・管理（専務・EC 担当・経理）

left to right direction
skinparam actorStyle awesome

actor "専務（経営・PO）" as exec
note "卸売・小売・EC の売上構成比を月次で追いたい" as e_r1
note "半調理品・ギフトセットなどの新商品を素早く登録して売り始めたい" as e_r2
note "冷凍在庫の数量と期限を見て、消化する商品を企画したい" as e_r3
note "顧客情報を扱うので、誰が何を見たかを管理したい" as e_r4
note as e_dr1 #Turquoise
  商品・在庫・売上が一元化され、販路別・商品別・顧客別に
  集計できること。商品企画から商品登録までの流れが
  システム上で完結し、権限と監査ログで守られていること
end note
exec -- e_r1
exec -- e_r2
exec -- e_r3
exec -- e_r4
e_r1 -- e_dr1
e_r2 -- e_dr1
e_r3 -- e_dr1
e_r4 -- e_dr1

actor "EC 担当" as ecstaff
note "EC の注文を手入力せずに取り込みたい" as ec_r1
note "EC で買った観光客と店頭で買った人を同じ顧客として扱いたい" as ec_r2
note "在庫を見ながら出荷し、配送依頼をまとめて出したい" as ec_r3
note as ec_dr1 #Turquoise
  EC 注文を自動で取り込み、既存顧客に統合し、
  在庫引当・出荷指示・配送依頼を一連の操作で行えること
end note
ecstaff -- ec_r1
ecstaff -- ec_r2
ecstaff -- ec_r3
ec_r1 -- ec_dr1
ec_r2 -- ec_dr1
ec_r3 -- ec_dr1

actor "経理" as acct
note "売上・請求データを会計ソフトに手入力せずに渡したい" as a_r1
note "月次締めで販路別の売上が合うようにしたい" as a_r2
note as a_dr1 #Turquoise
  販路別の売上と請求データを締め単位で確定し、
  会計ソフトの取込形式で出力できること
end note
acct -- a_r1
acct -- a_r2
a_r1 -- a_dr1
a_r2 -- a_dr1

@enduml
```

#### 要求一覧

| ID | アクター | 要求 | 派生要求 | ビジネス目標 |
| :--- | :--- | :--- | :--- | :--- |
| REQ-01 | 店舗スタッフ | 接客の流れを止めずに販売を記録したい | 計量売りを含む販売をタブレットで数タップで記録できること | 1 固定客化 |
| REQ-02 | 店舗スタッフ | 来店客の購買履歴・反応を知りたい | その場で顧客を特定し、購買履歴・提案内容を参照できること | 1 固定客化 |
| REQ-03 | 店舗スタッフ | 季節商品・ギフトを興味のある人に案内したい | 購買履歴から案内対象を抽出し、案内を送れること | 1 固定客化 |
| REQ-04 | 職人・工場スタッフ | 製造指示を紙と二重にせず明確に把握したい | 製造指示を工場の端末で確認し、完成入庫まで記録できること | 5 属人化解消 |
| REQ-05 | 職人・工場スタッフ | 冷蔵・冷凍の在庫と期限を現場の数え方で管理したい | ロット・期限・温度帯・保管場所ごとに入出庫・棚卸を記録できること | 4 在庫一元管理 |
| REQ-06 | 職人・工場スタッフ | 試作・仕様を残したい | 商品企画に試作結果・仕様・原価を記録できること | 3 新商品 |
| REQ-07 | 卸売営業 | カット仕様・提案履歴を誰でも引き継ぎたい | 取引先ごとのカット仕様・提案履歴を登録・参照できること | 5 属人化解消 |
| REQ-08 | 卸売営業 | 受注入力の手間を増やさず製造指示まで済ませたい | 受注から製造指示を発行できること | 5 属人化解消 |
| REQ-09 | 卸売営業 | 納品・請求の間違いをなくしたい | 受注に基づいて納品書・請求データを作れること | 5 属人化解消 |
| REQ-10 | 専務 | 販路別の売上構成比を月次で追いたい | 売上を販路別に計上し、販路別・商品別・顧客別に集計できること | 2 販路別構成比 |
| REQ-11 | 専務 | 新商品を素早く登録して売り始めたい | 商品企画 → 仕様・原価 → 商品登録 → 販売開始が一連で行えること | 3 新商品 |
| REQ-12 | 専務 | 冷凍在庫を見て消化する商品を企画したい | 冷凍在庫の数量・期限を商品企画から参照できること | 4 在庫一元管理 |
| REQ-13 | 専務 | 誰が顧客情報を見たかを管理したい | 利用者・権限を管理し、監査ログを照会できること | 6 承継の基盤 |
| REQ-14 | EC 担当 | EC 注文を手入力せずに取り込みたい | EC 基盤から注文を自動で取り込めること | 2 販路別構成比 |
| REQ-15 | EC 担当 | EC 顧客と店頭顧客を同じ顧客として扱いたい | EC 注文の顧客を既存顧客に統合できること | 1 固定客化 |
| REQ-16 | EC 担当 | 在庫を見ながら出荷し配送依頼をまとめたい | 引当・出荷指示・配送依頼を一連で行えること | 4 在庫一元管理 |
| REQ-17 | 経理 | 売上・請求データを会計ソフトに手入力せず渡したい | 締め単位で確定した売上・請求データを会計ソフトの形式で出力できること | 2 販路別構成比 |
| REQ-18 | 経理 | 月次締めで販路別売上が合うようにしたい | 店頭・EC・卸売の売上が同じ売上モデルに計上されること | 2 販路別構成比 |

## システム外部環境

### ビジネスコンテキスト

B 社の組織・業務・業務資産と、外部アクター・外部サービスの関係を示します。組織はビジネスアーキテクチャの To-Be 組織マップ（最終消費者事業を専務の下に新設）に従います。

```plantuml
@startuml

title ビジネスコンテキスト図 - B 社 販売管理システム

left to right direction
skinparam actorStyle awesome

actor "来店客" as shopper
actor "EC 顧客（観光客・贈答需要者）" as ecuser
actor "取引先（ホテル・旅館・飲食店・百貨店）" as customer
actor "仕入先" as supplier

node "B 社" {
  rectangle "本社（卸売事業）" {
    actor "社長" as president
    actor "卸売営業" as sales
  }
  rectangle "工場" {
    actor "職人・工場スタッフ" as worker
  }
  rectangle "最終消費者事業（新設）" {
    actor "専務" as exec
    actor "EC 担当" as ecstaff
    rectangle "直営小売店" {
      actor "店舗スタッフ" as clerk
    }
  }
  rectangle "管理部門" {
    actor "経理" as acct
  }
  usecase "直営小売販売" as b_retail
  usecase "商品開発" as b_dev
  usecase "EC 販売" as b_ec
  usecase "卸売" as b_wholesale
  usecase "製造・在庫" as b_stock
  usecase "経営管理" as b_mgmt
  artifact "商品" as a_product
  artifact "在庫（冷蔵・冷凍）" as a_stock
  artifact "顧客情報" as a_customer
}

node "外部サービス" {
  agent "POS・レジ" as pos
  agent "自社ブランド EC" as ec
  agent "会計ソフト" as accounting
  agent "配送業者" as carrier
}

shopper -- b_retail
b_retail -- clerk
b_retail -- a_customer
b_retail -- pos

ecuser -- ec
ec -- b_ec
b_ec -- ecstaff
b_ec -- carrier
b_ec -- a_customer

customer -- b_wholesale
b_wholesale -- sales
b_wholesale -- carrier

exec -- b_dev
b_dev -- worker
b_dev -- a_product

supplier -- b_stock
b_stock -- worker
b_stock -- a_stock

b_mgmt -- exec
b_mgmt -- president
b_mgmt -- acct
b_mgmt -- accounting

@enduml
```

#### 業務一覧

| 業務 | 担当組織 | 概要 | 対応シナリオ | システム化の中心 Phase |
| :--- | :--- | :--- | :--- | :--- |
| 直営小売販売 | 直営小売店 | 献立相談・対面販売・購買履歴の記録・案内 | シナリオ 1 | Phase 1 |
| 商品開発 | 最終消費者事業、工場 | 企画・試作・仕様決定・商品登録・反応の記録 | シナリオ 2 | Phase 1（商品管理）、Phase 2（開発支援） |
| EC 販売 | 最終消費者事業 | 商品掲載・注文取込・引当・出荷・案内 | シナリオ 3 | Phase 2 |
| 卸売 | 本社（卸売事業） | 提案・受注・製造指示・納品・売上計上 | シナリオ 4 | Phase 3 |
| 製造・在庫 | 工場 | 入荷・製造・入出庫・棚卸・冷凍在庫の消化 | シナリオ 2・4 | Phase 2 |
| 経営管理 | 経営、管理部門 | 販路別売上分析、会計連携、利用者・権限管理 | — | Phase 1（基本）、Phase 3（分析） |

### ビジネスユースケース

業務ごとにビジネスユースケース（BUC）を識別します。BUC はビジネスアーキテクチャのビジネスシナリオのアクティビティをまとめ直したものです。

#### 直営小売販売

```plantuml
@startuml

title ビジネスユースケース図 - 直営小売販売

left to right direction
skinparam actorStyle awesome

actor "来店客" as shopper
actor "店舗スタッフ" as clerk
actor "職人・工場スタッフ" as worker

agent "直営小売店" as shop

usecase "BUC-01 献立を相談し販売する" as buc01
usecase "BUC-02 購買履歴を記録し提案に活かす" as buc02
usecase "BUC-03 季節商品・ギフトを案内する" as buc03

artifact "商品・総菜" as af_product
artifact "顧客情報" as af_customer

shopper -- buc01
clerk -- buc01
clerk -- buc02
clerk -- buc03
buc03 -- shopper
worker -- buc01

buc01 -- shop
buc02 -- shop
buc01 -- af_product
buc01 -- af_customer
buc02 -- af_customer
buc03 -- af_customer

@enduml
```

#### 商品開発

```plantuml
@startuml

title ビジネスユースケース図 - 商品開発

left to right direction
skinparam actorStyle awesome

actor "専務" as exec
actor "職人・工場スタッフ" as worker
actor "店舗スタッフ" as clerk

agent "最終消費者事業・工場" as devorg

usecase "BUC-04 商品を企画し試作する" as buc04
usecase "BUC-05 仕様・原価を決め商品を登録する" as buc05
usecase "BUC-06 販売反応を記録し次の企画に反映する" as buc06

artifact "商品" as af_product
artifact "冷凍在庫" as af_frozen
artifact "販売実績・反応" as af_feedback

exec -- buc04
worker -- buc04
worker -- buc05
exec -- buc05
clerk -- buc06
exec -- buc06

buc04 -- devorg
buc05 -- devorg
buc04 -- af_frozen
buc04 -- af_feedback
buc05 -- af_product
buc06 -- af_feedback

@enduml
```

#### EC 販売

```plantuml
@startuml

title ビジネスユースケース図 - EC 販売

left to right direction
skinparam actorStyle awesome

actor "EC 顧客" as ecuser
actor "EC 担当" as ecstaff
actor "職人・工場スタッフ" as worker
actor "配送業者" as carrier

agent "自社ブランド EC" as ec

usecase "BUC-07 商品とストーリーを掲載する" as buc07
usecase "BUC-08 EC 注文を受け付け出荷する" as buc08
usecase "BUC-09 EC 顧客に季節のギフトを案内する" as buc09

artifact "商品・ギフトセット" as af_product
artifact "在庫" as af_stock
artifact "顧客情報" as af_customer

ecstaff -- buc07
ecuser -- buc08
ecstaff -- buc08
worker -- buc08
carrier -- buc08
ecstaff -- buc09
buc09 -- ecuser

buc07 -- ec
buc08 -- ec
buc07 -- af_product
buc08 -- af_stock
buc08 -- af_customer
buc09 -- af_customer

@enduml
```

#### 卸売

```plantuml
@startuml

title ビジネスユースケース図 - 卸売

left to right direction
skinparam actorStyle awesome

actor "取引先" as customer
actor "卸売営業" as sales
actor "職人・工場スタッフ" as worker
actor "経理" as acct

agent "本社（卸売事業）" as hq

usecase "BUC-10 取引先にメニュー・仕様を提案する" as buc10
usecase "BUC-11 受注し製造指示を発行する" as buc11
usecase "BUC-12 納品し売上を計上する" as buc12

artifact "カット仕様・提案履歴" as af_spec
artifact "製造指示" as af_prodorder
artifact "納品書・請求データ" as af_invoice

sales -- buc10
customer -- buc10
customer -- buc11
sales -- buc11
worker -- buc11
sales -- buc12
acct -- buc12

buc10 -- hq
buc11 -- hq
buc10 -- af_spec
buc11 -- af_spec
buc11 -- af_prodorder
buc12 -- af_invoice

@enduml
```

#### 製造・在庫と経営管理

```plantuml
@startuml

title ビジネスユースケース図 - 製造・在庫と経営管理

left to right direction
skinparam actorStyle awesome

actor "職人・工場スタッフ" as worker
actor "専務" as exec
actor "社長" as president
actor "経理" as acct

agent "工場" as factory
agent "経営・管理部門" as mgmt

usecase "BUC-13 入荷し在庫を入庫する" as buc13
usecase "BUC-14 製造し完成品を入庫する" as buc14
usecase "BUC-15 棚卸し冷凍在庫の消化を計画する" as buc15
usecase "BUC-16 販路別売上を分析する" as buc16
usecase "BUC-17 売上・請求データを会計に渡す" as buc17

artifact "在庫（冷蔵・冷凍）" as af_stock
artifact "売上" as af_sales

worker -- buc13
worker -- buc14
worker -- buc15
exec -- buc15
exec -- buc16
president -- buc16
acct -- buc17

buc13 -- factory
buc14 -- factory
buc15 -- factory
buc16 -- mgmt
buc17 -- mgmt
buc13 -- af_stock
buc14 -- af_stock
buc15 -- af_stock
buc16 -- af_sales
buc17 -- af_sales

@enduml
```

#### ビジネスユースケース一覧

| ID | BUC | 業務 | 主なアクター | 対応要求 | Phase |
| :--- | :--- | :--- | :--- | :--- | :--- |
| BUC-01 | 献立を相談し販売する | 直営小売販売 | 来店客、店舗スタッフ | REQ-01、REQ-02 | 1 |
| BUC-02 | 購買履歴を記録し提案に活かす | 直営小売販売 | 店舗スタッフ | REQ-02 | 1 |
| BUC-03 | 季節商品・ギフトを案内する | 直営小売販売 | 店舗スタッフ | REQ-03 | 1 |
| BUC-04 | 商品を企画し試作する | 商品開発 | 専務、職人・工場スタッフ | REQ-06、REQ-12 | 2 |
| BUC-05 | 仕様・原価を決め商品を登録する | 商品開発 | 職人・工場スタッフ、専務 | REQ-11 | 1（商品登録）、2（企画からの昇格） |
| BUC-06 | 販売反応を記録し次の企画に反映する | 商品開発 | 店舗スタッフ、専務 | REQ-11 | 2 |
| BUC-07 | 商品とストーリーを掲載する | EC 販売 | EC 担当 | REQ-14 | 2 |
| BUC-08 | EC 注文を受け付け出荷する | EC 販売 | EC 顧客、EC 担当、職人、配送業者 | REQ-14、REQ-15、REQ-16 | 2 |
| BUC-09 | EC 顧客に季節のギフトを案内する | EC 販売 | EC 担当 | REQ-03、REQ-15 | 2 |
| BUC-10 | 取引先にメニュー・仕様を提案する | 卸売 | 卸売営業、取引先 | REQ-07 | 3 |
| BUC-11 | 受注し製造指示を発行する | 卸売 | 卸売営業、職人・工場スタッフ | REQ-04、REQ-08 | 3 |
| BUC-12 | 納品し売上を計上する | 卸売 | 卸売営業、経理 | REQ-09、REQ-18 | 3 |
| BUC-13 | 入荷し在庫を入庫する | 製造・在庫 | 職人・工場スタッフ | REQ-05 | 2 |
| BUC-14 | 製造し完成品を入庫する | 製造・在庫 | 職人・工場スタッフ | REQ-04、REQ-05 | 2 |
| BUC-15 | 棚卸し冷凍在庫の消化を計画する | 製造・在庫 | 職人・工場スタッフ、専務 | REQ-05、REQ-12 | 2 |
| BUC-16 | 販路別売上を分析する | 経営管理 | 専務、社長 | REQ-10 | 1（計上）、3（分析） |
| BUC-17 | 売上・請求データを会計に渡す | 経営管理 | 経理 | REQ-17、REQ-18 | 3 |

### 業務フロー

主要な BUC のアクティビティを、アクターごとのレーンで可視化します。レーンは業務の責任範囲を示し、システムはレーンを持たず各アクティビティの背後で使われます。

#### 献立を相談し販売する（BUC-01・BUC-02）の業務フロー

```plantuml
@startuml

title 業務フロー図 - 献立を相談し販売する

|来店客|
start
:来店し、今夜の献立を相談する;

|店舗スタッフ|
partition 提案 {
  :顧客を特定する（電話番号・会員番号）;
  if (登録済みの顧客か?) then (yes)
    :購買履歴・前回の提案を確認する;
  else (no)
    :顧客を登録する（任意）;
  endif
  :部位と調理法を提案し、半調理品・総菜をすすめる;
}

|来店客|
:購入する商品と量を決める;

|店舗スタッフ|
partition 販売 {
  :計量・包装する;
  :販売を記録し、顧客と紐づける;
  :調理のコツを添えて受け渡す;
}
partition 記録 {
  :提案内容と反応を記録する;
}

|来店客|
:帰宅して調理する;
stop

@enduml
```

#### 商品を企画し商品を登録する（BUC-04・BUC-05・BUC-06）の業務フロー

```plantuml
@startuml

title 業務フロー図 - 商品を企画し商品を登録する

|専務|
start
:販売実績・来店客の反応・冷凍在庫を確認する;
repeat
  :商品を企画する（半調理品・ギフト・冷凍在庫活用）;
  |職人・工場スタッフ|
  :試作し、試作結果を記録する;
  |専務|
  :店舗で試食・評価する;
repeat while (採用する?) is (no：企画を見直す) not (yes)

|職人・工場スタッフ|
partition 仕様決定 {
  :仕様・規格・原価を決めて記録する;
}

|専務|
partition 商品登録 {
  :商品として登録する（区分・温度帯・計量単位・販路・価格）;
  :ギフトセットなら構成を登録する;
}

|職人・工場スタッフ|
:製造し、店舗・EC に供給する;

|店舗スタッフ|
:販売し、反応を記録する;

|専務|
:売上・在庫消化を確認し、次の企画に反映する;
stop

@enduml
```

#### EC 注文を受け付け出荷する（BUC-08）の業務フロー

```plantuml
@startuml

title 業務フロー図 - EC 注文を受け付け出荷する

|EC 顧客|
start
:自社ブランド EC でギフトセットを注文する;

|EC 担当|
partition 注文取込 {
  :取り込まれた注文を確認する;
  :顧客を既存顧客に統合する（メール・電話番号）;
}
partition 引当・出荷指示 {
  if (在庫があるか?) then (yes)
    :在庫を引き当てる;
  else (no)
    :製造を依頼し、入庫後に引き当てる;
  endif
  :出荷指示を出す;
}

|職人・工場スタッフ|
:ギフトセットを梱包し、出荷準備を記録する;

|EC 担当|
:配送依頼を出し、出荷を記録する;

|配送業者|
:温度帯を守って配送する;

|EC 顧客|
:受け取り、贈る;

|EC 担当|
:購買履歴を確認し、季節のギフトを案内する;
stop

@enduml
```

#### 受注し納品する（BUC-10・BUC-11・BUC-12）の業務フロー

```plantuml
@startuml

title 業務フロー図 - 受注し納品する

|取引先|
start
:メニューの課題・仕込みの負荷を相談する;

|卸売営業|
partition 提案 {
  :取引先のカット仕様・提案履歴を確認する;
  :カット形状・半加工・メニューを提案し、提案履歴を記録する;
}

|取引先|
:発注する（仕様・個数・納期）;

|卸売営業|
partition 受注 {
  :受注を登録する（カット仕様を引用）;
  :製造指示を発行する;
}

|職人・工場スタッフ|
partition 製造 {
  :製造指示を確認し、原料を引き当てる;
  :仕様どおりに加工する;
  :製品を入庫し、製造完了を記録する;
}

|卸売営業|
partition 納品 {
  :出荷・納品を記録し、納品書を出力する;
  :売上を計上する;
}

|取引先|
:検収する;

|経理|
:締めで請求データを確定し、会計ソフトに渡す;
stop

@enduml
```

### 利用シーン

BUC がどのような場面でシステムと接するかを利用シーンとして示し、システムユースケース（UC）につなげます。UC の一覧は「システム境界」の章にあります。

#### 直営小売販売の利用シーン

```plantuml
@startuml

title 利用シーン図 - 直営小売販売

left to right direction
skinparam actorStyle awesome

actor "店舗スタッフ" as clerk

frame "店頭での献立相談と販売" as f01
note right of f01
  来店客と対面しながらタブレットで操作する。
  レジ待ちを作らないよう、顧客の特定・履歴参照・
  販売記録を数タップで終える。
  顧客登録は任意で、後から補える。
end note

frame "閉店後の記録と案内の準備" as f02
note right of f02
  その日の提案内容・反応をまとめて記録し、
  季節商品・ギフトの案内対象を抽出して案内を送る。
  パート従業員が 30 分の説明で使えること。
end note

usecase "UC-01 顧客を登録する" as uc01
usecase "UC-02 顧客を特定し購買履歴を照会する" as uc02
usecase "UC-04 店頭販売を記録する" as uc04
usecase "UC-05 提案内容・反応を記録する" as uc05
usecase "UC-06 案内対象を抽出し案内を送る" as uc06

clerk -- f01
f01 -- uc01
f01 -- uc02
f01 -- uc04

clerk -- f02
f02 -- uc05
f02 -- uc06

@enduml
```

#### 商品開発の利用シーン

```plantuml
@startuml

title 利用シーン図 - 商品開発

left to right direction
skinparam actorStyle awesome

actor "専務" as exec
actor "職人・工場スタッフ" as worker

frame "企画会議" as f03
note right of f03
  販売実績・来店客の反応・冷凍在庫を見ながら
  次の商品を決める。企画の採否と理由を残す。
end note

frame "試作と仕様決定" as f04
note right of f04
  工場で試作し、試作結果・仕様・規格・原価を記録する。
  採用されたら商品として登録し、販路と価格を決める。
end note

usecase "UC-10 商品企画を登録し試作・評価を記録する" as uc10
usecase "UC-11 企画を商品として登録する" as uc11
usecase "UC-12 販売反応を照会する" as uc12
usecase "UC-17 期限・冷凍在庫を照会する" as uc17
usecase "UC-08 商品を登録・更新する" as uc08
usecase "UC-09 ギフトセット構成を登録する" as uc09

exec -- f03
f03 -- uc10
f03 -- uc12
f03 -- uc17

exec -- f04
worker -- f04
f04 -- uc10
f04 -- uc11
f04 -- uc08
f04 -- uc09

@enduml
```

#### EC 販売と卸売の利用シーン

```plantuml
@startuml

title 利用シーン図 - EC 販売と卸売

left to right direction
skinparam actorStyle awesome

actor "EC 担当" as ecstaff
actor "卸売営業" as sales

frame "EC 注文の処理" as f05
note right of f05
  兼務の EC 担当が 1 日 1〜2 回まとめて処理する。
  取り込まれた注文を確認し、顧客を統合し、
  引当・出荷指示・配送依頼を一連で行う。
end note

frame "取引先への提案と受注" as f06
note right of f06
  訪問先または電話でカット仕様・提案履歴を見ながら提案し、
  そのまま受注を登録する。受注から製造指示を発行する。
end note

frame "納品と請求" as f07
note right of f07
  納品時に納品書を出力し、売上を計上する。
  締めで請求データを確定し、経理が会計ソフトに渡す。
end note

usecase "UC-18 EC 注文を取り込む" as uc18
usecase "UC-19 EC 注文を引き当て出荷指示する" as uc19
usecase "UC-20 配送依頼を出し出荷を記録する" as uc20
usecase "UC-21 EC 顧客を顧客情報に統合する" as uc21
usecase "UC-22 取引先・カット仕様を登録する" as uc22
usecase "UC-23 提案履歴を記録・照会する" as uc23
usecase "UC-24 卸売受注を登録する" as uc24
usecase "UC-25 製造指示を発行する" as uc25
usecase "UC-26 出荷・納品を記録し納品書を出力する" as uc26
usecase "UC-27 請求データを作成し会計に渡す" as uc27

ecstaff -- f05
f05 -- uc18
f05 -- uc21
f05 -- uc19
f05 -- uc20

sales -- f06
f06 -- uc22
f06 -- uc23
f06 -- uc24
f06 -- uc25

sales -- f07
f07 -- uc26
f07 -- uc27

@enduml
```

#### 製造・在庫と経営管理の利用シーン

```plantuml
@startuml

title 利用シーン図 - 製造・在庫と経営管理

left to right direction
skinparam actorStyle awesome

actor "職人・工場スタッフ" as worker
actor "専務" as exec
actor "経理" as acct

frame "工場での入出庫と製造" as f08
note right of f08
  入荷・製造完成品の入庫、引当・出庫を工場の端末で記録する。
  製造指示は画面で確認し、紙と二重にしない。
  ロット・期限・温度帯・保管場所は現場の数え方に合わせる。
end note

frame "棚卸と冷凍在庫の確認" as f09
note right of f09
  定期的に棚卸を行い、差異を記録する。
  期限が近いロットのアラートを受け、
  冷凍在庫の消化状況を専務と共有する。
end note

frame "月次の経営会議と締め" as f10
note right of f10
  販路別（卸売・小売・EC）の売上・構成比、商品別・顧客別の
  実績を見て戦略の進み具合を確認する。
  経理は締めで請求データを確定し、会計ソフトに渡す。
end note

usecase "UC-13 入荷を記録し入庫する" as uc13
usecase "UC-14 製造完成品を入庫する" as uc14
usecase "UC-15 在庫を引き当て出庫する" as uc15
usecase "UC-16 棚卸を行う" as uc16
usecase "UC-17 期限・冷凍在庫を照会する" as uc17
usecase "UC-28 売上を販路別に計上する" as uc28
usecase "UC-29 販路別・商品別・顧客別売上を分析する" as uc29
usecase "UC-27 請求データを作成し会計に渡す" as uc27

worker -- f08
f08 -- uc13
f08 -- uc14
f08 -- uc15

worker -- f09
exec -- f09
f09 -- uc16
f09 -- uc17

exec -- f10
acct -- f10
f10 -- uc28
f10 -- uc29
f10 -- uc27

@enduml
```

### バリエーション・条件

システムの動作を左右するビジネス上の区分（バリエーション）と、主要な条件を整理します。食肉専門店の業務特性（計量売り・カット仕様・温度帯・ロット期限）はここに集約し、後続のドメインモデル設計で値オブジェクト・ビジネスルールの候補にします。

#### 販路

| 販路 | 説明 | 売上計上 | 顧客の種類 |
| :--- | :--- | :--- | :--- |
| 卸売 | 取引先への納品。請求は締めでまとめる | 納品時に計上、請求は締め単位 | 取引先 |
| 直営小売 | 直営小売店での対面販売 | 販売時に計上 | 最終消費者（匿名可） |
| EC | 自社ブランド EC 経由の注文 | 出荷時に計上 | 最終消費者（EC アカウント） |

#### 商品区分

| 区分 | 説明 | 販売単位 | 温度帯 | ギフトセット構成になれるか |
| :--- | :--- | :--- | :--- | :--- |
| 食肉（精肉） | 部位・用途ごとの生肉。カット仕様あり | 計量売り（g）、卸売はカット仕様 × 個数 | 冷蔵・冷凍 | 不可 |
| 加工品 | ハム・ソーセージ・ローストビーフなど自社ブランド | 個数・パック | 冷蔵・冷凍 | 可 |
| 総菜 | 揚げたて総菜。当日消費 | 個数・パック | 常温（当日） | 不可 |
| 半調理品 | 家庭で仕上げる半加工品 | パック | 冷蔵・冷凍 | 可 |
| ギフトセット | 加工品・半調理品の詰め合わせ。構成を持つ | セット | 構成商品の最も厳しい温度帯 | — |

#### 販売単位

| 単位 | 説明 | 価格の決まり方 |
| :--- | :--- | :--- |
| 計量売り | 実測重量（g）で販売。店頭の食肉 | 単価（円/100g）× 実測重量 |
| 個数売り | 個・パック・セット単位 | 単価 × 数量 |
| 仕様売り | 卸売のカット仕様（部位・形状・厚み・パッキング）× 個数または重量 | 取引先別の単価 × 数量 |

#### 温度帯

| 温度帯 | 説明 | 在庫・配送への影響 |
| :--- | :--- | :--- |
| 冷蔵 | 生肉・加工品・半調理品 | 期限が短い。冷蔵便 |
| 冷凍 | 冷凍在庫・冷凍加工品 | 期限が長い。冷凍便。消化計画の対象 |
| 常温 | 総菜（当日） | 在庫管理の対象外（当日完売前提） |

#### 在庫区分

| 区分 | 説明 | 入庫の契機 | 出庫の契機 |
| :--- | :--- | :--- | :--- |
| 原料 | 仕入れた食肉 | 入荷（UC-13） | 製造指示の引当（UC-15） |
| 仕掛 | 加工途中の半製品 | 製造工程（対象外：工程詳細はスコープ外） | — |
| 製品 | 加工品・半調理品・カット済み食肉 | 製造完了（UC-14） | 店頭販売・EC 注文・卸売受注の引当 |

#### 顧客の種類

| 種類 | 説明 | 識別 | 主な販路 |
| :--- | :--- | :--- | :--- |
| 最終消費者（店頭） | 直営小売店の来店客。匿名販売も許容する | 電話番号、会員番号（任意） | 直営小売 |
| 最終消費者（EC） | EC で注文した顧客。既存顧客と統合する | メールアドレス、電話番号 | EC |
| 取引先 | ホテル・旅館・飲食店・百貨店・スーパー・土産物店 | 取引先コード | 卸売 |

#### 主要な条件

| 条件 | 内容 | 関連 UC |
| :--- | :--- | :--- |
| 引当条件 | 同一商品・温度帯の製品在庫から、期限の近いロットを優先して引き当てる（先入先出） | UC-15、UC-19、UC-25 |
| 期限アラート条件 | 期限までの残日数が商品区分ごとの閾値（仮定：冷蔵 2 日、冷凍 30 日）を下回ったロットを通知する | UC-17 |
| 顧客統合条件 | EC 注文のメールアドレスまたは電話番号が既存顧客と一致した場合に統合候補とし、EC 担当が確定する | UC-21 |
| 案内抽出条件 | 購買履歴の商品区分・最終購入日・ギフト送付実績で対象を抽出する | UC-06 |
| 売上計上条件 | 販路ごとに計上タイミングが異なる（店頭：販売時、EC：出荷時、卸売：納品時） | UC-28 |
| 権限条件 | 顧客情報の閲覧・編集は役割（店舗スタッフ・EC 担当・専務など）ごとに制御し、閲覧を監査ログに残す | UC-30、UC-31 |

## システム境界

### ユースケース複合図

BUC・利用シーンから導いたシステムユースケース（UC）と、画面（boundary）・情報（entity）・条件（control）・イベント（interface）の関係を示します。

#### 店頭販売と顧客管理（BUC-01・02・03）

```plantuml
@startuml

title ユースケース複合図 - 店頭販売と顧客管理

left to right direction
skinparam actorStyle awesome

actor "店舗スタッフ" as clerk
agent "POS・レジ（任意）" as pos

frame "店頭での献立相談と販売" as f01
frame "閉店後の記録と案内の準備" as f02

usecase "UC-01 顧客を登録する" as uc01
usecase "UC-02 顧客を特定し購買履歴を照会する" as uc02
usecase "UC-04 店頭販売を記録する" as uc04
usecase "UC-05 提案内容・反応を記録する" as uc05
usecase "UC-06 案内対象を抽出し案内を送る" as uc06
usecase "UC-07 POS 販売データを取り込む" as uc07

boundary "顧客登録画面" as b_cust
boundary "顧客検索・履歴画面" as b_hist
boundary "店頭販売画面（計量売り対応）" as b_sale
boundary "提案記録画面" as b_prop
boundary "案内作成画面" as b_notice

entity "顧客" as e_cust
entity "店頭販売" as e_sale
entity "商品" as e_prod
entity "提案履歴" as e_prop
entity "案内" as e_notice
entity "売上" as e_sales

control "顧客識別ルール（電話番号・会員番号）" as c_id
control "計量売り価格計算" as c_price
control "案内抽出条件" as c_notice

interface "POS 販売データ受信" as i_pos
interface "案内送信（メール・LINE 等）" as i_send

clerk -- f01
f01 -- uc01
f01 -- uc02
f01 -- uc04
clerk -- f02
f02 -- uc05
f02 -- uc06

b_cust - uc01
uc01 -- e_cust
uc01 -- c_id

b_hist - uc02
uc02 -- e_cust
uc02 -- e_sale
uc02 -- e_prop

b_sale - uc04
uc04 -- e_sale
uc04 -- e_prod
uc04 -- e_cust
uc04 -- e_sales
uc04 -- c_price

b_prop - uc05
uc05 -- e_prop

b_notice - uc06
uc06 -- e_notice
uc06 -- c_notice
uc06 -- i_send

pos -- i_pos
i_pos - uc07
uc07 -- e_sale

@enduml
```

#### 商品管理と商品開発支援（BUC-04・05・06）

```plantuml
@startuml

title ユースケース複合図 - 商品管理と商品開発支援

left to right direction
skinparam actorStyle awesome

actor "専務" as exec
actor "職人・工場スタッフ" as worker
agent "自社ブランド EC" as ec

frame "企画会議" as f03
frame "試作と仕様決定" as f04

usecase "UC-08 商品を登録・更新する" as uc08
usecase "UC-09 ギフトセット構成を登録する" as uc09
usecase "UC-10 商品企画を登録し試作・評価を記録する" as uc10
usecase "UC-11 企画を商品として登録する" as uc11
usecase "UC-12 販売反応を照会する" as uc12

boundary "商品登録画面" as b_prod
boundary "ギフトセット構成画面" as b_gift
boundary "商品企画画面" as b_plan
boundary "販売反応照会画面" as b_react

entity "商品" as e_prod
entity "ギフトセット構成" as e_gift
entity "商品企画" as e_plan
entity "店頭販売" as e_sale
entity "提案履歴" as e_prop
entity "在庫ロット" as e_lot

control "商品区分・温度帯・販売単位ルール" as c_cat
control "ギフトセット温度帯決定ルール" as c_gift

interface "商品情報を EC に連携" as i_ec

exec -- f03
f03 -- uc10
f03 -- uc12
exec -- f04
worker -- f04
f04 -- uc10
f04 -- uc11
f04 -- uc08
f04 -- uc09

b_prod - uc08
uc08 -- e_prod
uc08 -- c_cat
uc08 -- i_ec
i_ec -- ec

b_gift - uc09
uc09 -- e_gift
uc09 -- e_prod
uc09 -- c_gift

b_plan - uc10
uc10 -- e_plan
uc10 -- e_lot

uc11 -- e_plan
uc11 -- e_prod
uc11 ..> uc08 : <<include>>

b_react - uc12
uc12 -- e_sale
uc12 -- e_prop

@enduml
```

#### 在庫管理（BUC-13・14・15）

```plantuml
@startuml

title ユースケース複合図 - 在庫管理

left to right direction
skinparam actorStyle awesome

actor "職人・工場スタッフ" as worker
actor "専務" as exec
actor "日時" as timer <<タイマー>>

frame "工場での入出庫と製造" as f08
frame "棚卸と冷凍在庫の確認" as f09

usecase "UC-13 入荷を記録し入庫する" as uc13
usecase "UC-14 製造完成品を入庫する" as uc14
usecase "UC-15 在庫を引き当て出庫する" as uc15
usecase "UC-16 棚卸を行う" as uc16
usecase "UC-17 期限・冷凍在庫を照会する" as uc17
usecase "UC-17a 期限を確認し通知する" as uc17a

boundary "入荷登録画面" as b_in
boundary "製造完了入庫画面" as b_done
boundary "引当・出庫画面" as b_out
boundary "棚卸画面" as b_count
boundary "在庫照会画面（期限・温度帯・冷凍）" as b_view

entity "入荷" as e_in
entity "在庫ロット" as e_lot
entity "製造指示" as e_po
entity "棚卸" as e_count
entity "仕入先" as e_sup

control "引当条件（先入先出）" as c_fifo
control "期限アラート条件" as c_exp
control "在庫区分・温度帯・保管場所" as c_loc

interface "期限アラート通知" as i_alert

worker -- f08
f08 -- uc13
f08 -- uc14
f08 -- uc15
worker -- f09
exec -- f09
f09 -- uc16
f09 -- uc17

b_in - uc13
uc13 -- e_in
uc13 -- e_lot
uc13 -- e_sup
uc13 -- c_loc

b_done - uc14
uc14 -- e_po
uc14 -- e_lot

b_out - uc15
uc15 -- e_lot
uc15 -- c_fifo

b_count - uc16
uc16 -- e_count
uc16 -- e_lot

b_view - uc17
uc17 -- e_lot

timer -- uc17a
uc17a -- e_lot
uc17a -- c_exp
uc17a -- i_alert
i_alert -- exec
i_alert -- worker

@enduml
```

#### EC 注文取込（BUC-07・08・09）

```plantuml
@startuml

title ユースケース複合図 - EC 注文取込

left to right direction
skinparam actorStyle awesome

actor "EC 担当" as ecstaff
agent "自社ブランド EC" as ec
agent "配送業者システム" as carrier

frame "EC 注文の処理" as f05

usecase "UC-18 EC 注文を取り込む" as uc18
usecase "UC-19 EC 注文を引き当て出荷指示する" as uc19
usecase "UC-20 配送依頼を出し出荷を記録する" as uc20
usecase "UC-21 EC 顧客を顧客情報に統合する" as uc21
usecase "UC-15 在庫を引き当て出庫する" as uc15
usecase "UC-06 案内対象を抽出し案内を送る" as uc06

boundary "EC 注文一覧画面" as b_orders
boundary "出荷指示画面" as b_ship
boundary "顧客統合画面" as b_merge

entity "EC 注文" as e_ec
entity "顧客" as e_cust
entity "在庫ロット" as e_lot
entity "出荷・納品" as e_shipment
entity "売上" as e_sales

control "顧客統合条件" as c_merge
control "温度帯別配送方法" as c_temp

interface "EC 注文受信" as i_ec_in
interface "配送依頼送信" as i_carrier
interface "出荷通知（EC へ）" as i_ec_out

ec -- i_ec_in
i_ec_in - uc18
uc18 -- e_ec

ecstaff -- f05
f05 -- uc18
f05 -- uc21
f05 -- uc19
f05 -- uc20

b_orders - uc18
b_merge - uc21
uc21 -- e_ec
uc21 -- e_cust
uc21 -- c_merge

b_ship - uc19
uc19 -- e_ec
uc19 -- e_lot
uc19 ..> uc15 : <<include>>

uc20 -- e_shipment
uc20 -- e_sales
uc20 -- c_temp
uc20 -- i_carrier
i_carrier -- carrier
uc20 -- i_ec_out
i_ec_out -- ec

f05 -- uc06
uc06 -- e_cust

@enduml
```

#### 卸売受注〜納品（BUC-10・11・12）

```plantuml
@startuml

title ユースケース複合図 - 卸売受注〜納品

left to right direction
skinparam actorStyle awesome

actor "卸売営業" as sales
actor "職人・工場スタッフ" as worker
actor "経理" as acct
agent "会計ソフト" as accounting

frame "取引先への提案と受注" as f06
frame "納品と請求" as f07

usecase "UC-22 取引先・カット仕様を登録する" as uc22
usecase "UC-23 提案履歴を記録・照会する" as uc23
usecase "UC-24 卸売受注を登録する" as uc24
usecase "UC-25 製造指示を発行する" as uc25
usecase "UC-14 製造完成品を入庫する" as uc14
usecase "UC-26 出荷・納品を記録し納品書を出力する" as uc26
usecase "UC-27 請求データを作成し会計に渡す" as uc27

boundary "取引先・カット仕様画面" as b_cust
boundary "提案履歴画面" as b_prop
boundary "受注登録画面" as b_order
boundary "製造指示画面" as b_po
boundary "納品登録画面" as b_ship
boundary "請求確定画面" as b_inv
boundary "納品書（帳票）" as r_slip

entity "取引先" as e_cust
entity "カット仕様" as e_spec
entity "提案履歴" as e_prop
entity "卸売受注" as e_order
entity "製造指示" as e_po
entity "在庫ロット" as e_lot
entity "出荷・納品" as e_shipment
entity "売上" as e_sales
entity "請求データ" as e_inv

control "取引先別単価・締め日" as c_price
control "受注から製造指示への展開ルール" as c_po

interface "請求・売上データ出力" as i_acc

sales -- f06
f06 -- uc22
f06 -- uc23
f06 -- uc24
f06 -- uc25
sales -- f07
f07 -- uc26
f07 -- uc27
acct -- f07

b_cust - uc22
uc22 -- e_cust
uc22 -- e_spec

b_prop - uc23
uc23 -- e_prop
uc23 -- e_cust

b_order - uc24
uc24 -- e_order
uc24 -- e_spec
uc24 -- c_price

b_po - uc25
uc25 -- e_order
uc25 -- e_po
uc25 -- c_po
worker -- b_po
uc14 -- e_po
uc14 -- e_lot

b_ship - uc26
uc26 -- e_order
uc26 -- e_shipment
uc26 -- e_sales
uc26 -- e_lot
uc26 -- r_slip

b_inv - uc27
uc27 -- e_inv
uc27 -- e_sales
uc27 -- i_acc
i_acc -- accounting

@enduml
```

#### 売上計上・分析と共通機能（BUC-16・17）

```plantuml
@startuml

title ユースケース複合図 - 売上計上・分析と共通機能

left to right direction
skinparam actorStyle awesome

actor "専務" as exec
actor "社長" as president
actor "経理" as acct

frame "月次の経営会議と締め" as f10

usecase "UC-28 売上を販路別に計上する" as uc28
usecase "UC-29 販路別・商品別・顧客別売上を分析する" as uc29
usecase "UC-30 利用者と権限を管理する" as uc30
usecase "UC-31 監査ログを照会する" as uc31

boundary "販路別売上ダッシュボード" as b_dash
boundary "売上明細・集計画面" as b_detail
boundary "利用者・権限管理画面" as b_user
boundary "監査ログ画面" as b_audit

entity "売上" as e_sales
entity "店頭販売" as e_sale
entity "EC 注文" as e_ec
entity "出荷・納品" as e_shipment
entity "利用者" as e_user
entity "監査ログ" as e_audit

control "売上計上条件（販路別タイミング）" as c_post
control "権限条件（役割別）" as c_role

exec -- f10
president -- f10
acct -- f10
f10 -- uc29

uc28 -- e_sales
uc28 -- e_sale
uc28 -- e_ec
uc28 -- e_shipment
uc28 -- c_post

b_dash - uc29
b_detail - uc29
uc29 -- e_sales

exec -- uc30
b_user - uc30
uc30 -- e_user
uc30 -- c_role

exec -- uc31
b_audit - uc31
uc31 -- e_audit

@enduml
```

#### システムユースケース一覧

| ID | ユースケース | 主アクター | BUC | 画面・帳票 | 主な情報 | Phase |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| UC-01 | 顧客を登録する | 店舗スタッフ | BUC-01 | 顧客登録画面 | 顧客 | 1 |
| UC-02 | 顧客を特定し購買履歴を照会する | 店舗スタッフ | BUC-01・02 | 顧客検索・履歴画面 | 顧客、店頭販売、提案履歴 | 1 |
| UC-03 | 商品を検索する | 店舗スタッフ | BUC-01 | 店頭販売画面（内包） | 商品 | 1 |
| UC-04 | 店頭販売を記録する（計量売り・顧客紐づけ） | 店舗スタッフ | BUC-01 | 店頭販売画面 | 店頭販売、商品、顧客、売上 | 1 |
| UC-05 | 提案内容・反応を記録する | 店舗スタッフ | BUC-02 | 提案記録画面 | 提案履歴 | 1 |
| UC-06 | 案内対象を抽出し案内を送る | 店舗スタッフ、EC 担当 | BUC-03・09 | 案内作成画面 | 顧客、案内 | 1 |
| UC-07 | POS 販売データを取り込む | POS（外部） | BUC-01 | — | 店頭販売 | 1（POS 導入時） |
| UC-08 | 商品を登録・更新する | 専務 | BUC-05 | 商品登録画面 | 商品 | 1 |
| UC-09 | ギフトセット構成を登録する | 専務 | BUC-05 | ギフトセット構成画面 | ギフトセット構成、商品 | 1 |
| UC-10 | 商品企画を登録し試作・評価を記録する | 専務、職人 | BUC-04 | 商品企画画面 | 商品企画、在庫ロット | 2 |
| UC-11 | 企画を商品として登録する | 専務 | BUC-05 | 商品企画画面 | 商品企画、商品 | 2 |
| UC-12 | 販売反応を照会する | 専務 | BUC-06 | 販売反応照会画面 | 店頭販売、提案履歴 | 2 |
| UC-13 | 入荷を記録し入庫する | 職人・工場スタッフ | BUC-13 | 入荷登録画面 | 入荷、在庫ロット、仕入先 | 2 |
| UC-14 | 製造完成品を入庫する | 職人・工場スタッフ | BUC-14 | 製造完了入庫画面 | 製造指示、在庫ロット | 2 |
| UC-15 | 在庫を引き当て出庫する | 職人・工場スタッフ、システム | BUC-14 | 引当・出庫画面 | 在庫ロット | 2 |
| UC-16 | 棚卸を行う | 職人・工場スタッフ | BUC-15 | 棚卸画面 | 棚卸、在庫ロット | 2 |
| UC-17 | 期限・冷凍在庫を照会する | 職人、専務 | BUC-15 | 在庫照会画面 | 在庫ロット | 2 |
| UC-17a | 期限を確認し通知する | 日時（タイマー） | BUC-15 | — | 在庫ロット | 2 |
| UC-18 | EC 注文を取り込む | EC（外部）、EC 担当 | BUC-08 | EC 注文一覧画面 | EC 注文 | 2 |
| UC-19 | EC 注文を引き当て出荷指示する | EC 担当 | BUC-08 | 出荷指示画面 | EC 注文、在庫ロット | 2 |
| UC-20 | 配送依頼を出し出荷を記録する | EC 担当 | BUC-08 | 出荷指示画面 | 出荷・納品、売上 | 2 |
| UC-21 | EC 顧客を顧客情報に統合する | EC 担当 | BUC-08 | 顧客統合画面 | EC 注文、顧客 | 2 |
| UC-22 | 取引先・カット仕様を登録する | 卸売営業 | BUC-10 | 取引先・カット仕様画面 | 取引先、カット仕様 | 3 |
| UC-23 | 提案履歴を記録・照会する | 卸売営業 | BUC-10 | 提案履歴画面 | 提案履歴、取引先 | 3 |
| UC-24 | 卸売受注を登録する | 卸売営業 | BUC-11 | 受注登録画面 | 卸売受注、カット仕様 | 3 |
| UC-25 | 製造指示を発行する | 卸売営業 | BUC-11 | 製造指示画面 | 卸売受注、製造指示 | 3 |
| UC-26 | 出荷・納品を記録し納品書を出力する | 卸売営業 | BUC-12 | 納品登録画面、納品書 | 卸売受注、出荷・納品、売上 | 3 |
| UC-27 | 請求データを作成し会計に渡す | 経理 | BUC-12・17 | 請求確定画面 | 請求データ、売上 | 3 |
| UC-28 | 売上を販路別に計上する | システム（各販売 UC から） | BUC-16 | — | 売上 | 1（店頭）、2（EC）、3（卸売） |
| UC-29 | 販路別・商品別・顧客別売上を分析する | 専務、社長 | BUC-16 | 販路別売上ダッシュボード、売上明細・集計画面 | 売上 | 3（簡易版は 1） |
| UC-30 | 利用者と権限を管理する | 専務 | — | 利用者・権限管理画面 | 利用者 | 1 |
| UC-31 | 監査ログを照会する | 専務 | — | 監査ログ画面 | 監査ログ | 1 |

### 画面・帳票モデル

#### 画面一覧

| 画面 | 主な利用者 | 端末 | 対応 UC | Phase | 備考 |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 店頭販売画面（計量売り対応） | 店舗スタッフ | タブレット | UC-03、UC-04 | 1 | 商品検索・計量入力・顧客紐づけ・会計を 1 画面で完結。30 分の説明で使えることを受け入れ基準にする |
| 顧客検索・履歴画面 | 店舗スタッフ、EC 担当 | タブレット・PC | UC-02 | 1 | 電話番号・会員番号・氏名で検索。購買履歴と提案履歴を時系列で表示 |
| 顧客登録画面 | 店舗スタッフ | タブレット | UC-01 | 1 | 最小項目（氏名・電話番号）で登録でき、後から補える |
| 提案記録画面 | 店舗スタッフ | タブレット | UC-05 | 1 | 提案した商品・調理法・反応を記録 |
| 案内作成画面 | 店舗スタッフ、EC 担当 | PC | UC-06 | 1 | 抽出条件の指定、対象一覧、送信 |
| 商品登録画面 | 専務 | PC | UC-08 | 1 | 区分・温度帯・販売単位・販路・価格 |
| ギフトセット構成画面 | 専務 | PC | UC-09 | 1 | 構成商品と数量、温度帯の自動決定 |
| 利用者・権限管理画面 | 専務 | PC | UC-30 | 1 | 役割（店舗スタッフ・EC 担当・卸売営業・工場・経理・経営）の割当 |
| 監査ログ画面 | 専務 | PC | UC-31 | 1 | 顧客情報の閲覧・編集ログ |
| 販路別売上ダッシュボード（簡易） | 専務、社長 | PC | UC-29 | 1（簡易）、3 | Phase 1 は店頭売上の日次・月次。Phase 3 で販路別構成比・商品別・顧客別 |
| 商品企画画面 | 専務、職人 | PC・タブレット | UC-10、UC-11 | 2 | 企画・試作結果・評価・仕様・原価、商品への昇格 |
| 販売反応照会画面 | 専務 | PC | UC-12 | 2 | 商品別の販売実績と提案履歴の反応 |
| 入荷登録画面 | 職人・工場スタッフ | タブレット | UC-13 | 2 | 仕入先・商品・数量・ロット・期限・保管場所 |
| 製造完了入庫画面 | 職人・工場スタッフ | タブレット | UC-14 | 2 | 製造指示を選んで完成数量・ロットを入庫 |
| 引当・出庫画面 | 職人・工場スタッフ | タブレット | UC-15 | 2 | 先入先出の引当候補を提示し確定 |
| 棚卸画面 | 職人・工場スタッフ | タブレット | UC-16 | 2 | 保管場所ごとの実数入力と差異表示 |
| 在庫照会画面 | 職人、専務 | PC・タブレット | UC-17 | 2 | 温度帯・区分・期限・保管場所で絞り込み。冷凍在庫の推移 |
| EC 注文一覧画面 | EC 担当 | PC | UC-18 | 2 | 取込済み注文の一覧と状態 |
| 顧客統合画面 | EC 担当 | PC | UC-21 | 2 | 統合候補の提示と確定 |
| 出荷指示画面 | EC 担当 | PC | UC-19、UC-20 | 2 | 引当・出荷指示・配送依頼・出荷記録 |
| 取引先・カット仕様画面 | 卸売営業 | PC・タブレット | UC-22 | 3 | 取引先情報、納品条件、カット仕様の登録 |
| 提案履歴画面 | 卸売営業 | PC・タブレット | UC-23 | 3 | 取引先別の提案履歴の記録・照会 |
| 受注登録画面 | 卸売営業 | PC・タブレット | UC-24 | 3 | カット仕様を引用して受注明細を登録 |
| 製造指示画面 | 卸売営業、職人 | PC・タブレット | UC-25 | 3 | 受注から製造指示を発行、工場で確認 |
| 納品登録画面 | 卸売営業 | PC・タブレット | UC-26 | 3 | 出荷・納品の記録と納品書出力 |
| 請求確定画面 | 経理 | PC | UC-27 | 3 | 締め日ごとの請求データ確定と出力 |
| 売上明細・集計画面 | 専務、経理 | PC | UC-29 | 3 | 販路・商品・顧客・期間での集計 |

#### 帳票一覧

| 帳票 | 出力契機 | 対応 UC | Phase | 内容 |
| :--- | :--- | :--- | :--- | :--- |
| 納品書 | 納品登録時 | UC-26 | 3 | 取引先、納品日、商品・カット仕様・数量・単価・金額 |
| 請求データ（会計ソフト取込形式） | 締め確定時 | UC-27 | 3 | 取引先別の請求明細。形式は会計ソフト選定後に確定 |
| 売上データ（会計ソフト取込形式） | 日次・月次 | UC-27、UC-28 | 1（店頭）、3 | 販路別の売上集計 |
| 棚卸表 | 棚卸時 | UC-16 | 2 | 保管場所ごとの帳簿数・実数・差異 |
| 製造指示書（画面表示・必要時に印刷） | 製造指示発行時 | UC-25 | 3 | カット仕様、数量、納期 |
| 販路別売上レポート | 月次 | UC-29 | 3 | 販路別売上・構成比、商品別・顧客別ランキング |

### イベントモデル

システムが外部システム・時間から受け取るイベントと、外部に発信するイベントを整理します。連携は疎結合（取込・出力）に限定し、連携先の仕様が決まるまで形式（API／CSV）は仮定とします。

| イベント | 方向 | 相手 | 契機 | 対応 UC | 形式（仮定） | Phase |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| POS 販売データ受信 | 受信 | POS・レジ（任意） | 販売確定時または日次バッチ | UC-07 | API または CSV | 1（POS 導入時） |
| EC 注文受信 | 受信 | 自社ブランド EC | 注文確定時（Webhook）または定期取込 | UC-18 | API 優先、なければ CSV | 2 |
| 商品情報連携 | 送信 | 自社ブランド EC | 商品登録・更新時 | UC-08 | API または CSV | 2 |
| 出荷通知 | 送信 | 自社ブランド EC | 出荷記録時 | UC-20 | API または CSV | 2 |
| 配送依頼送信 | 送信 | 配送業者システム | 出荷指示確定時 | UC-20 | 配送業者の取込形式 | 2 |
| 期限アラート通知 | 内部発信 | 専務、職人・工場スタッフ | 日次（タイマー） | UC-17a | 画面通知・メール | 2 |
| 案内送信 | 送信 | 顧客（メール・LINE 等） | 案内作成時 | UC-06 | メール配信サービス等（選定は Phase 1） | 1 |
| 請求・売上データ出力 | 送信 | 会計ソフト | 締め確定時、日次・月次 | UC-27、UC-28 | CSV または API | 1（売上）、3（請求） |

## システム

### 情報モデル

システムが扱う情報（エンティティ）と関係を示します。ビジネスアーキテクチャの情報マップ（14 エンティティ）を、ユースケース複合図で使った情報で拡張したものです。後続のデータモデル設計・ドメインモデル設計の基礎になります。

```plantuml
@startuml

title 情報モデル図 - B 社 販売管理システム

left to right direction

' 顧客関連
entity "顧客（最終消費者）" as consumer
entity "案内" as notice
entity "取引先" as customer
entity "カット仕様" as spec
entity "提案履歴" as proposal
entity "仕入先" as supplier

' 商品関連
entity "商品" as product
entity "ギフトセット構成" as giftset
entity "商品企画" as plan
entity "レシピ・調理提案" as recipe

' 在庫・製造関連
entity "入荷" as arrival
entity "在庫ロット" as lot
entity "棚卸" as stocktake
entity "製造指示" as prodorder

' 販売・出荷関連
entity "店頭販売" as retailsale
entity "EC 注文" as ecorder
entity "卸売受注" as order
entity "出荷・納品" as shipment
entity "請求データ" as invoice
entity "売上" as sales

' 共通
entity "利用者" as user
entity "監査ログ" as audit

' 顧客関連
consumer -- retailsale : 購入する
consumer -- ecorder : 注文する
consumer -- notice : 受け取る
consumer -- proposal : 提案を受ける
customer -- proposal : 提案を受ける
customer -- spec : 持つ
customer -- order : 発注する
supplier -- arrival : 納入する

' 商品関連
product -- giftset : 構成する
plan -- product : 商品になる
recipe -- product : 使う
proposal -- recipe : 参照する
product -- lot : 保有する

' 在庫・製造関連
arrival -- lot : 入庫する
prodorder -- lot : 引当・入庫する
stocktake -- lot : 数える
order -- prodorder : 製造を指示する
spec -- order : 引用される

' 販売・出荷関連
retailsale -- product : 販売する
retailsale -- lot : 引き当てる
ecorder -- product : 注文する
ecorder -- lot : 引き当てる
ecorder -- shipment : 発送する
order -- shipment : 納品する
shipment -- invoice : 請求する
retailsale -- sales : 計上する
shipment -- sales : 計上する

' 共通
user -- audit : 記録される

@enduml
```

#### エンティティ一覧

| エンティティ | 説明 | 主な情報 | 主な UC | Phase |
| :--- | :--- | :--- | :--- | :--- |
| 顧客（最終消費者） | 直営小売店・EC の買い手。匿名販売も許容 | 氏名、電話番号、会員番号、メールアドレス、ギフト送付先、嗜好 | UC-01、02、21 | 1 |
| 案内 | 顧客への季節商品・ギフトの案内 | 対象顧客、内容、送信日、反応 | UC-06 | 1 |
| 取引先 | 卸売先 | 取引先コード、納品条件、締め日、単価 | UC-22 | 3 |
| カット仕様 | 取引先ごとの部位・形状・厚み・パッキング | 取引先、部位、仕様、単価 | UC-22、24 | 3 |
| 提案履歴 | 取引先へのメニュー提案、来店客への調理提案と反応 | 提案先、提案内容、使う商品、反応、日付 | UC-05、23 | 1（店頭）、3（卸売） |
| 仕入先 | 食肉の仕入れ元 | 取扱部位、取引条件 | UC-13 | 2 |
| 商品 | 食肉・加工品・総菜・半調理品・ギフトセット | 区分、温度帯、販売単位、販路、価格、規格、原価 | UC-08 | 1 |
| ギフトセット構成 | 詰め合わせの内訳 | 構成商品、数量 | UC-09 | 1 |
| 商品企画 | 企画から商品登録までの記録 | 企画内容、試作結果、評価、採否、仕様・原価 | UC-10、11 | 2 |
| レシピ・調理提案 | 調理法・メニューの蓄積 | 使う商品、手順、対象（B to B／B to C） | UC-05、23 | 1（記録）、2（蓄積） |
| 入荷 | 仕入先からの入荷 | 仕入先、商品、数量、単価、日付 | UC-13 | 2 |
| 在庫ロット | ロット単位の在庫 | 商品、在庫区分、温度帯、数量、保管場所、期限、入庫元 | UC-13〜17 | 2 |
| 棚卸 | 棚卸の記録 | 日付、保管場所、帳簿数、実数、差異 | UC-16 | 2 |
| 製造指示 | 工場への指示 | 受注または企画、商品、カット仕様、数量、納期、状態 | UC-14、25 | 3（卸売）、2（完成入庫） |
| 店頭販売 | 直営小売店での販売 | 日時、商品、数量・重量、金額、顧客、担当者 | UC-04、07 | 1 |
| EC 注文 | 自社ブランド EC の注文 | 注文番号、商品、数量、配送先、温度帯、状態、顧客 | UC-18〜21 | 2 |
| 卸売受注 | 取引先からの注文 | 取引先、明細（商品・カット仕様・数量・単価）、納期、状態 | UC-24〜26 | 3 |
| 出荷・納品 | 取引先への納品と EC 注文の発送 | 出荷日、配送方法、温度帯、配送番号 | UC-20、26 | 2・3 |
| 請求データ | 締め単位の請求 | 取引先、期間、明細、金額、確定日 | UC-27 | 3 |
| 売上 | 販路別の売上 | 販路、日付、商品、顧客または取引先、金額、元伝票 | UC-28、29 | 1 |
| 利用者 | システム利用者 | 氏名、役割、所属 | UC-30 | 1 |
| 監査ログ | 顧客情報などの閲覧・編集記録 | 利用者、操作、対象、日時 | UC-31 | 1 |

### 状態モデル

業務で状態を持つ主要なエンティティの状態遷移を、状態を変える UC とともに示します。

#### 卸売受注の状態遷移

```plantuml
@startuml

title 状態モデル図 - 卸売受注

[*] --> 受注済 : UC-24 卸売受注を登録する

受注済 --> 製造指示済 : UC-25 製造指示を発行する
製造指示済 --> 製造完了 : UC-14 製造完成品を入庫する
製造完了 --> 出荷済 : UC-26 出荷・納品を記録する
出荷済 --> 納品済 : UC-26 納品を確定する（売上計上）
納品済 --> 請求済 : UC-27 請求データを作成する

受注済 --> 取消 : UC-24 受注を取り消す
製造指示済 --> 取消 : UC-24 受注を取り消す\n[製造着手前]

請求済 --> [*]
取消 --> [*]

@enduml
```

#### EC 注文の状態遷移

```plantuml
@startuml

title 状態モデル図 - EC 注文

[*] --> 取込済 : UC-18 EC 注文を取り込む

取込済 --> 顧客確定 : UC-21 EC 顧客を顧客情報に統合する
顧客確定 --> 引当済 : UC-19 在庫を引き当てる\n[在庫あり]
顧客確定 --> 引当待ち : UC-19 在庫を引き当てる\n[在庫なし]
引当待ち --> 引当済 : UC-14 製造完成品を入庫する → UC-19 再引当
引当済 --> 出荷指示済 : UC-19 出荷指示する
出荷指示済 --> 出荷済 : UC-20 配送依頼を出し出荷を記録する（売上計上）
出荷済 --> 配送完了 : 配送業者の配送完了通知

取込済 --> キャンセル : EC 側のキャンセル受信
顧客確定 --> キャンセル : EC 側のキャンセル受信
引当待ち --> キャンセル : EC 側のキャンセル受信

配送完了 --> [*]
キャンセル --> [*]

@enduml
```

#### 商品企画の状態遷移

```plantuml
@startuml

title 状態モデル図 - 商品企画

[*] --> 企画中 : UC-10 商品企画を登録する

state 試作評価 {
  [*] --> 試作中
  試作中 --> 評価中 : UC-10 試作結果を記録する
  評価中 --> 試作中 : UC-10 企画を見直す
}

企画中 --> 試作評価 : UC-10 試作を依頼する
試作評価 --> 採用 : UC-10 採用を記録する
試作評価 --> 見送り : UC-10 見送りを記録する
採用 --> 商品登録済 : UC-11 企画を商品として登録する
商品登録済 --> 販売中 : UC-08 販路・価格を設定し販売開始する
販売中 --> 販売終了 : UC-08 販売を終了する

販売終了 --> [*]
見送り --> [*]

@enduml
```

#### 在庫ロットの状態遷移

```plantuml
@startuml

title 状態モデル図 - 在庫ロット

[*] --> 引当可 : UC-13 入荷を記録し入庫する\nUC-14 製造完成品を入庫する

引当可 --> 一部引当 : UC-15 在庫を引き当てる\n[残数 > 0]
一部引当 --> 一部引当 : UC-15 在庫を引き当てる\n[残数 > 0]
引当可 --> 引当済 : UC-15 在庫を引き当てる\n[残数 = 0]
一部引当 --> 引当済 : UC-15 在庫を引き当てる\n[残数 = 0]
引当済 --> 出庫済 : UC-15 出庫する

引当可 --> 期限間近 : UC-17a 期限を確認し通知する\n[残日数 < 閾値]
一部引当 --> 期限間近 : UC-17a 期限を確認し通知する\n[残日数 < 閾値]
期限間近 --> 引当済 : UC-15 在庫を引き当てる（消化）
期限間近 --> 期限切れ : UC-17a 期限を確認する\n[期限 < 今日]
期限切れ --> 廃棄 : UC-16 棚卸で廃棄を記録する

出庫済 --> [*]
廃棄 --> [*]

@enduml
```

## トレーサビリティ

要求からビジネスユースケース、システムユースケース、情報までの対応と、インセプションデッキの Phase との対応を示します。後続のユースケース詳細化（`analyzing-usecases`）では、この表の UC を起点にシステムユースケース記述とユーザーストーリーを作成します。

| 要求 | BUC | UC | 主な情報 | Phase |
| :--- | :--- | :--- | :--- | :--- |
| REQ-01、REQ-02 | BUC-01、BUC-02 | UC-01、02、03、04、05、07 | 顧客、店頭販売、商品、提案履歴 | 1 |
| REQ-03 | BUC-03、BUC-09 | UC-06 | 顧客、案内 | 1 |
| REQ-11 | BUC-05 | UC-08、09 | 商品、ギフトセット構成 | 1 |
| REQ-13 | — | UC-30、31 | 利用者、監査ログ | 1 |
| REQ-10、REQ-18 | BUC-16 | UC-28、29（簡易） | 売上 | 1 |
| REQ-06、REQ-11、REQ-12 | BUC-04、05、06 | UC-10、11、12、17 | 商品企画、商品、在庫ロット | 2 |
| REQ-04、REQ-05 | BUC-13、14、15 | UC-13、14、15、16、17、17a | 入荷、在庫ロット、棚卸、製造指示 | 2 |
| REQ-14、REQ-15、REQ-16 | BUC-07、08 | UC-18、19、20、21 | EC 注文、顧客、在庫ロット、出荷・納品 | 2 |
| REQ-07、REQ-08、REQ-09 | BUC-10、11、12 | UC-22、23、24、25、26 | 取引先、カット仕様、提案履歴、卸売受注、製造指示、出荷・納品 | 3 |
| REQ-17、REQ-18 | BUC-12、17 | UC-27、28 | 請求データ、売上 | 3 |
| REQ-10 | BUC-16 | UC-29 | 売上 | 3 |

**MVP（Phase 1）の境界**：UC-01〜09、UC-28（店頭）、UC-29（簡易）、UC-30、UC-31。インセプションデッキ「初回リリースに必要なもの」（商品管理・顧客管理・店頭販売・権限管理と監査ログ）と一致します。

## 未決事項

要件定義の段階で仮定を置いた項目と、各 Phase 着手前に決める項目です。

| # | 項目 | 本書の仮定 | 決定時期 | 決定者 |
| :--- | :--- | :--- | :--- | :--- |
| 1 | 店頭販売の入力手段 | 本システムのタブレット画面。POS 導入時は UC-07 で連携 | ステークホルダーレビュー（Phase 0） | 専務、店舗スタッフ |
| 2 | 顧客の識別方法 | 電話番号＋任意の会員番号。EC はメール・電話番号で統合 | ステークホルダーレビュー（Phase 0） | 専務 |
| 3 | 案内の送信手段 | メール配信サービス等。LINE は候補 | Phase 1 着手前 | 専務 |
| 4 | 会計ソフトとの連携形式 | CSV。API があれば API | Phase 1 着手前（売上）、Phase 3 着手前（請求） | 経理、開発チーム |
| 5 | EC 基盤と連携方式 | API 優先。在庫連動は Phase 2 では行わない（引当は本システム側） | Phase 2 着手前 | 専務、EC 担当 |
| 6 | 期限アラートの閾値 | 冷蔵 2 日、冷凍 30 日 | Phase 2 着手前 | 職人・工場スタッフ |
| 7 | 製造指示と工場の境界 | 受注明細単位で製造指示を発行し、完成入庫で閉じる。工程管理は対象外 | Phase 3 着手前 | 職人・工場スタッフ、卸売営業 |
| 8 | 請求・入金の範囲 | 請求データの作成・出力まで。請求書発行と入金消込は会計ソフト | Phase 3 着手前 | 経理 |

## 次のステップ

| 次のアクション | スキル | 備考 |
| :--- | :--- | :--- |
| ステークホルダーレビュー | — | 未決事項 1・2 の仮定と、UC 一覧・画面一覧の Phase 割当を検証する |
| ユースケース・ユーザーストーリーの詳細化 | `analyzing-usecases` | Phase 1 の UC-01〜09、28〜31 から完全形式のユースケース記述とユーザーストーリーを作成する |
| アーキテクチャ設計 | `analyzing-architecture` | ユースケース複合図の境界（画面・イベント）を入力に、バックエンド・フロントエンド・連携方式を設計する |
| データモデル設計 | `analyzing-data-model` | 情報モデル・エンティティ一覧を入力に ER 図・テーブル定義を作成する |
| ドメインモデル設計 | `analyzing-domain-model` | バリエーション・条件（販売単位・温度帯・引当条件）を値オブジェクト・ビジネスルールの候補として集約を設計する |
| UI 設計 | `analyzing-ui-design` | 画面一覧を入力に、店頭販売画面から画面遷移・画面イメージを作成する |
| ADR の作成 | `creating-adr` | 「商品・在庫の一元モデル」「店頭販売は自前画面（POS は連携）」「EC はモール非依存・在庫は本システム側で引当」 |
