# Fixes for the FourEyes slides

These are checked against the code on 9 Dec 2026. The scripts for the three demo videos are in
`docs/demo-videos.md`.

## Slide: "AdWise helps beginners practise, understand and evaluate portfolio choices"

| Row | Now | Change to | Why |
|---|---|---|---|
| Investment concepts feel unfamiliar | Asset descriptions and short AI explanations for each holding | **Investment guide (7 topics) plus AI explanations for each holding and the Ask AdWise chat** | The guide and the chat were added after the slide was made |
| Different investors have different risk preferences | **Five-question** risk quiz and profile-specific allocation limits | **12-question risk quiz (what you can afford + how you feel about risk); the AI picks the profile, which sets volatility and share limits** | The quiz has 12 questions now; "five" is wrong |
| Learning with real money can be costly | Simulated cash, investments and transaction history | **RM10,000 of simulated cash, 21 real Malaysian assets at real prices, full transaction history** | Says what makes the practice realistic |
| Portfolio weights can become unbalanced | Allocation chart, target weights and rebalancing alerts | (keep) **Allocation bar chart, target weights, drift alerts and a trade preview before rebalancing** | Optional: the trade preview is a strong point |
| *(new)* **Islamic investing rules are hard to check** | | **Shariah-only mode using the Securities Commission's Nov 2026 list, plus a zakat estimate from BNM's gold price** | This is AdWise's main difference from other robo-advisors; it should be on the "why" slide |

If the table is too tall with five rows, the new row is more important than the "costly" row's
extra detail.

## Slide: "AdWise in Action"

1. **The left column is titled "Exception", but it holds step numbers 1–7.** Rename it **Step**
   and add a third column, **Exception shown**:

   | Step | Example demonstration | Exception shown |
   |---|---|---|
   | 1 | Register / log in | DuplicateUser, InvalidInput, InvalidLogin |
   | 2 | Complete the risk questionnaire and show the result | InvalidInput (unanswered question); RiskProfileNotSet prevented: Build asks for the quiz first |
   | 3 | Browse assets and select preferences | AllocationLimit (fewer than 3 assets); NonCompliantAsset prevented by Shariah-only mode |
   | 4 | Generate a portfolio and explain its chart | InvalidAmount, AllocationLimit (over 40%, not 100%), RiskLimitExceeded |
   | 5 | Display an actual AI explanation | InvalidInput (empty question) |
   | 6 | Show simulated investment and rebalancing | (none: the normal path) |
   | 7 | Show the admin's main asset-management functions | InvalidInput (bad code), InsufficientData (new asset with 1 price) |

2. **"Seven exceptions" needs to be precise.** AdWise has **9 custom exceptions** (all extend
   `AdWiseException`, 10 classes in all).
   - 7 can be triggered from the screen.
   - 2 (RiskProfileNotSet, NonCompliantAsset) are blocked by the interface before they can
     happen.
   - All 9 are proved by `ExceptionCheck` (79 checks pass).

   Suggested subtitle: *"9 custom exceptions: 7 shown live, 2 prevented by design, all 9
   tested."*

3. **Step 6:** drop "if implemented". Investing and rebalancing both work.

4. **The empty left panel** is where video 3 goes.
