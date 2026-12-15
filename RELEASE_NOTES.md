# FaceMoji v2026.12.15（versionCode 3）发布说明

基于 `dev` 分支通过 GitHub Actions 云端构建，APK 见本 Release 附件。

## 本版更新

- **批量添加 Emoji**。在相册多选图片，可统一指定一个表情，也可为每张脸随机选择。处理时显示进度，支持在当前图片保存后停止。未检测到人脸的图片会跳过，副本保存在 `Pictures/FaceMoji`。
- **加快人脸检测和图片保存**。检测模型直接读取像素，省去中间 PNG 编解码。普通不透明 sRGB 照片采用快速无损 PNG 压缩，文件可能稍大。
- **内置 Apple Color Emoji 字体**：安装包内直接打包彩色 Emoji 字体（`apple_color_emoji.ttf`），在编辑页字体列表中即可选择 **Apple Color Emoji** 渲染，无需再从系统导入字体文件；内置字体不允许被删除。
- **修复 Emoji 字体文件选择**：重写「选择字体文件」逻辑，仅接受 `.ttf` / `.otf`，读取失败时清理临时文件并提示「请选择 .ttf 或 .otf 字体文件」，修复部分文件管理器返回 URI 无法正确导入字体的问题。
- **版本号**：`versionCode` 2 → 3，`versionName` `2026.10.17` → `2026.12.15`。
- **CI 构建与发布**：推送 `dev` 分支或手动触发 `Android CI` 即可构建 4 个 Release APK；未配置签名 Secrets 时自动生成临时签名；构建完成后自动发布 / 更新本 Release 并上传 APK 与本说明文件。

## 下载哪个 APK？

| 文件 | 桌面图标 | 说明 |
| --- | --- | --- |
| `FaceMoji-2026.12.15-arm64-v8a.apk` | ✅ 有（默认显示） | **推荐大多数人下载**。适用于几乎全部现代 64 位 ARM Android 手机，体积较小 |
| `FaceMoji-2026.12.15-universal.apk` | ✅ 有（默认显示） | 通用包，不确定设备架构时使用，体积更大 |
| `FaceMoji-2026.12.15-icon-disabled-arm64-v8a.apk` | ❌ 无（默认隐藏） | 仅适合「只通过其他 App 分享到 FaceMoji」使用的场景 |
| `FaceMoji-2026.12.15-icon-disabled-universal.apk` | ❌ 无（默认隐藏） | 同上，通用包 |

> **重要提示**：文件名带 `icon-disabled` 的是「默认隐藏桌面图标」变体，安装后在桌面和应用抽屉里**不会有图标**，系统「应用详情」里也没有「打开」按钮（只能从其他 App 分享图片时唤起），这是该变体的设计行为，不是安装包损坏。
> 想有桌面图标、能直接点开：请安装**不带 `icon-disabled`** 的 `arm64-v8a` 或 `universal` 版本。若已经装了 `icon-disabled` 版本，请先卸载再安装默认版。

## 安装 / 升级步骤

1. **先卸载旧版**：当前 CI 每次构建都会生成新的临时签名密钥，与旧版本签名不同，直接覆盖安装会提示「应用未安装 / 签名不一致」。卸载旧的 FaceMoji（`top.maary.emojiface`）后再安装：
   ```bash
   adb uninstall top.maary.emojiface
   adb install FaceMoji-2026.12.15-arm64-v8a.apk
   ```
   或直接在手机上点击下载好的 APK 安装（系统提示时允许「安装未知来源应用」）。
2. 安装完成后，桌面会出现粉色面具图标的 **FaceMoji**，点击即可打开；若桌面没看到，可在应用抽屉或「设置 → 应用管理」中搜索 FaceMoji（默认版自带 LAUNCHER 入口，不会再出现「打不开」）。
3. 首次使用内置字体：进入编辑页 → 字体列表 → 选择 **Apple Color Emoji** 即可。

## 签名说明（可选）

- 未配置 Secrets 时，工作流自动生成一次性临时签名（alias `emojiface`，密码 `android`），**每次构建签名都会变化**，升级需先卸载旧版。
- 如需固定签名、支持后续版本直接覆盖升级，可在仓库 `Settings → Secrets and variables → Actions` 中添加两个 Repository secret：
  - `KEY_PROPERTIES`：本地 `key.properties` 文件内容的 Base64 编码
  - `KEYSTORE`：本地 `app/key.keystore` 文件内容的 Base64 编码
- 配置后工作流会优先使用仓库 Secrets 签名；未配置时回退到临时签名。

## 构建信息

- 分支：`dev`；工作流：`.github/workflows/commit.yml`（Android CI）
- 产物：`FaceMoji-2026.12.15-arm64-v8a.apk`、`FaceMoji-2026.12.15-universal.apk`、`FaceMoji-2026.12.15-icon-disabled-arm64-v8a.apk`、`FaceMoji-2026.12.15-icon-disabled-universal.apk`、本说明文件
