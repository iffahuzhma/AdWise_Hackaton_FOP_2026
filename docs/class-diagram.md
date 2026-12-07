# AdWise class diagram

85 classes in 8 packages, under `my.edu.um.adwise`. One picture of all of them would be
unreadable, so there is an overview and then one diagram per part. GitHub draws these
diagrams from the text below; images for the report are in `docs/diagrams/`.

How to read them: `<|--` inheritance (extends), `<|..` implements an interface, `*--` owns
(composition), `-->` uses, `..>` depends on or throws. `+` public, `-` private, `#` protected.
Getters and setters are left out.

Every collection is a plain array with a counter: no `java.util` in the backend.

---

## 1. Overview: how a click reaches the data

The GUI talks to one class only, the `AdWiseApp` facade. It hands the work to services, which
keep data in array stores; file I/O loads and saves those stores as text files.

```mermaid
flowchart TB
    UI["ui · ui.screens · ui.widgets<br/>FxApp, Router, 12 screens, 7 widgets"]
    APP["AdWiseApp<br/>the facade: the only backend class the GUI calls"]
    SVC["service<br/>Auth, Quiz, Portfolio, Rebalance, Admin, Zakat"]
    QNT["quant<br/>Optimizer, Stats, Rng"]
    AI["ai<br/>explainer, advisor, profiler: ILMU AI or rules"]
    STO["store<br/>User, Asset, Portfolio, Transaction stores (arrays)"]
    IO["io<br/>FileManager, Config, MarketRates, LivePrices"]
    MOD["model<br/>User, Asset, RiskProfile hierarchies; Portfolio"]
    EXC["exception<br/>AdWiseException + 9 custom exceptions"]
    FILES[("data/*.txt")]
    NET(("Bank Negara API<br/>Yahoo Finance<br/>ILMU API"))

    UI -->|calls| APP
    APP --> SVC
    APP --> AI
    APP --> IO
    SVC --> QNT
    SVC --> STO
    APP --> STO
    IO -->|load and save| FILES
    IO -->|live rates and prices| NET
    AI -->|chat| NET
    STO --> MOD
    SVC -.->|throw| EXC
    EXC -.->|caught and shown| UI
```

---

## 2. Model: the three inheritance hierarchies and the portfolio

`User`, `Asset` and `RiskProfile` are abstract. Each subclass answers the same questions
differently (polymorphism): an `Investor` and an `Admin` have different menus; each kind of
asset describes its own role and risk; each profile has its own limits.

