# AdWise frontend guide: this week (Tue 1 – Mon 7 Dec)

For **A (frontend)**. Based on the team work plan, adjusted for what is already built.
Submission is **Thu 10 Dec**. The two dates that matter this week:

- **Sun 6 Dec, integration day:** every screen in the minimum demo works with the real backend.
- **Mon 7 Dec, 11 pm, feature freeze:** after this, bug fixes only.

---

## 1. Where things stand (Tue 1 Dec)

Already done in the scaffold, so you **don't** need to build these:

| Done | Where |
|---|---|
| Window, sidebar menu (different for investor and admin), log out | `ui/Router.java` |
| Login and Register screen | `ui/screens/LoginView.java` |
| Yellow disclaimer bar | `ui/widgets/DisclaimerBar.java` |
| Error pop-up for every custom exception | `Router.showError(e)` |
| Pie chart drawn by hand (no `ObservableList`) | `ui/widgets/PieChartCanvas.java` |
| "Why" card | `ui/widgets/WhyCard.java` |
| Page layout helper (title + scrolling) | `ui/screens/Screens.page(...)` |
| Theme | `src/main/resources/my/edu/um/adwise/ui/theme.css` |

Still yours: **8 screens**, listed in section 4. Each one is a placeholder that already lists its
job; search for them with `grep -rn "TODO(A)" src`.

**Change from the original plan:** you don't need a stub facade. `AdWiseApp` is real and B's
optimiser already works, so build straight against it. Where a backend piece isn't finished yet,
the table in section 3 says when it will be.

---

## 2. Rules for every screen

1. **Only call `AdWiseApp`.** Get it with `r.app()`. Never create stores or services in the UI.
2. **Every facade call that can fail goes in `try` / `catch (AdWiseException ex)`**, and the catch
   does `r.showError(ex)`. That one line is what the video's error montage shows, so don't
   swallow exceptions or print them to the console.
3. **No `ArrayList`, `ObservableList`, `TableView` or JavaFX `PieChart` for our data.** Use
   `GridPane` rows built in a `for` loop over the arrays the facade returns, and `PieChartCanvas`
   for pies. (`getChildren().add(...)` is fine; that's JavaFX's own layout.)
4. **After an action that changes data, redraw the screen** with `r.show(Screen.X)`, so it
   reloads from the backend.
5. **Every list has an empty state**, such as "No portfolio yet. Build one first." A blank page
   looks broken in the video.
6. Use `Screens.page("Title", node1, node2, ...)` for every screen so they all look the same.
7. Work on a branch per screen (`a/quiz-screen`, `a/build-screen` …) and merge to `main` through
   a pull request the same or next day. `main` must always run.

The pattern every button follows:

```java
Button go = new Button("Propose portfolio");
go.getStyleClass().add("primary");
go.setOnAction(e -> {
    try {
        OptimizerResult res = r.app().proposePortfolio(chosen, n);
        // ... show the result ...
    } catch (AdWiseException ex) {
        r.showError(ex);
    }
});
```

---

## 3. What you depend on, and when it's ready

| You need | Facade method | Who | Ready |
|---|---|---|---|
| Quiz questions, submit | `quizQuestions()`, `quizOptions(q)`, `submitQuiz(int[])` | B | ✅ Now |
| Shariah toggle | `setShariahOnly(boolean)` | B | ✅ Now |
| Asset list | `browseAssets()`, `allAssets()` | C (file loading) | **Wed 2 Dec** |
| Optimiser | `proposePortfolio(chosen, n)` | B | ✅ Now (needs assets from C) |
| Amount check, invest | `parseAmount(text)`, `invest(...)` | B | **Thu 3 Dec** |
| AI "why" text | `explain(p)`, `lastExplainerLabel()` | D | ✅ Now (rule-based fallback) |
| Risk and return of a saved portfolio | `portfolioStats(p)` *(new, see below)* | B | **Fri 4 Dec** |
| Drift | `drift(p)`, `needsRebalance(p)` | B | ✅ Now |
| Admin: activate / deactivate | `setAssetActive(id, on)` | B | ✅ Now |
| Admin: add asset, add price | `addAsset(...)`, `addPrice(id, text)` | B | **Sat 5 Dec** |
| Transactions | `myTransactions()` | B | **Mon 7 Dec** |
| Rebalance button | `rebalance()` | B | **Mon 7 Dec** |

