# AdWise demo videos: scripts for the slides

There are three videos for the FourEyes slides:

| # | Video | Slide | Length |
|---|---|---|---|
| 1 | Overview: every feature | Overview | about 2½ min |
| 2 | Why use AdWise? (for students) | "AdWise helps beginners practise, understand and evaluate portfolio choices" | about 1½ min |
| 3 | AdWise in action: the exceptions | "AdWise in Action" table, steps 1–7 | about 3 min |

Each script gives:
- **Time**: roughly where the shot starts.
- **Screen**: what to show.
- **Do**: what to click or type.
- **Say**: the voice-over, or an on-screen caption if you record without a voice.

Every message quoted in video 3 was checked against the code on 9 Dec 2026, so the alerts will
show exactly these words.

---

## Before recording (all three videos)

1. **Start from clean seed data.** Save your current data, then reset it to the committed
   version:
   ```bash
   cp -r data /tmp/adwise-data-backup
   git checkout -- data/users.txt data/portfolios.txt data/transactions.txt data/live.txt data/rates.txt
   ```
2. **Put the ILMU key in `data/config.txt`.**
   - Videos 1 and 3 show a real AI explanation and a real chat answer.
   - Never show `config.txt` on screen.
3. **Run the app.**
   ```bash
   ./mvnw -q javafx:run
   ```
   - Make the window about 1280×800.
   - Turn on Do Not Disturb so no notifications pop up.
4. **Record** with macOS screen recording (Cmd-Shift-5 → *Record Selected Portion* → around the
   AdWise window).
   - Record each step as its own short clip; it is easier to cut.
5. **Afterwards, reset `data/` again** so the demo account `demo` and the test asset `NEWCO`
   do not go into the final zip:
   ```bash
   git checkout -- data/
   ```
   - Then copy `data/config.txt` back from `/tmp/adwise-data-backup` if you need the key. It
     is git-ignored, so `git checkout` leaves it alone anyway.

**Accounts:**
- `admin` / `admin123`: admin
- `aisyah` / `pass123`: investor, Moderate, already has a portfolio
- `demo` / `demo123`: created during video 3

---

## Video 1 · Overview (about 2½ min)

**Goal:** in one pass, show that AdWise is a complete robo-advisor. Show each feature for a few
seconds; don't explain it in depth.

| Time | Screen | Do | Say |
|---|---|---|---|
| 0:00 | Login | Show the login page | "This is AdWise, a Shariah-aware robo-advisor that lets students practise investing with simulated cash." |
| 0:08 | Register | Click *Register new account*, fill in `nadia` / `nadia123` twice, click *Create account* | "Anyone can open an account; new investors get RM10,000 of practice cash." |
| 0:18 | Risk Quiz | Answer the 12 questions (mid answers), click *See my result* | "Twelve questions in two parts: what you can afford, and how you feel about risk. The ILMU AI reads the answers and decides the profile, kept within one step of the rule-based score." |
| 0:35 | Quiz result | Point at the profile card and the AI's reason | "Each profile sets limits: how much the portfolio may swing, and how much may be in shares." |
| 0:42 | Dashboard | Show the tiles counting up, the zakat card and the Shariah switch | "The dashboard shows the key numbers, a zakat estimate using today's gold price from Bank Negara, and the Shariah-only switch." |
| 0:55 | Browse Assets | Scroll the 21 assets, click Tenaga to show its price chart, point at the live price note | "There are 21 real Malaysian assets: shares, REITs, sukuk funds and an Islamic money market index, with 36 months of real prices and live prices from Yahoo Finance." |
| 1:08 | Investment guide | Click *ⓘ Investment guide*, flick through the STOCK, REIT, BOND, MMF, VOLATILITY, SHARPE and REBALANCE tabs | "A built-in guide explains every investment type and term, using the student's own numbers." |
| 1:20 | Build Portfolio | Amount `5000`; tick Tenaga, KLCC, SPSK, IMMF, Gamuda; *Propose weights* | "Pick the assets and AdWise's optimiser tests 20,000 random mixes that obey every rule and picks the best for this risk profile." |
| 1:35 | Proposal | Point at the bar chart (colours by kind, 40% cap line) and the return, volatility and Sharpe numbers; click *Invest* | "Each bar is one asset, coloured by its kind; the dashed line is the 40% cap. Then we invest." |
| 1:45 | Your Portfolio | Show the value-over-time chart and the AI explanation for each holding | "The portfolio page tracks the value over time, and the AI explains why each holding is there." |
| 1:58 | Rebalance | Log in as `aisyah`, open Rebalance, show the drift and the trade preview, click *Rebalance now* | "As prices move, weights drift. AdWise shows the drift and the exact trades before rebalancing." |
| 2:10 | Transactions | Show the list and summary | "Every investment and rebalance is recorded." |
| 2:15 | Ask AdWise | Ask "Is my portfolio too risky for me?" | "Students can ask questions in plain language; AdWise answers from their own portfolio." |
| 2:25 | Asset Manager (admin) | Log in as `admin`, show the asset table, the add form and the active switch | "Admins manage the asset list: add assets, add prices, and deactivate assets." |
| 2:32 | End | Back on the login screen | "AdWise: practise, understand and evaluate, before risking real money." |