```mermaid
classDiagram
    direction TB

    class User {
        <<abstract>>
        -String id
        -String username
        -String passwordHash
        +getMenu()* Screen[]
        +canAccess(Screen)* boolean
        +toFileLine()* String
    }
    class Investor {
        +double STARTING_CASH = 10000
        -RiskProfile profile
        -boolean shariahOnly
        -int quizScore
        -double cash
    }
    class Admin
    class Screen {
        <<enumeration>>
        LOGIN DASHBOARD QUIZ BROWSE BUILD PORTFOLIO
        REBALANCE TRANSACTIONS ASK ASSET_MANAGER INVESTORS
    }
    User <|-- Investor
    User <|-- Admin
    User ..> Screen

    class Asset {
        <<abstract>>
        -String id
        -String name
        -String sector
        -boolean shariahCompliant
        -boolean active
        -PriceSeries prices
        -double livePrice
        +typeCode()* String
        +riskCategory()* RiskCategory
        +isEquity()* boolean
        +describe()* String
        +roleInPortfolio()* String
        +currentPrice() double
        +priceNote() String
    }
    class Stock
    class Reit
    class BondFund
    class MoneyMarketFund
    class PriceSeries {
        +int MIN_PRICES = 13
        -String startMonth
        -double[] prices
        -int priceCount
        +add(double)
        +latest() double
        +monthlyReturns() double[]
    }
    class RiskCategory {
        <<enumeration>>
        VERY_LOW LOW MEDIUM HIGH
    }
    Asset <|-- Stock
    Asset <|-- Reit
    Asset <|-- BondFund
    Asset <|-- MoneyMarketFund
    Asset *-- "1" PriceSeries
    Asset ..> RiskCategory

    class RiskProfile {
        <<abstract>>
        +name()* String
        +maxVolatility()* double
        +maxEquityShare()* double
        +riskAversion()* double
        +getAdvice()* String
        +level() int
        +fromLevel(int)$ RiskProfile
        +fromName(String)$ RiskProfile
    }
    class Conservative {
        6% volatility, 30% equity
    }
    class Moderate {
        12% volatility, 60% equity
    }
    class Aggressive {
        20% volatility, 90% equity
    }
    RiskProfile <|-- Conservative
    RiskProfile <|-- Moderate
    RiskProfile <|-- Aggressive
    Investor --> "0..1" RiskProfile

    class Portfolio {
        +int MAX_HOLDINGS = 20
        -String ownerId
        -double invested
        -String date
        -Holding[] holdings
        -int holdingCount
        +addHolding(Holding)
        +totalValue() double
        +currentWeight(int) double
        +equityShare() double
    }
    class Holding {
        -Asset asset
        -double targetWeight
        -double units
        +currentValue() double
    }
    class Transaction {
        -String id
        -String userId
        -String date
        -String type
        -double amount
        -String detail
    }
    Portfolio *-- "3..20" Holding
    Holding --> "1" Asset
    Investor "1" .. "0..1" Portfolio : ownerId
    Investor "1" .. "*" Transaction : userId
```

---

## 3. Facade, services, stores and the quant engine

```mermaid
classDiagram
    direction LR

    class AdWiseApp {
        -User current
        +register(String, String) Investor
        +login(String, String) User
        +submitQuiz(int[]) RiskProfile
        +browseAssets() Asset[]
        +proposePortfolio(Asset[], int) OptimizerResult
        +invest(Asset[], double[], int, double) Portfolio
        +rebalance() Portfolio
        +explain(Portfolio) String[]
        +ask(String) String
        +zakatDue() double
        +refreshPrices() int
        +addAsset(...) Asset
    }

    class AuthService {
        +register(String, String) Investor
        +login(String, String) User
        +hash(String)$ String
    }
    class QuizService {
        +int CAPACITY_QUESTIONS = 6
        +submit(Investor, int[]) RiskProfile
        +capacityScore(int[])$ int
        +toleranceScore(int[])$ int
        +ruleProfile(int, int)$ RiskProfile
    }
    class PortfolioService {
        +double MIN_INVESTMENT = 100
        +int MIN_HOLDINGS = 3
        +checkCandidates(Investor, Asset[], int)
        +checkAmount(Investor, Portfolio, double)
        +checkWeights(Investor, Asset[], double[], int)
        +propose(Investor, Asset[], int) OptimizerResult
        +invest(...) Portfolio
        +history(Portfolio) double[]
    }
    class RebalanceService {
        +double DRIFT_LIMIT = 0.05
        +findDrift(Portfolio) double[]
        +needsRebalance(Portfolio) boolean
        +previewTrades(Portfolio) double[]
        +rebalance(Portfolio, String)
    }
    class AdminService {
        +addAsset(...) Asset
        +setActive(String, boolean)
        +addPrice(String, String)
    }
    class ZakatService {
        +double RATE = 0.025
        -double nisab
        +due(double) double
    }

    class UserStore {
        -User[] users
        -int userCount
        +add(User)
        +findByUsername(String) User
        +nextInvestorId() String
    }
    class AssetStore {
        -Asset[] assets
        -int assetCount
        +add(Asset)
        +findById(String) Asset
    }
    class PortfolioStore {
        -Portfolio[] portfolios
        -int portfolioCount
        +put(Portfolio)
        +findByOwner(String) Portfolio
    }
    class TransactionStore {
        -Transaction[] transactions
        -int transactionCount
        +add(Transaction)
        +forUser(String) Transaction[]
    }

    class Optimizer {
        +double MAX_WEIGHT = 0.40
        -int simulations
        -double riskFree
        -long seed
        +optimize(Asset[], int, RiskProfile) OptimizerResult
    }
    class OptimizerResult {
        +double[] weights
        +double expectedReturn
        +double volatility
        +double sharpe
        +int sampleCount
    }
    class Stats {
        +annualMeans(Asset[], int)$ double[]
        +annualCovariance(Asset[], int)$ double[][]
        +portfolioReturn(double[], double[], int)$ double
        +portfolioVolatility(double[], double[][], int)$ double
    }
    class Rng {
        -long state
        +nextDouble() double
    }

    AdWiseApp *-- AuthService
    AdWiseApp *-- QuizService
    AdWiseApp *-- PortfolioService
    AdWiseApp *-- RebalanceService
    AdWiseApp *-- AdminService
    AdWiseApp *-- ZakatService
    AdWiseApp *-- UserStore
    AdWiseApp *-- AssetStore
    AdWiseApp *-- PortfolioStore
    AdWiseApp *-- TransactionStore
    AuthService --> UserStore
    AdminService --> AssetStore
    PortfolioService *-- Optimizer
    Optimizer ..> Stats
    Optimizer ..> Rng
    Optimizer ..> OptimizerResult : creates
```