**New facade method:** a saved `Portfolio` doesn't keep its volatility or Sharpe ratio, so B will
add `double[] portfolioStats(Portfolio p)` returning `{expectedReturn, volatility, sharpe}`.
Until Fri 4 Dec, show only total value and amount invested.

If something you need isn't ready, build the layout anyway and leave the button calling the facade:
the error pop-up will show "TODO(B)…" until it's done, which is fine during the week.

---

## 4. The screens, one by one

### Quiz: `QuizView` (Tue 1 Dec)

**Shows:** the 5 questions, each with 5 radio buttons; a Submit button; after submitting, the
profile name (Conservative / Moderate / Aggressive) and its advice.

**Calls:** `quizQuestions()`, `quizOptions(q)`, `submitQuiz(answers)`.
**Shows errors:** `InvalidInputException` (a question left unanswered).

```java
String[] qs = r.app().quizQuestions();
ToggleGroup[] groups = new ToggleGroup[qs.length];
VBox form = new VBox(14);
for (int q = 0; q < qs.length; q++) {
    groups[q] = new ToggleGroup();
    VBox block = new VBox(4, new Label((q + 1) + ". " + qs[q]));
    String[] opts = r.app().quizOptions(q);
    for (int o = 0; o < opts.length; o++) {
        RadioButton rb = new RadioButton(opts[o]);
        rb.setToggleGroup(groups[q]);
        rb.setUserData(o);                       // remember which option this is
        block.getChildren().add(rb);
    }
    form.getChildren().add(block);
}
// On Submit:
int[] answers = new int[qs.length];
for (int q = 0; q < qs.length; q++) {
    Toggle t = groups[q].getSelectedToggle();
    answers[q] = (t == null) ? -1 : (int) t.getUserData();   // -1 = unanswered
}
RiskProfile p = r.app().submitQuiz(answers);     // inside try / catch
```