---

## Video 2 · Why use AdWise? (about 1½ min)

**Goal:** follow the slide's **Problem → What AdWise provides** table. This video is driven by
the narration: for each row, say the problem, then show the feature for 10–15 seconds. The rows
follow the fixed version of the slide (see `docs/slide-fixes.md`).

| Time | Problem (say it first) | Show | Say |
|---|---|---|---|
| 0:00 | Intro | Dashboard | "Most students want to start investing but don't know where to begin, and mistakes with real money hurt. AdWise is a safe place to learn." |
| 0:10 | **Investment concepts feel unfamiliar** | Investment guide: the STOCK tab, then VOLATILITY; then Portfolio's AI explanation | "Shares, REITs, sukuk, volatility, Sharpe ratio: the guide explains each one with the student's own numbers, and the AI explains why each holding is in their portfolio." |
| 0:28 | **Different investors have different risk preferences** | Risk Quiz → result card with the AI's reason and the limits | "A 12-question quiz checks both what you can afford and how you feel about risk. The AI picks a profile, and that profile caps how risky the portfolio may be." |
| 0:45 | **Learning with real money can be costly** | Dashboard cash tile → Build → Invest → Transactions | "Everyone starts with RM10,000 of simulated cash, invests in real Malaysian assets at real prices, and every trade is recorded. Mistakes cost nothing." |
| 1:00 | **Portfolio weights can become unbalanced** | Rebalance: drift table and trade preview | "As prices move, weights drift away from the plan. AdWise shows the drift and the exact trades to fix it." |
| 1:12 | **Islamic investing rules are hard to check** *(new row)* | Shariah-only switch hiding Maybank and Sunway REIT; zakat card | "For Muslim students, Shariah-only mode uses the Securities Commission's latest list, and the zakat estimate uses today's gold price." |
| 1:25 | Close | Login screen with logo | "AdWise helps beginners practise, understand and evaluate portfolio choices, before they risk real money." |

---

## Video 3 · AdWise in action: the exceptions (about 3 min)

**Goal:** walk the slide's 7 steps, and at each step make the user mistake that triggers a
custom exception. Each exception shows a clear alert, and the app carries on.

**Before recording:** reset `data/` (see above), log out, and start on the login screen.