---

## 4. AI: three features, each with an offline fallback

Each AI feature is an interface with two versions: one asks the ILMU AI (through `IlmuClient`),
the other uses rules. `AdWiseApp` tries the AI first and falls back to the rules on any failure
(no key, no internet), so the app always works offline.

```mermaid
classDiagram
    direction TB

    class Explainer {
        <<interface>>
        +explain(Portfolio, RiskProfile) String[]
        +sourceLabel() String
    }
    class Advisor {
        <<interface>>
        +answer(AdvisorFacts, String[], int) String
        +sourceLabel() String
    }
    class Profiler {
        <<interface>>
        +assess(String[], String[], int[], int, int, int) ProfileAssessment
        +sourceLabel() String
    }
    class LlmExplainer
    class RuleBasedExplainer
    class LlmAdvisor
    class RuleBasedAdvisor
    class LlmProfiler
    class RuleBasedProfiler
    class IlmuClient {
        -String apiUrl
        -String apiKey
        -String model
        +chat(String, String[], int, int, double) String
        +isConfigured() boolean
    }
    class AdvisorFacts {
        +Portfolio portfolio
        +RiskProfile profile
        +double cash
        +double zakatDue
        +toText() String
    }
    class ProfileAssessment {
        +RiskProfile profile
        +String reason
        +String warnings
        +String suits
        +String source
    }

    Explainer <|.. LlmExplainer
    Explainer <|.. RuleBasedExplainer
    Advisor <|.. LlmAdvisor
    Advisor <|.. RuleBasedAdvisor
    Profiler <|.. LlmProfiler
    Profiler <|.. RuleBasedProfiler
    LlmExplainer --> IlmuClient
    LlmAdvisor --> IlmuClient
    LlmProfiler --> IlmuClient
    Advisor ..> AdvisorFacts
    Profiler ..> ProfileAssessment
```

---

## 5. Exceptions, and which class throws each

All ten are checked exceptions. Every screen calls the facade inside `try`, catches
`AdWiseException` and passes it to `Router.showError`, which shows a plain heading and the
message.

```mermaid
classDiagram
    direction LR

    class Exception
    class AdWiseException {
        +AdWiseException(String message)
    }
    Exception <|-- AdWiseException
    AdWiseException <|-- InvalidLoginException
    AdWiseException <|-- DuplicateUserException
    AdWiseException <|-- InvalidInputException
    AdWiseException <|-- InvalidAmountException
    AdWiseException <|-- RiskProfileNotSetException
    AdWiseException <|-- AllocationLimitException
    AdWiseException <|-- RiskLimitExceededException
    AdWiseException <|-- NonCompliantAssetException
    AdWiseException <|-- InsufficientDataException

    Router ..> AdWiseException : catches and shows
```

