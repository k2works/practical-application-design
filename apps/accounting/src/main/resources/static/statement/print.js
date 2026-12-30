// ブラウザの印刷を開く。PDF は、印刷の画面で保存先に PDF を選んで作る（IT5 の決めること 5）。
document.querySelectorAll('[data-print]').forEach((button) => {
  button.addEventListener('click', () => window.print());
});
