# Galaxy Update Guard

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/galaxy-update-guard?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/galaxy-update-guard/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/galaxy-update-guard/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/galaxy-update-guard/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/galaxy-update-guard?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/galaxy-update-guard/releases/latest)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [**简体中文**](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy Update Guard 是一款面向已 Root 设备的工具应用，可暂停 Samsung Galaxy 的系统更新服务，并在需要时恢复至暂停前的状态。不会影响 Google Play 系统更新与应用更新。

本应用属于 [OneUI Mods](https://github.com/OneUI-Mods)，并非 Samsung 官方应用。

## 运行环境

- 安装需要 Android 17（API 37）及以上版本（`minSdk 37` / `targetSdk 37`）。
- 仅支持运行 Android 17（API 37）的 Samsung Galaxy 设备，且两个目标 Samsung 系统更新服务均须作为系统应用安装。
- 请在设备主用户下使用。暂停与恢复更新服务需要 **root 权限**，无需 Xposed 或 Vector。

## 安装与使用方法

1. 从 [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) 或 [Releases](https://github.com/OneUI-Mods/galaxy-update-guard/releases) 安装已签名的正式版 APK。
2. 在**系统更新**标签页开启**阻止系统更新**并在 root 管理应用中授权。应用会先保存各服务的当前状态，再将其暂停。
3. 点击**刷新状态**，确认两个服务均显示为**已停用**。
4. 如需解除阻止，关闭**阻止系统更新**即可。应用会恢复保存的原有状态，此前通过其他方式停用的服务仍保持停用。

## 恢复注意事项与限制

> **卸载应用或清除应用数据前，请务必先恢复至暂停前的状态。** 即使临时 root 权限失效，暂停状态仍会持续，解除时需要再次获取 root 权限。

- 若旧版本仅暂停了其中一个服务，可点击**恢复至之前的状态**以恢复有记录的服务。
- 若界面提示“恢复未完成”，请授予 root 权限并在**系统更新**标签页点击**恢复至之前的状态**重试。
- 无法中断已经开始安装的系统更新。
- 不适用于使用非 Samsung 更新服务的运营商定制机、受管设备，以及通过 USB 或 Recovery 刷入的更新。

## 界面与设置

应用整体采用 Material 3 设计，主界面分为两个标签页：

- **系统更新**：查看各更新服务的状态和版本，刷新状态或按提示恢复。即使切回应用触发自动刷新，也会保留最近一次操作错误提示以便排查。
- **信息**：内置应用内语言选择器，可在**跟随系统**与全部 10 种支持语言间自由切换。
  - 开启 **Material You（动态取色）** 可在支持设备上随壁纸变化主题色；关闭或不支持时使用标准蓝色主题。
  - 点击**开源许可**可在全屏列表中搜索应用本体及依赖库的许可协议，并浏览或复制全文。

## 支持语言

本应用支持以下全部 10 种语言：

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

除**信息**标签页中的**应用内语言选择器（全部 10 种语言 + 跟随系统）**外，还支持 Android 13 及以上系统的**设置 → 应用 → 应用语言**（`android:localeConfig`）。

## 隐私与安全

- 不联网、不发送任何统计数据，也不运行常驻后台服务或定时轮询。
- 仅修改两个目标更新服务的启用/停用状态，不改动系统本体、更新文件或网络设置。

## 开发、问题反馈与许可协议

为减小正式版 APK 体积，构建时启用了 R8 代码压缩与无用资源移除，并仅收录所支持的 10 种语言资源。应用基于 Kotlin 与 AndroidX 构建，不含任何原生库（`.so`）。

- 构建与验证方法请参阅[开发者指南（日语）](development.md)与[构建环境](build-environment.md)。
- 反馈问题请前往 [Issues](https://github.com/OneUI-Mods/galaxy-update-guard/issues)，并附上设备型号、系统版本、应用与更新服务版本及复现步骤。
- 应用本体采用 [MIT 许可协议](../LICENSE) 发布，依赖库许可与归属声明可在应用内查看。

## 支持开发

如果这个项目对你有帮助，欢迎通过 [GitHub Sponsors](https://github.com/sponsors/ryuya0124) 支持我的开发工作。

[![支持开发](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
