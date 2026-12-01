# AdWise: a Shariah-aware robo-advisor

FOP project, Track 8 (Fintech & Personal Finance). Java backend, JavaFX frontend.
An educational simulator, not financial advice.

## How to run

You need JDK 21 or newer and Git. You don't need to install Maven: the Maven Wrapper
(`mvnw` / `mvnw.cmd`) downloads the right version the first time you run it, and Maven
downloads JavaFX for your system. The first run takes a few minutes; later runs are quick.

Run it from this folder, because the program reads and writes the files in `data/`.

### macOS / Linux

```bash
./mvnw javafx:run
```

### Windows (PowerShell)

Install Java and Git once, then **open a new PowerShell window** so it can find them:

```powershell
winget install EclipseAdoptium.Temurin.21.JDK
winget install Git.Git
```

Get the code and run it:

```powershell
git clone https://github.com/iffahuzhma/AdWise_Hackaton_FOP_2026.git
cd AdWise_Hackaton_FOP_2026
.\mvnw.cmd javafx:run
```

To turn on the AI explainer: `copy data\config.example.txt data\config.txt`, then put your key
in `config.txt` with Notepad.

If `java -version` says "not recognized", Java isn't on PATH: reinstall Temurin and tick
"Add to PATH" and "Set JAVA_HOME". In IntelliJ or NetBeans, open the folder as a Maven project
and run the Maven goal `javafx:run`; don't press the green run button on `Main`, which
starts without JavaFX.

Seed accounts: `admin` / `admin123` (admin) and `aisyah` / `pass123` (investor).

The AI explainer uses the ILMU API (Malaysian LLM, OpenAI-compatible) and is optional.
To turn it on, copy `data/config.example.txt` to `data/config.txt` and paste your ILMU key
(from console.ilmu.ai, starts with `sk-`) after `LLM_API_KEY=`. Without a key, or if the call
fails, the app uses the rule-based explainer.
`config.txt` is git-ignored; never put your API key in the submitted zip.

## Project structure

```
data/                     users, assets, prices, portfolios, transactions (.txt) + config
src/main/java/my/edu/um/adwise/
  Main.java               entry point
  AdWiseApp.java          facade: the only backend class the GUI calls
  model/user/             User (abstract) -> Investor, Admin; Screen
  model/asset/            Asset (abstract) -> Stock, Reit, BondFund, MoneyMarketFund; PriceSeries
  model/profile/          RiskProfile (abstract) -> Conservative, Moderate, Aggressive
  model/portfolio/        Portfolio, Holding, Transaction
  store/                  arrays + counters, no Collections
  service/                Auth, Quiz, Portfolio, Rebalance, Admin
  quant/                  Stats, Optimizer, OptimizerResult, Rng, QuantCheck
  ai/                     Explainer -> LlmExplainer, RuleBasedExplainer
  io/                     FileManager, Config
  exception/              AdWiseException + 9 subclasses
  ui/                     FxApp, Router, screens/, widgets/
src/main/resources/.../ui/theme.css
```

## What is done and what is yours

Already working: the folder layout, all three inheritance hierarchies, the array stores,
all 10 exception classes, register / login with SHA-256 hashing, the risk quiz,
`users.txt` load and save, the facade, the seeded RNG, and the login screen and router.

Everything else is marked with its owner. List your own tasks with:

```bash
grep -rn "TODO(A)" src
```

Use `TODO(B)`, `TODO(C)` or `TODO(D)` for the other members.

| Member | Role | Owns |
|---|---|---|
| A | Frontend | `ui/`: every screen, `PieChartCanvas`, theme |
| B | Backend | `model/`, `store/`, `service/`, `quant/`, `AdWiseApp` |
| C | Documentation | `exception/`, `io/`, the data files, class diagram, report |
| D | Video & floater | `ai/`, `QuantCheck`, the video |

## Rules to keep

- No `java.util` imports in the backend: no `ArrayList`, `HashMap`, `Arrays`, `Scanner` or `Random`.
  Use arrays with a counter, `BufferedReader` and `quant/Rng`.
- Every screen calls the facade inside `try`, catches `AdWiseException`,
  and passes it to `router.showError(e)`.
- Data files use `|` as the separator. Lines starting with `#` are comments.
- Assets are deactivated, never deleted, so saved portfolios always reload.
