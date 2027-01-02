# Galaxy Update Guard

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/galaxy-update-guard?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/galaxy-update-guard/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/galaxy-update-guard/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/galaxy-update-guard/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/galaxy-update-guard?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/galaxy-update-guard/releases/latest)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [**繁體中文**](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy Update Guard 是一款面向 Root 裝置的應用程式，可暫停 Samsung Galaxy 的系統更新服務，並將其還原為暫停前的狀態。不會影響 Google Play 系統更新與應用程式更新。

本應用程式隸屬 [OneUI Mods](https://github.com/OneUI-Mods)，並非 Samsung 官方應用程式。

## 系統需求

- 安裝需要 Android 17（API 37）以上版本（`minSdk 37` / `targetSdk 37`）。
- 僅限於執行 Android 17（API 37）的 Samsung Galaxy 裝置上暫停更新服務，且兩個目標 Samsung 系統更新服務皆須以系統應用程式形式安裝。
- 請於裝置主要使用者帳戶中操作。暫停與還原均需 **root 權限**，無須 Xposed 或 Vector。

## 安裝與使用方式

1. 從 [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) 或 [Releases](https://github.com/OneUI-Mods/galaxy-update-guard/releases) 安裝已簽署的正式版 APK。
2. 於**系統更新**分頁開啟**封鎖系統更新**，並在 root 管理工具中授予權限。應用程式會先儲存各服務目前狀態，再將其暫停。
3. 點擊**重新整理狀態**，確認兩個服務均顯示為**已停用**。
4. 若要解除封鎖，關閉**封鎖系統更新**即可。應用程式會還原已儲存的先前狀態，原先以其他方式停用的服務仍維持停用。

## 還原注意事項與限制

> **在解除安裝應用程式或清除資料前，請務必先還原為先前狀態。** 即使暫時性的 root 權限失效，停用狀態仍會持續，解除時必須重新取得 root 權限。

- 若舊版僅暫停其中一項服務，可點擊**還原為先前狀態**以還原留有紀錄的服務。
- 若顯示「還原尚未完成」，請授予 root 權限並於**系統更新**分頁點擊**還原為先前狀態**重試。
- 無法中斷已經開始安裝的更新。
- 不適用於採用不同更新服務的電信商版本、受管理裝置，以及透過 USB 或 Recovery 進行的更新。

## 介面與設定

全應用程式採用 Material 3 設計，主畫面分為兩個分頁：

- **系統更新**：檢視各更新服務狀態與版本，重新整理或依提示還原；即使返回畫面觸發自動重新整理，也會保留最近一次操作錯誤提示。
- **資訊**：提供應用程式內語言選擇器，可選擇**系統預設**或支援的全部 10 種語言。
  - 開啟 **Material You（動態色彩）** 可於支援裝置依桌布調整主題色彩；關閉或不支援時使用標準藍色主題。
  - 開啟**開放原始碼授權**可於單一全螢幕清單中搜尋應用程式與相依函式庫授權，並檢視或複製全文。

## 支援語言

支援以下全部 10 種語言：

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

除了**資訊**分頁內的**應用程式內語言選擇器（全部 10 種語言 + 系統預設）**之外，亦支援 Android 13 以上系統的**設定 → 應用程式 → 應用程式語言**（`android:localeConfig`）。

## 隱私與安全性

- 不連線至網際網路，不傳送分析資料，亦無常駐背景服務或定期輪詢。
- 僅變更兩個目標更新服務的啟用／停用狀態，不修改 OS 本體、更新檔案或網路設定。

## 開發、問題回報與授權

為縮減正式版 APK 體積，建置時啟用 R8 程式碼縮減與未用資源移除，僅收錄支援的 10 種語言資源。本應用程式以 Kotlin 與 AndroidX 開發，不含原生函式庫（`.so`）。

- 建置與驗證步驟請參閱[開發者指南（日文）](development.md)與[建置環境](build-environment.md)。
- 問題回報請至 [Issues](https://github.com/OneUI-Mods/galaxy-update-guard/issues)，並附上裝置型號、OS、應用程式與更新服務版本及重現步驟。
- 應用程式本體依 [MIT 授權條款](../LICENSE) 散佈，函式庫授權與歸屬資訊可於應用程式內查閱。

## 支持開發

如果這個專案對你有幫助，歡迎透過 [GitHub Sponsors](https://github.com/sponsors/ryuya0124) 支持我的開發工作。

[![支持開發](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
