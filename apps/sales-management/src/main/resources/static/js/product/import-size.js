// 大きいファイルは、受け付ける側が本文を読む前に断り、理由を画面に出せない。送る前に確かめる（上限はサーバーでも確かめる）。
const input = document.querySelector('input[type="file"][name="file"]');
const message = document.getElementById('too-large');
input.form.addEventListener('submit', (event) => {
  const tooLarge = input.files.length > 0 && input.files[0].size > 1024 * 1024;
  message.hidden = !tooLarge;
  if (tooLarge) {
    event.preventDefault();
  }
});
