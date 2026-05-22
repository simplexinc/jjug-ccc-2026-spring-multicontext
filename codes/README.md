# Modular Monolith Locally, Microservices in Production

JJUG CCC 2026 Spring の発表向けに作成した、Kotlin / Ktor / Koin / Gradle のサンプルです。

狙いは、ローカルでは1つのJVM上で複数サービスを動かし、本番では同じサービス単位を別プロセスとして動かせる構成を、できるだけ少ないコードで示すことです。

## 全体像

サービス境界はGradleサブプロジェクトで表現します。

```text
platform
services
  customer
    domain
    port
    usecase
    context
  order
    domain
    port
    usecase
    context
apps
  customer
  order
  local-monolith
```

`apps` は起動単位です。`customer` と `order` はそれぞれ単独サービスとして起動し、`local-monolith` は同じJVM内で両方を起動します。

```kotlin
runPlatform {
    name = "local-modular-monolith"
    customerContext()
    orderContext()
}
```

## Platform

`:platform` は、上に何が乗るかを決めません。責務は `Platform`、`Context`、`Application` のライフサイクル管理です。

packageは次の3つに分けています。

- `com.example.sample.platform.runtime`
- `com.example.sample.platform.koin`
- `com.example.sample.platform.ktor`

`runtime` はCoroutineで親子関係を管理します。`Platform` の子として `Context` が起動し、`Context` の子として `Application` が起動します。

KoinとKtorはDSLで接続します。Ktorを意識するのは `ktorApplication` を定義する場所だけです。

```kotlin
koinContext("customer") {
    module(customerPortModule)
    module(registerCustomerUseCaseModule)
    module(findCustomerUseCaseModule)
    ktorApplication("customer-rest") {
        port = System.getenv("CUSTOMER_PORT")?.toIntOrNull() ?: 8081
        route { koin -> routes(koin) }
    }
}
```

## Service

各サービスは、サンプルとして次の4層に分けています。

- `domain`: 論理型とドメインモデル
- `port`: Repositoryなどのportと、サンプル用の `impl`
- `usecase`: UseCase本体とUseCase単位のKoin module
- `context`: Koin Context、Ktor Application、Routing、DTO

`api` サブプロジェクトは使っていません。外部境界は `context` に置き、内部のUseCaseにはDTOではなくドメインの型を渡します。

UseCaseは1ファイル1UseCaseです。Koin moduleはメンテナンスしやすいように各UseCaseファイルの先頭に置いています。

```kotlin
val placeOrderUseCaseModule: Module = module {
    single { PlaceOrderUseCase(get(), get()) }
}

class PlaceOrderUseCase(...)
```

## PortとAdapter

今回はサンプルコードなので、adapter専用サブプロジェクトは作らず、`port` サブプロジェクトの `impl` packageに実装を置いています。

- `customer.port.CustomerRepository`
- `customer.port.impl.InMemoryCustomerRepository`
- `order.port.OrderRepository`
- `order.port.CustomerDirectory`
- `order.port.impl.InMemoryOrderRepository`
- `order.port.impl.customerHttpClientModule`

`order` から `customer` への参照は、ローカルモノリスでもHTTP adapterを使います。これにより、ローカルと本番想定でサービス間通信の形を揃えています。

## Local modular monolith

1つのJVMで `customer` と `order` を起動します。ただし、それぞれ別のKoin Contextと別のKtor Applicationを持ちます。

```powershell
.\gradlew.bat :apps:local-monolith:run
```

デフォルトのポート:

- `customer`: `8081`
- `order`: `8082`

確認:

```powershell
Invoke-RestMethod http://localhost:8081/health
Invoke-RestMethod http://localhost:8081/customers/c-1000
Invoke-RestMethod http://localhost:8082/health
```

注文作成:

```powershell
Invoke-RestMethod `
  -Uri http://localhost:8082/orders `
  -Method Post `
  -ContentType application/json `
  -Body '{"customerId":"c-1000","item":"JJUG ticket","quantity":1}'
```

## Production-like microservices

同じサービス単位を別プロセスとして起動します。

```powershell
.\gradlew.bat :apps:customer:run
```

別ターミナルで `order` を起動します。

```powershell
$env:CUSTOMER_BASE_URL = "http://localhost:8081"
.\gradlew.bat :apps:order:run
```

## 環境変数

環境変数は各サービスの `context` で解釈します。

- `CUSTOMER_PORT`: `customer` のHTTPポート。未指定時は `8081`
- `ORDER_PORT`: `order` のHTTPポート。未指定時は `8082`
- `CUSTOMER_BASE_URL`: `order` が参照する `customer` のURL。未指定時は `http://localhost:${CUSTOMER_PORT}`

例:

```powershell
$env:CUSTOMER_PORT = "18081"
$env:ORDER_PORT = "18082"
.\gradlew.bat :apps:local-monolith:run
```

## Build logic

Gradleの共通設定は `build-logic` に置いています。

- Gradle Wrapper: `9.5.1`
- Java: `25`
- Kotlin JVM target: `25`

主なconvention plugin:

- `sample.kotlin-library`
- `sample.ktor-application`

## ビルド

```powershell
.\gradlew.bat build
```

`codes` 配下で実行してください。