**Done when:** submitting with a question blank shows the error; a full submit shows the
profile; log out and back in and the dashboard still shows that profile (it's saved).

### Dashboard: `DashboardView` (Tue 1 Dec)

Already shows profile, Shariah mode and cash. **Add:**
- A **Shariah-only** checkbox that calls `setShariahOnly(...)` and then `r.show(Screen.DASHBOARD)`.
- If `myPortfolio()` isn't null: total value (`p.totalValue()`), a small `PieChartCanvas`, and a
  yellow warning "Your portfolio has drifted. Rebalance it." when `needsRebalance(p)` is true.
- If there's no profile yet: a button "Take the risk quiz" → `r.show(Screen.QUIZ)`.

### Browse assets: `BrowseView` (Wed 2 Dec)

A read-only catalogue. **Change from the original plan:** asset selection now lives on the Build
screen, so Browse doesn't need to pass data to another screen.

**Shows:** one `GridPane` row per asset from `browseAssets()`: name, type (`typeCode()`), a risk
badge (`riskCategory()`), Shariah status, `describe()`, and latest price
(`getPrices().latest()`). A line above the table: "Shariah-only mode is on: non-compliant assets
are hidden" when it applies. Empty state if the array is empty.

### Build portfolio: `BuildView` (Thu 3 Dec): the main screen of the demo

**Shows, top to bottom:**
1. A checkbox per asset from `browseAssets()` (pick at least 3).
2. An amount field (RM).
3. **Propose** → calls `proposePortfolio(chosen, n)`, then shows one editable `TextField` per
   chosen asset with its weight in %, plus a `PieChartCanvas` of the weights and the expected
   return, volatility and Sharpe from the `OptimizerResult`.
4. **Invest** → reads the weight fields back into a `double[]` (divide by 100), calls
   `parseAmount(text)` then `invest(chosen, weights, n, amount)`, then `r.show(Screen.PORTFOLIO)`.

Collect the ticked assets into a plain array with a counter:

```java
Asset[] chosen = new Asset[all.length];
int n = 0;
for (int i = 0; i < all.length; i++)
    if (boxes[i].isSelected()) chosen[n++] = all[i];
```

**Shows errors:** `RiskProfileNotSetException` (no quiz yet), `AllocationLimitException`
(fewer than 3 assets, a weight over 40%, weights not adding to 100%), `RiskLimitExceededException`,
`NonCompliantAssetException`, `InsufficientDataException`, `InvalidAmountException`
(under RM100, not a number, more than cash). **This one screen can trigger six of the nine
exceptions**, so it carries most of the video's error montage.

**Stretch (only if Sunday's checkpoint is met):** an efficient-frontier scatter on a `Canvas`
from `res.sampleVols[i]`, `res.sampleReturns[i]` for `i < res.sampleCount`, with the chosen
portfolio as a big dot.

### My portfolio: `PortfolioView` (Fri 4 Dec)

**Shows:** `PieChartCanvas` of current weights (`p.currentWeight(i)`); total value, amount
invested, gain or loss; risk and return from `portfolioStats(p)` once B adds it; then one
`WhyCard` per holding using `explain(p)[i]`, and under the cards the small label
`lastExplainerLabel()` ("Written by AI (ILMU …)" or "Written by AdWise's rules").
**Empty state:** "No portfolio yet" with a button to Build.

### Asset manager (admin): `AssetManagerView` (Sat 5 Dec)

**Shows:** a `GridPane` of `allAssets()` with an Active checkbox per row (`setAssetActive`),
a price field + "Add month's price" button per row (`addPrice(id, text)`), and below it a form to
add an asset: type `ChoiceBox` (STOCK, REIT, BOND, MMF), id, name, sector, Shariah checkbox →
`addAsset(...)`. **Shows errors:** `InvalidInputException`.
(`ChoiceBox` needs items; add them one by one with `getItems().add(...)`, never from a list.)

### Investors (admin): `InvestorsView` (Sat 5 Dec)

Read-only `GridPane` of `allInvestors()`: username, profile (or "Not set"), Shariah mode, cash.

### Rebalance: `RebalanceView` and Transactions: `TransactionsView` (Mon 7 Dec)

- **Rebalance:** a row per holding with target %, current %, and drift from `drift(p)`; rows over
  5 points in yellow; a **Rebalance now** button → `rebalance()` → redraw.
- **Transactions:** a `GridPane` of `myTransactions()`: date, type, amount, detail. Empty state.

These two are the first to cut if Monday is short. The demo works without them.

---

## 5. This week, day by day

| Day | Build | Done by end of day |
|---|---|---|
| **Tue 1 Dec** | Quiz, Dashboard | Quiz saves a profile; dashboard shows it and the Shariah toggle works |
| **Wed 2 Dec** | Browse | All assets listed, filter follows Shariah mode (needs C's loading) |
| **Thu 3 Dec** | Build | Propose shows weights and pie; Invest saves a portfolio |
| **Fri 4 Dec** | My portfolio | Pie, figures and why cards for the saved portfolio |
| **Sat 5 Dec** | Asset manager, Investors | Admin can add an asset, add a price, deactivate |
| **Sun 6 Dec** | **Integration (everyone)** | Full investor + admin flow runs end to end on `main` |
| **Mon 7 Dec** | Rebalance, Transactions, polish | **Feature freeze 11 pm**; every exception reachable from a screen |

If a day slips, keep the order: Quiz → Build → Portfolio are the demo. Browse, Asset manager and
the last two can be simpler.

---

## 6. Checklist before Sunday's integration

- [ ] Every screen opens from the sidebar without a crash, for both investor and admin
- [ ] Every screen has an empty state
- [ ] Each of the 9 exceptions can be triggered from a screen and shows the error pop-up
      (list them for D, who writes the video's error script)
- [ ] No `ArrayList`, `ObservableList`, `TableView` or `PieChart` anywhere in `ui/`
- [ ] Restart the app: the portfolio, profile and cash are still there
- [ ] Works on Windows too (`.\mvnw.cmd javafx:run`)

Questions about a facade method → ask **B**. Data files or loading → **C**. AI text → **D**.
