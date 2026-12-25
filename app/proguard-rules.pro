# アクセスの最適化と内部パッケージの集約を有効にする。
-allowaccessmodification
-repackageclasses 'o'

# クラスは直接参照されるため、標準ファクトリが反射で呼ぶ公開コンストラクタだけを保持する。
-keepclassmembers class dev.ryuya.galaxyupdateguard.GuardModel {
    public <init>(android.app.Application);
}
