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

**目的**: Jetpack DataStore (Preferences) のデモアプリ。現在は初期状態（Hello World）で、DataStore の実装はこれから追加予定。

**技術スタック**:
- UI: Jetpack Compose + Material3
- 言語: Kotlin
- minSdk: 24 / targetSdk: 36
- AGP: 9.1.0 / Kotlin: 2.2.10

**モジュール構成**: シングルモジュール (`:app`)

**パッケージ**: `jp.developer.bbee.preferencesdatastoredemo`

**依存関係管理**: `gradle/libs.versions.toml` でバージョンカタログを一元管理。新しい依存関係はここに追加する。

DataStore を追加する場合は `libs.versions.toml` に `androidx.datastore:datastore-preferences` を追加し、`app/build.gradle.kts` で参照する。