import os
import shutil

home = os.path.expanduser("~")
assets = os.path.join(home, "Documents", "jarvis app", "app", "src", "main", "assets")
index = os.path.join(assets, "index.html")

src = None
for d in ("Downloads", "Desktop", "Documents"):
    p = os.path.join(home, d, "agent.js")
    if os.path.exists(p):
        src = p
        break

if not src:
    raise SystemExit("agent.js не найден в Downloads, Desktop и Documents")
if not os.path.exists(index):
    raise SystemExit("Не найден index.html: " + index)

shutil.copy(src, os.path.join(assets, "agent.js"))

with open(index, encoding="utf-8") as f:
    html = f.read()

if "agent.js" in html:
    print("Тег agent.js уже есть в index.html")
else:
    shutil.copy(index, index + ".bak")
    html = html.replace("</body>", '<script src="agent.js"></script>\n</body>')
    with open(index, "w", encoding="utf-8") as f:
        f.write(html)
    print("Тег добавлен, копия старого файла: index.html.bak")

print("Готово: agent.js лежит в", assets)
