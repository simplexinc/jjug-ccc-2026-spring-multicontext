# JJUG CCC 2026 Spring サンプルコード

JJUG CCC 2026 Spring の発表「Modular Monolith Locally, Microservices in Production」向けの最小コードサンプルです。

コード本体はルート直下ではなく、[`codes`](codes) 配下に置いています。

## テーマ

このサンプルでは、`customer` と `order` を明確なGradleサブプロジェクトとして分けつつ、実行時の組み合わせだけを変えます。

- ローカル: 1つのJVMで `customer` と `order` を同時に起動する
- 本番想定: `customer` と `order` を別々のKtorアプリケーションとして起動する
- どちらの場合も、サービス境界はGradleモジュールとKoin Contextで保つ
- `order` から `customer` への参照はHTTP adapter経由にする

## 実行に必要なもの

- Java 25
- Gradle Wrapper

Gradle Wrapperは `codes` 配下にあります。Gradleのバージョンは `9.5.1` です。

## クイックスタート

```powershell
cd codes
.\gradlew.bat build
```

ローカル用のモジュラーモノリスを起動します。

```powershell
.\gradlew.bat :apps:local-monolith:run
```

確認用エンドポイント:

- `GET http://localhost:8081/health`
- `GET http://localhost:8081/customers/c-1000`
- `GET http://localhost:8082/health`
- `POST http://localhost:8082/orders`

注文作成の例:

```json
{
  "customerId": "c-1000",
  "item": "JJUG ticket",
  "quantity": 1
}
```

## 詳細

構成や実行モードの詳細は [`codes/README.md`](codes/README.md) を参照してください。
