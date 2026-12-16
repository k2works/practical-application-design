// @ts-check
/** 顧客の詳細から、選んだ顧客を店頭販売の画面へ渡す。渡すのはこのタブの中だけ（URL にもサーバーにも出さない）。 */
import { 顧客の受け渡し } from '../retail-sale/customer-handoff.js';

const ボタン = /** @type {HTMLButtonElement | null} */ (document.getElementById('pick-customer'));
ボタン?.addEventListener('click', () => {
  顧客の受け渡し.渡す(window.sessionStorage, { number: ボタン.dataset.number ?? '', name: ボタン.dataset.name ?? '' });
  window.location.assign('/retail-sales');
});
