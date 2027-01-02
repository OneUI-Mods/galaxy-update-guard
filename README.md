# Galaxy Update Guard

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/galaxy-update-guard?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/galaxy-update-guard/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/galaxy-update-guard/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/galaxy-update-guard/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/galaxy-update-guard?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/galaxy-update-guard/releases/latest)

[**日本語**](README.md) · [English](README.en.md) · [한국어](docs/README.ko.md) · [简体中文](docs/README.zh-CN.md) · [繁體中文](docs/README.zh-TW.md) · [Русский](docs/README.ru.md) · [Português (Brasil)](docs/README.pt-BR.md) · [Bahasa Indonesia](docs/README.id.md) · [Türkçe](docs/README.tr.md) · [Español](docs/README.es.md)

Galaxy Update Guard は、Samsung Galaxy の OS 更新サービスを一時停止し、停止前の状態に戻せる root 向けアプリです。Google Play システム更新とアプリ更新には影響しません。

[OneUI Mods](https://github.com/OneUI-Mods) のアプリで、Samsung の公式アプリではありません。

## 対応環境

- インストールには Android 17（API 37）以降が必要です（`minSdk 37` / `targetSdk 37`）。
- 更新サービスを停止できるのは Android 17（API 37）の Samsung Galaxy に限られます。対象となる Samsung の OS 更新サービスが 2 つともシステムアプリとしてインストールされている必要があります。
- 端末のメインユーザーで使用してください。停止と復元には **root 権限**が必要です。Xposed や Vector は不要です。

## インストールと使い方

1. [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) または [Releases](https://github.com/OneUI-Mods/galaxy-update-guard/releases) から署名済みの release APK をインストールします。
2. **「OS更新」** タブで **「OSアップデートをブロック」** を ON にし、root 管理アプリで権限を許可します。各サービスの状態を保存してから、更新サービスを停止します。
3. **「状態を再確認」** をタップして、両方のサービスに **「無効」** と表示されることを確認します。
4. 解除するときは **「OSアップデートをブロック」** を OFF にします。このアプリが保存した停止前の状態に戻るため、別の方法ですでに無効にしていたサービスは無効のままです。

## 解除時の注意点と制限

> **アプリを削除する前やデータを消去する前に、必ず停止前の状態へ復元してください。** 一時的な root 権限が失われても停止状態は続きます。解除には再び root 権限が必要です。

- 旧版で片方のサービスだけを停止した場合は、**「停止前の状態へ戻す」** で記録のあるサービスを復元できます。
- 「復元が完了していません」と表示されたら、root 権限を許可し、「OS更新」タブの **「停止前の状態へ戻す」** をタップして再試行してください。
- すでに適用が始まった更新は中断できません。
- Samsung とは異なる更新サービスを使うキャリア版、管理端末、USB やリカバリー経由の更新は対象外です。

## 画面と設定

アプリ全体で Material 3 を採用し、メイン画面を 2 つのタブに分けています。

- **「OS更新」** では、更新サービスごとの状態とバージョンを確認できます。状態の再確認や、画面の案内に沿った復元もでき、画面復帰時の自動再取得を行っても直前の操作エラー表示が保持されます。
- **「情報」** では、アプリ内言語ピッカーから **「システムの設定」** または対応 10 言語を選択できます。
  - **Material You（Dynamic Color）** を ON にすると、対応端末では壁紙の色に合わせてテーマカラーが変わります。OFF のときや非対応端末では標準のブルーテーマを使います。
  - **「オープンソースライセンス」** を開くと、アプリ本体と利用ライブラリをまとめたフルスクリーンの一覧からライセンスを検索し、本文を閲覧・コピーできます。

## 対応言語

以下の全 10 言語に対応しています。

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

**「情報」** タブ内の **アプリ内言語ピッカー（全 10 言語＋システムの設定）** に加え、Android 13 以降の OS の **「設定」→「アプリ」→「アプリの言語」** からも表示言語を切り替えられます（`android:localeConfig` 対応）。

## プライバシーと安全性

- インターネットに接続せず、解析データも送信しません。常駐サービスや定期的なポーリングもありません。
- 変更するのは対象の更新サービスの有効・無効だけです。OS 本体、更新ファイル、ネットワーク設定は変更しません。

## 開発・不具合報告・ライセンス

リリース APK を軽量化するため、R8 でコードを縮小し、不要なリソースを削除しています。収録言語は対応 10 ロケールに限定しています。アプリは Kotlin と AndroidX を使っており、ネイティブライブラリ（`.so`）は含みません。

- ビルド手順や検証方法は、[開発者向けガイド](docs/development.md)と[ビルド環境](docs/build-environment.md)を参照してください。
- 不具合は、端末名、OS・アプリ・更新サービスのバージョン、再現手順を添えて [Issues](https://github.com/OneUI-Mods/galaxy-update-guard/issues) に報告してください。
- アプリ本体は [MIT ライセンス](LICENSE) で配布しています。利用ライブラリのライセンスと帰属表示はアプリ内で確認できます。

## 開発を応援する

このプロジェクトが役に立ったら、[GitHub Sponsors](https://github.com/sponsors/ryuya0124) で開発を応援していただけるとうれしいです。

[![開発を応援する](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