| Step | Do (type exactly this) | Alert shown (exception) |
|---|---|---|
| **1 Register / log in** | *Register new account* → `aisyah` / `secret1` / `secret1` → *Create account* | `The username "aisyah" is already taken.` (**DuplicateUserException**) |
| | Change to `demo` / `abc` / `abc` → *Create account* | `Passwords need at least 6 characters.` (**InvalidInputException**) |
| | *Back to login* → `aisyah` / `wrong` → *Log in* | `Wrong username or password.` (**InvalidLoginException**) |
| | Register `demo` / `demo123` / `demo123` → you are logged in | (works) |
| **2 Risk quiz** | Open **Build** first | Shows "Take the risk quiz first": AdWise stops the build *before* it can fail (**RiskProfileNotSetException** is prevented by design) |
| | *Take the risk quiz* → answer everything except question 3 → *See my result* | `Question 3 has no answer.` (**InvalidInputException**) |
| | Answer question 3; give the **lowest** answer everywhere → *See my result* | Result: **Conservative**, with the AI's reason. Say: "Conservative allows at most 30% in shares and REITs." |
| **3 Browse and select** | **Browse**: Shariah-only is on, so 19 assets show. Turn it off: 21 (Maybank and Sunway REIT appear). Turn it back on. | Say: "In Shariah-only mode non-compliant assets are never offered, so **NonCompliantAssetException** cannot be reached from the screen." |
| | **Build**: amount `1000`, tick only Tenaga and KLCC → *Propose weights* | `Pick at least 3 assets: no single asset may be more than 40% of a portfolio.` (**AllocationLimitException**) |
| **4 Generate and explain the chart** | Also tick *SP Funds Global Sukuk ETF (priced in RM)* and *Islamic Money Market Index (BNM rates)* → *Propose weights* | Proposal of about 14 / 16 / 31 / 39%. Explain: one bar per asset, colour = kind (navy shares, blue REITs, gold sukuk, light-yellow money market), dashed line = 40% cap per asset, legend = total per kind |
| | Change the amount to `50` → *Invest* | `The minimum investment is RM100.00.` (**InvalidAmountException**) |
| | Change the amount to `abc` → *Invest* | `Enter the amount as a number, for example 500.` (**InvalidAmountException**) |
| | Amount back to `1000`. Set Tenaga's weight to `55` (others 15, 15, 15) → *Invest* | `Tenaga Nasional Bhd is 55.0%: no single asset may be more than 40%.` (**AllocationLimitException**) |
| | Weights `20 / 10 / 30 / 30`: the chart says in red that these add up to 90% → *Invest* | `Your weights add up to 90.0%; they must add up to 100%.` (**AllocationLimitException**) |
| | Weights `40 / 35 / 15 / 10` → *Invest* | `Stocks and REITs make up 75.0% of this mix; a conservative profile allows at most 30.0%.` (**RiskLimitExceededException**) |
| **5 AI explanation** | *Propose weights* again (restores the optimiser's mix) → *Invest* | Invested RM1,000.00 in 4 assets |
| | **Your Portfolio**: scroll to the AI explanation | Read one line aloud, e.g. why the money market index is there |
| | **Ask AdWise**: click *Ask* with an empty box | `Type a question first.` (**InvalidInputException**) |
| | Ask "Why is most of my money in sukuk and money market?" | A real ILMU answer |
| **6 Invest and rebalance** | **Transactions**: the INVEST row. **Rebalance**: the drift and the trade preview (*Rebalance now* if any asset drifted, otherwise *Rebalance anyway*) | Works: the happy path. A REBALANCE row appears in Transactions |
| **7 Admin** | *Log out* → `admin` / `admin123` → **Asset Manager** | |
| | *Add an asset*: code `BAD-1!`, any name and sector → *Add asset* | `The code can only use letters and digits, up to 10 of them.` (**InvalidInputException**) |
| | Code `NEWCO`, name `New Company Bhd`, sector `Tech`, STOCK, compliant → *Add asset*; add price `2.50` | Works; show the active switch (deactivate, then reactivate) |
| | *Log out* → `demo` / `demo123` → **Build** → amount `1000`; tick Tenaga, SP Funds sukuk, money market, **New Company Bhd** → *Propose weights* | `New Company Bhd has only 1 monthly prices; at least 13 are needed.` (**InsufficientDataException**) |
| **Proof** | Cut to a terminal: `java -cp target/classes my.edu.um.adwise.ExceptionCheck`, and show the last line | `79 passed, 0 failed: every mistake is caught by the right exception.` Mention that this includes RiskProfileNotSet and NonCompliantAsset |

**Closing line:** "Nine custom exceptions, all subclasses of AdWiseException. Seven come from the
screen, two are prevented by the interface itself, and all nine are proved by 79 automated checks."

---

## Coverage check: every custom exception appears in video 3

| Exception | Where in video 3 |
|---|---|
| InvalidLoginException | Step 1 |
| DuplicateUserException | Step 1 |
| InvalidInputException | Steps 1, 2, 5, 7 |
| RiskProfileNotSetException | Step 2 (prevented) + proof |
| AllocationLimitException | Steps 3, 4 |
| NonCompliantAssetException | Step 3 (prevented) + proof |
| InvalidAmountException | Step 4 |
| RiskLimitExceededException | Step 4 |
| InsufficientDataException | Step 7 |
