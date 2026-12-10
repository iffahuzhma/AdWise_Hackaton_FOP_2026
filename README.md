![AdWise: a Shariah-aware robo-advisor for students](docs/banner.png)

# AdWise: a Shariah-aware robo-advisor

FOP project, Track 8 (Fintech & Personal Finance). Java backend, JavaFX frontend.
An educational simulator, not financial advice.

## How to run

You need JDK 21 or newer. You don't need to install Maven: the Maven Wrapper
(`mvnw` / `mvnw.cmd`) downloads the right version the first time you run it, and Maven
downloads JavaFX for your system. The first run takes a few minutes; later runs are quick.

Always run it from inside the project folder, because the program reads and writes the
files in `data/`.

### macOS

1. Install Java 21 once: download the macOS installer from [adoptium.net](https://adoptium.net),
   or with Homebrew:

   ```bash
   brew install --cask temurin@21
   ```

2. Get the project: double-click the zip to unzip it, or clone it:

   ```bash
   git clone https://github.com/iffahuzhma/AdWise_Hackaton_FOP_2026.git
   ```

3. Open Terminal in the project folder: type `cd ` (with a space), drag the folder onto the
   Terminal window, and press Return.

4. Run it:

   ```bash
   ./mvnw javafx:run
   ```

   If it says "permission denied", run `sh mvnw javafx:run` instead.

### Windows (PowerShell)

1. Install Java and Git once, then **close and reopen PowerShell** so it can find them:

   ```powershell
   winget install EclipseAdoptium.Temurin.21.JDK
   winget install Git.Git
   ```

2. Get the project: right-click the zip and choose **Extract All**, or clone it:

   ```powershell
   git clone https://github.com/iffahuzhma/AdWise_Hackaton_FOP_2026.git
   ```

3. Go into the folder and run it:

   ```powershell
   cd AdWise_Hackaton_FOP_2026
   .\mvnw.cmd javafx:run
   ```

If `java -version` says "not recognized", Java isn't on PATH: reinstall Temurin and tick
"Add to PATH" and "Set JAVA_HOME".

### In an IDE (IntelliJ or NetBeans)

Open the folder as a **Maven project** and run the Maven goal `javafx:run`. Don't press the
green run button on `Main`, which starts without JavaFX and fails.

### Accounts

Seed accounts: `admin` / `admin123` (admin) and `aisyah` / `pass123` (investor, quiz not
taken yet, RM 10,000 cash).

### AI explanations (optional)

The AI explainer uses the ILMU API (Malaysian LLM, OpenAI-compatible). To turn it on, copy
`data/config.example.txt` to `data/config.txt` (on Windows:
`copy data\config.example.txt data\config.txt`) and paste your ILMU key (from console.ilmu.ai,
starts with `sk-`) after `LLM_API_KEY=`. Without a key, or if the call fails, the app uses the
rule-based explainer, so everything still works.
`config.txt` is git-ignored; never put your API key in the submitted zip.

## Project structure

```
data/                     users, assets, prices, portfolios, transactions (.txt) + config
src/main/java/my/edu/um/adwise/
  Main.java               entry point
  AdWiseApp.java          facade: the only backend class the GUI calls
  ExceptionCheck.java     79 end-to-end checks (run separately, see below)
  model/user/             User (abstract) -> Investor, Admin; Screen
  model/asset/            Asset (abstract) -> Stock, Reit, BondFund, MoneyMarketFund; PriceSeries
  model/profile/          RiskProfile (abstract) -> Conservative, Moderate, Aggressive
  model/portfolio/        Portfolio, Holding, Transaction
  store/                  arrays + counters, no Collections
  service/                Auth, Quiz, Portfolio, Rebalance, Admin, Zakat
  quant/                  Stats, Optimizer, OptimizerResult, Rng, QuantCheck
  ai/                     Explainer, Profiler, Advisor (each LLM + rule-based), IlmuClient
  io/                     FileManager, Config, FileFormat, LivePrices, MarketRates
  exception/              AdWiseException + 9 subclasses
  ui/                     FxApp, Router, screens/, widgets/
src/main/resources/.../ui/theme.css
```

## Checking the maths

`QuantCheck` compares the quant engine with figures worked out by hand in a spreadsheet
(the same prices are in `docs/quantcheck-prices.csv`). It should print `17 passed, 0 failed`.

```bash
./mvnw -q compile
java -cp target/classes my.edu.um.adwise.quant.QuantCheck
```

`ExceptionCheck` feeds the facade the mistakes a user could make (a wrong password, a bad
amount, a 50% weight, a non-compliant asset in Shariah-only mode and so on), checks that each
one raises the right exception, then restarts and checks that cash and portfolios come back
the same. It works on a copy of the data in a temporary folder, so `data/` is never touched.
It should print `79 passed, 0 failed`.

```bash
java -cp target/classes my.edu.um.adwise.ExceptionCheck
java -Duser.language=de -Duser.country=DE -cp target/classes my.edu.um.adwise.ExceptionCheck
```

The second line runs it as a laptop set to German would, writing numbers with a comma
(9545,00), to prove the data files still save and load there.

## What is done and what is left

The work is on `main` and the feature branches (`a/*` frontend, `b/*` backend,
`c/*` data and files, `d/*` AI and checks); each member merges their own branches.
`c/real-data` is the latest: real assets and live prices.

Done and working:

- **GUI:** login, register, browse assets with a price chart for each, dashboard (key figures, your risk limits, a zakat estimate and
  recent activity), risk quiz with what each profile means, build a portfolio with a live
  bar chart of the weights, coloured by kind of investment, your portfolio with a value-over-time chart and "why these assets?" cards, rebalance with a preview of every
  trade, transactions with a summary, the
  Ask AdWise chat, and the admin's asset manager and investor list.
- **Backend:** SHA-256 login, a 12-question risk quiz (risk capacity and risk tolerance), the Monte Carlo optimiser (20,000 draws, seed 42)
  with every allocation and risk rule, investing, rebalancing and the transaction history.
- **Data:** 21 real assets with 36 month-end prices each (Dec 2023 to Nov 2026): twelve
  Shariah-compliant Bursa shares, Maybank (not compliant), four Islamic REITs, Sunway REIT (not
  compliant), two global sukuk funds priced in ringgit, and an Islamic money market index built
  from Bank Negara's rates. Shariah status from the SC's lists of 27 Nov 2026. Sources and
  method: `docs/data-sources.md`.
- **Files:** all five data files load at start and are saved after every change, so
  everything is still there after a restart.
- **Live rates:** at start-up the app fetches Bank Negara Malaysia's OPR (the risk-free return
  in every Sharpe ratio) and Kijang Emas gold price (the zakat nisab is 85 g of gold) from BNM's
  free Open API. The last ones fetched are saved in `data/rates.txt`, so offline it uses those,
  and the screen says which. `LIVE_RATES=false` in `config.txt` turns fetching off.
