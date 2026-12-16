-- 紙の控えからの後入力の印（US-47）。販売は追記だけの表なので、記録するときに付ける。既存の販売は後入力ではない。
ALTER TABLE "店頭販売データ" ADD COLUMN "後入力" BOOLEAN DEFAULT FALSE NOT NULL;
COMMENT ON COLUMN "店頭販売データ"."後入力" IS '紙の控えから、あとで入力した販売。控え番号は外部システム「紙の控え」の外部伝票番号に持つ';