| Exception | Thrown by | When |
|---|---|---|
| `InvalidLoginException` | `AuthService` | wrong username or password |
| `DuplicateUserException` | `AuthService` | the username is taken (any capitals) |
| `InvalidInputException` | `AuthService`, `QuizService`, `AdminService`, `AdWiseApp` | blank or bad input: a username with `\|`, a short password, an unanswered quiz question, a bad asset code or price, a blank or over-long question to Ask AdWise |
| `InvalidAmountException` | `PortfolioService` | an amount that is not a number, under RM100 or more than the cash available |
| `RiskProfileNotSetException` | `PortfolioService` | building a portfolio before taking the risk quiz |
| `AllocationLimitException` | `PortfolioService` | fewer than 3 or more than 20 assets, one picked twice, a weight over 40% or below 0, weights not adding up to 100% |
| `RiskLimitExceededException` | `PortfolioService`, `Optimizer` | too much in shares and REITs or too much volatility for the profile; no mix fits the profile |
| `NonCompliantAssetException` | `PortfolioService` | a non-compliant asset in Shariah-only mode |
| `InsufficientDataException` | `PortfolioService` | an asset switched off, or with fewer than 13 monthly prices |

---

## 6. File I/O and the user interface

```mermaid
classDiagram
    direction TB

    class FileManager {
        -String dir
        +loadAll(UserStore, AssetStore, PortfolioStore, TransactionStore)
        +saveUsers(UserStore)
        +saveAssets(AssetStore)
        +savePrices(AssetStore)
        +savePortfolios(PortfolioStore)
        +saveTransactions(TransactionStore)
    }
    class Config {
        -String[] keys
        -String[] values
        +get(String, String) String
        +getDouble(String, double) double
    }
    class FileFormat {
        +money(double)$ String
        +id(String, int, int)$ String
    }
    class MarketRates {
        -double oprPercent
        -double goldPerOunce
        +load(String, Config)$ MarketRates
        +riskFree() double
        +nisab() double
    }
    class LivePrices {
        -String[] ids
        -String[] sources
        -String[] symbols
        +loadSaved(AssetStore)
        +refresh(AssetStore) int
    }

    class FxApp {
        +start(Stage)
    }
    class Router {
        -AdWiseApp app
        +show(Screen)
        +showError(AdWiseException)
        +showInfo(String)
    }
    class Screens {
        <<utility>>
        +page(String, Node...)$ Parent
        +tile(...)$ VBox
        +shariahSwitch(Router, Runnable)$ HBox
        +priceBar(Router, Screen)$ HBox
    }
    class Views {
        <<12 screens>>
        Login, Register, Dashboard, Quiz, Browse, Build, Portfolio
        Rebalance, Transactions, Ask, AssetManager, Investors
        +create(Router)$ Parent
    }
    class AllocationChart
    class LineChartCanvas
    class CountingLabel
    class InvestmentGuide
    class HoverGlow
    class DisclaimerBar
    class WhyCard
    class Canvas
    class Label

    FxApp --> Router
    Router --> AdWiseApp
    Router ..> Views : shows
    Views ..> Screens
    Views ..> AllocationChart
    Views ..> LineChartCanvas
    Views ..> CountingLabel
    Views ..> InvestmentGuide
    Router ..> HoverGlow
    Router *-- DisclaimerBar : top of every screen
    Views ..> WhyCard
    Canvas <|-- AllocationChart
    Canvas <|-- LineChartCanvas
    Label <|-- CountingLabel

    AdWiseApp *-- FileManager
    AdWiseApp *-- MarketRates
    AdWiseApp *-- LivePrices
    MarketRates ..> Config
    FileManager ..> FileFormat
```

Two more classes are test programs with their own `main`: `quant.QuantCheck` (the quant engine
against hand-worked figures, 17 checks) and `ExceptionCheck` (every custom exception and the
data round trip, 79 checks). `Main` starts the GUI.
