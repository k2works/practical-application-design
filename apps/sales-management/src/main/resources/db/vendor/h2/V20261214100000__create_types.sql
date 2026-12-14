-- 区分の型。定義の書き方だけが DB で違うので、ここだけを分ける（表の定義は db/migration で共通）。
CREATE DOMAIN "取引先区分" AS ENUM ('顧客', '仕入先');
CREATE DOMAIN "顧客区分" AS ENUM ('最終消費者', '事業者');
CREATE DOMAIN "利用者状態" AS ENUM ('有効', '停止');
CREATE DOMAIN "役割" AS ENUM ('店舗スタッフ', 'EC 担当', '卸売営業', '工場', '経理', '経営', '管理者');
CREATE DOMAIN "税率区分" AS ENUM ('標準税率', '軽減税率', '非課税');
CREATE DOMAIN "監査操作" AS ENUM ('閲覧', '登録', '更新', '取消', '価格変更', '権限変更', 'ログイン成功', 'ログイン失敗');
