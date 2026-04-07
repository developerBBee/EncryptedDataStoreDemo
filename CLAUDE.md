# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Test Commands

```bash
# ビルド（デバッグ）
./gradlew assembleDebug

# ビルド（リリース）
./gradlew assembleRelease

# 単体テスト実行
./gradlew test

# 特定テストクラスの実行
./gradlew test --tests "jp.developer.bbee.preferencesdatastoredemo.ExampleUnitTest"

# インストルメンテッドテスト（接続済みデバイスが必要）
./gradlew connectedAndroidTest

# lint チェック
./gradlew lint

# クリーンビルド
./gradlew clean assembleDebug
```

## アーキテクチャ概要

**目的**: Jetpack DataStore (Preferences) のデモアプリ。カウンター・ユーザー名・ダークモードの 3 種類のキーを永続化して DataStore の基本的な使い方を示す。

**技術スタック**:
- UI: Jetpack Compose + Material3
- 言語: Kotlin
- minSdk: 24 / targetSdk: 36
- AGP: 9.1.0 / Kotlin: 2.2.10
- DataStore: `androidx.datastore:datastore-preferences:1.1.1`

**モジュール構成**: シングルモジュール (`:app`)

**パッケージ**: `jp.developer.bbee.preferencesdatastoredemo`

**依存関係管理**: `gradle/libs.versions.toml` でバージョンカタログを一元管理。新しい依存関係はここに追加する。

## データフロー

```
DataStore (disk)
  └─ UserPreferencesRepository  ─ Flow<UserPreferences>
       └─ MainViewModel          ─ StateFlow<UserPreferences>
            └─ PreferencesScreen  (Compose UI)
```

- `data/UserPreferencesRepository.kt` — DataStore の読み書き。`Context.dataStore` プロパティデリゲートでシングルトンインスタンスを生成。
- `MainViewModel.kt` — `AndroidViewModel` で `Application` コンテキストを保持し、Repository を生成。Flow を `stateIn` で `StateFlow` に変換して UI に公開。
- `MainActivity.kt` — `viewModel()` で ViewModel を取得し、`collectAsState()` で状態を購読。`darkMode` 値を `PreferencesDataStoreDemoTheme(darkTheme = ...)` に直接渡してテーマを切替。

## Preferences キー一覧

| キー | 型 | 用途 |
|---|---|---|
| `counter` | `intPreferencesKey` | カウンター値 |
| `username` | `stringPreferencesKey` | ユーザー名 |
| `dark_mode` | `booleanPreferencesKey` | ダークモード ON/OFF |
