# 一起玩 Shihua 🌸💩

这是个为爱发电、用完就关、不黏人的小工具。欢迎一起把它打磨得更顺手 —— 但请记住第一原则：

> **功能越少越好。每加一个功能，先想想能不能砍掉两个。**

笔记能做的我们不做；我们只比「看清楚趋势」。改动前先对照 [README 的产品原则](README.md)。

## 🙌 把名字刻进签名墙

每个版本的贡献者都在「设置 → 贡献者 · 签名墙」里展示。两种参与方式：

### 方式一：App 内留名（零门槛）
打开 App → 设置 → 签名墙 → 填昵称点「✍️ 留名」，还能「🖼️ 选图」加头像。名字和头像只存在你本机，也会写进导出备份 —— 把导出发给维护者就能被正式收录。

### 方式二：改代码发 PR（正式收录）
编辑 `index.html` 里的 `Shihua.Const.CONTRIBUTORS`：

```js
// 在对应版本的 people 里加一行
{ name: "你的名字", role: "你做了啥（选填）", emoji: "🙂", avatar: "assets/avatars/你的图.jpg" }
```

- `role` / `emoji` / `avatar` 都可省略。没有 `avatar` 时用 `emoji`，没有 `emoji` 时用名字首字。
- 头像图片放 `assets/avatars/`，建议方形、≤256px、几十 KB。加载失败会自动回退 emoji，不会让页面坏掉。
- 发新版本时，在 `CONTRIBUTORS` 顶部加一个 `{ version, date, note, people }` 条目，并同步更新 `Shihua.Const.VERSION`。

## 🛠️ 本地开发

整个 App 就是单个 `index.html`，不需要构建、不需要装依赖。

```bash
# 直接双击 index.html 即可；或起一个静态服务器（PWA / Service Worker 需要 http）
python -m http.server 8753
# 打开 http://localhost:8753/index.html
```

### 代码结构（单文件内分模块，请保持边界清晰）

| 模块 | 职责 |
|------|------|
| `Shihua.Store`  | IndexedDB 仓储层（带降级：IndexedDB → localStorage → 内存） |
| `Shihua.Stats`  | 粪花比 / 本周 / 预警计算 |
| `Shihua.Report` | 周报 A/B 文本生成 |
| `Shihua.AI`     | DeepSeek 整合周报（OpenAI 兼容接口） |
| `Shihua.Backup` | JSON 导出 / 导入 |
| `Shihua.UI`     | 渲染 + 事件 + 动画 |

### 约定
- **纯前端、纯本地**：不引服务器、不引第三方追踪、不加注册登录。
- **隐私**：任何密钥（如 DeepSeek API Key）只存本机，**绝不写进导出备份**。新增设置项若涉及敏感信息，记得在 `Backup.buildJson` 里排除。
- **无障碍**：尊重 `prefers-reduced-motion`，动效可关。
- 提交信息用[约定式提交](https://www.conventionalcommits.org/zh-hans/)：`feat: …` / `fix: …` / `docs: …` 等。

## 🐞 提 Issue

- Bug：说清楚怎么复现、用的什么浏览器。
- 新功能：先说**为什么需要**，以及它打算砍掉哪个现有功能来腾位置 😉。

— 由 🐶 棉球 镇店监工
