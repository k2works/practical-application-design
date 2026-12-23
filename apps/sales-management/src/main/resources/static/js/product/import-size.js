// 大きいファイルは、受け付ける側が本文を読む前に断り、理由を画面に出せない。送る前に確かめる（上限はサーバーでも確かめる）。
// 送るときはボタンを無効にし、押し直して同じ商品を二重に登録しないようにする。
const input = document.querySelector('input[type="file"][name="file"]');
const tooLargeMessage = document.getElementById('too-large');
const busyMessage = document.getElementById('busy');
const button = input.form.querySelector('button[type="submit"]');
input.form.addEventListener('submit', (event) => {
  const tooLarge = input.files.length > 0 && input.files[0].size > 1024 * 1024;
  tooLargeMessage.hidden = !tooLarge;
  if (tooLarge) {
    event.preventDefault();
    return;
  }
  busyMessage.hidden = false;
  button.disabled = true;
});
// 戻る操作で、送ったあとの画面がそのまま復元されたら、ボタンを押せる状態に戻す。
window.addEventListener('pageshow', (event) => {
  if (event.persisted) {
    busyMessage.hidden = true;
    button.disabled = false;
  }
});