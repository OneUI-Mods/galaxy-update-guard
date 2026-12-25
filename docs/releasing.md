# 配布と署名

JDK 27とSDK 37.2で `python3 tools/package_release.py --source-ref <commit>` を実行します。release variant、targetSdk 37、非debuggable、検証Activity非混入、ライセンス実依存、16KiB alignment、署名を検査し、APK・ソースZIP・SHA-256を生成します。

作業ツリーの `app/`、ルートのビルド・設定ファイル、`gradle.properties`、`gradle/`、両OS用のWrapper起動スクリプト、`tools/` を指定コミットと照合します。対象に差分や未追跡ファイルがある場合は配布処理を中止します。APK署名はV1を無効、V2とV3を有効にします。

配布鍵はGit管理外の `.signing/release.keystore`、aliasは `galaxyupdateguard-release`、パスワードは `.signing/password` に保存します。ディレクトリは0700、ファイルは0600。鍵とパスワードをGit、ログ、配布ZIPへ含めません。以降の上書き更新にも同じ鍵を使います。

GitHub Releaseへは `dist/GalaxyUpdateGuard-*-release.apk` の検証済み署名版だけを添付してください。CIの未署名成果物は開発用で、そのまま配布しません。リリース文は外部利用者向けに、機能・対応環境・更新手順・制限を書きます。