- **Live prices:** at start-up, and with a Refresh prices button, the app fetches today's price
  for every asset (Bursa shares and REITs from Yahoo Finance, the sukuk funds in US dollars at
  today's ringgit rate, the money market index from Bank Negara) at the same time, for up to 6
  seconds. Portfolios are valued, bought and rebalanced at these prices, and each price shows
  its time. Offline it uses `data/live.txt`, the copy saved at the last refresh, or the last
  monthly close; the screen says which. The optimiser still uses the monthly prices only.
  `LIVE_PRICES=false` in `config.txt` turns fetching off. Yahoo's quote service is free but
  unofficial, which is why the fallback matters.
- **AI:** two features on ILMU's chat API, each with a rule-based offline fallback, so they work
  with no key or no internet:
  - **the risk profile:** ILMU reads all 12 quiz answers and decides Conservative, Moderate or
    Aggressive, with the reason, anything to fix first and what portfolio suits. A scoring rule
    (the lower of risk capacity and risk tolerance, each out of 30) checks it: if the AI's choice
    is two steps away, AdWise moves it one step back and says so. Offline, the rule decides.
  - the "why these assets?" cards on My portfolio
  - **Ask AdWise**, a chat about your own portfolio, risk profile, rebalancing, zakat and Islamic
    finance terms (English or Malay). It gets your real figures, remembers the last 2 questions,
    and is told never to give buy or sell tips, predict prices, invent numbers or rule on
    Shariah status itself.
- **Class diagram:** `docs/class-diagram.md` (GitHub draws it), with images for the report in
  `docs/diagrams/`: an overview, the model's three hierarchies, the services, the AI, the
  exceptions, and the file I/O and GUI.
- **Checks:** `QuantCheck` (17 checks) and `ExceptionCheck` (79 checks: all 9 exceptions
  fire, data survives a restart, and the zakat estimate), all passing. `ExceptionCheck` now
  also covers the offline fallbacks: what happens with no internet, no `rates.txt`, and a
  saved `live.txt` with stale prices.

Still to do:

| Who | What | Due |
|---|---|---|
| C | Report (the class diagram is done: `docs/class-diagram.md`) | Sat 5 Dec |
| D | Spreadsheet screenshot next to the `QuantCheck` output, for the report | with the report |
| Everyone | The 5-7 minute video: each member presents their own part | Thu 10 Dec |

All screens are built; nothing in the code is marked `TODO` any more (the
`Screens.todo()` placeholder helper remains but is unused).

| Member | Role | Owns |
|---|---|---|
| A | Frontend | `ui/`: every screen, `AllocationChart`, theme |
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
