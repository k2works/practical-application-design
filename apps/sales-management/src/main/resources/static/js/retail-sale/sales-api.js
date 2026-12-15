// @ts-check
/** 検索、下書きの評価、確定の呼び出し。画面を知らない。 */
import { 呼び出す } from '../shared/http.js';

/** @param {string} 名称 @param {string} 区分 空なら区分で絞らない @param {AbortSignal} signal */
export const 商品を探す = (名称, 区分, signal) =>
  呼び出す(`/api/v1/products?name=${encodeURIComponent(名称)}&category=${encodeURIComponent(区分)}`, {
    timeoutMs: 5000,
    signal,
  });

/** @param {unknown} 要求 @param {AbortSignal} signal */
export const 評価する = (要求, signal) =>
  呼び出す('/api/v1/retail-sales/preview', { method: 'POST', body: 要求, timeoutMs: 5000, signal });

/** @param {unknown} 要求 */
export const 確定する = (要求) =>
  呼び出す('/api/v1/retail-sales', { method: 'POST', body: 要求, timeoutMs: 15000 });
