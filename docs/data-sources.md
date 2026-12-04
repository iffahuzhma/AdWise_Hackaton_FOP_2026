# Where AdWise's data comes from

`data/assets.txt` and `data/prices.txt` hold 13 real assets with 36 month-end prices each,
**December 2023 to November 2026**, in ringgit. Collected on 4 December 2026.

## The assets

| Code | Asset | Type | Shariah status | Price source |
|---|---|---|---|---|
| TENAGA | Tenaga Nasional Bhd (5347) | Share | Compliant | Yahoo Finance `5347.KL` |
| IHH | IHH Healthcare Bhd (5225) | Share | Compliant | Yahoo Finance `5225.KL` |
| PCHEM | PETRONAS Chemicals Group Bhd (5183) | Share | Compliant | Yahoo Finance `5183.KL` |
| BIMB | Bank Islam Malaysia Bhd (5258) | Share | Compliant | Yahoo Finance `5258.KL` |
| SDG | SD Guthrie Bhd (5285) | Share | Compliant | Yahoo Finance `5285.KL` |
| TM | Telekom Malaysia Bhd (4863) | Share | Compliant | Yahoo Finance `4863.KL` |
| MAYBANK | Malayan Banking Bhd (1155) | Share | **Not compliant** | Yahoo Finance `1155.KL` |
| KLCC | KLCC Property Holdings and KLCC REIT, stapled (5235SS) | REIT | Compliant | Yahoo Finance `5235SS.KL` |
| AXREIT | Axis REIT (5106) | REIT | Compliant | Yahoo Finance `5106.KL` |
| ALAQAR | Al-'Aqar Healthcare REIT (5116) | REIT | Compliant | Yahoo Finance `5116.KL` |
| SPSK | SP Funds Dow Jones Global Sukuk ETF | Sukuk fund | Compliant | Yahoo Finance `SPSK`, in US dollars |
| FGSUKUK | Franklin Global Sukuk Fund (X Qdis USD) | Sukuk fund | Compliant | Yahoo Finance `0P00011R8U`, in US dollars |
| IMMF | Islamic Money Market Index | Money market | Compliant | Built from Bank Negara Malaysia's rates (below) |

Maybank is there on purpose: it is the one non-compliant asset, so Shariah-only mode has
something to hide.

## Shariah status

- **Shares:** the Securities Commission Malaysia's *List of Shariah-Compliant Securities by the
  Shariah Advisory Council*, effective **27 November 2026** (the latest; the SC updates it every
  May and November). The six compliant shares are in its main list under their stock codes.
  Maybank is not on it.
- **REITs:** the SC's list of approved REITs, which marks Shariah funds with `*`: KLCC Real
  Estate Investment Trust \*, Axis Real Estate Investment Trust \*, Al-`Aqar Healthcare REIT \*.
- **Sukuk funds:** not listed on Bursa, so not on the SC lists. Both are sukuk funds run under
  their own Shariah supervisory boards.

## How the prices were made

- **Shares and REITs:** the monthly close on the last trading day of each month, **adjusted for
  dividends** (Yahoo Finance "adjusted close"), so returns include dividends. The latest price
  is the actual November 2026 close (for example Tenaga: RM12.90 on 30 Nov 2026).
- **Sukuk funds:** the fund's month-end US-dollar price × the month-end ringgit rate (Yahoo
  Finance `MYR=X`: RM4.605 per dollar in Dec 2023, RM4.118 in Nov 2026). They rose in dollars
  but fell slightly in ringgit because the ringgit strengthened: real currency risk for a
  Malaysian investor.
- **Islamic money market index:** no Malaysian Islamic money market fund publishes free monthly
  prices, so this is an index rather than a fund. It starts at RM1.0000 at the end of
  November 2023 and grows every day at Bank Negara Malaysia's **overnight Islamic interbank rate**
  (BNM Open API, `/public/islamic-interbank-rate`, 755 daily rates; weekends and holidays use the
  last rate). An Islamic money market fund's value grows at about this rate, before its fees.
  It reached RM1.0909 by November 2026, about 2.9% a year.

## What the numbers look like

Yearly return and volatility from the 36 monthly prices:

| Code | Return a year | Volatility |
|---|---|---|
| TENAGA | 13.8% | 14.9% |
| IHH | 11.8% | 15.1% |
| PCHEM | 1.2% | 72.6% |
| BIMB | -0.7% | 14.2% |
| SDG | 14.3% | 13.5% |
| TM | 15.6% | 12.6% |
| MAYBANK | 12.1% | 11.8% |
| KLCC | 11.0% | 8.5% |
| AXREIT | 6.0% | 11.4% |
| ALAQAR | 3.6% | 9.9% |
| SPSK | -1.0% | 6.5% |
| FGSUKUK | 0.0% | 6.4% |
| IMMF | 2.9% | 0.0% |

**PETRONAS Chemicals' 72.6% is real, not an error.** Its price fell to RM3.00 by the end of
February 2026, rallied to RM6.07 during March 2026 on very heavy trading (over 76 million shares
on 6 March and 83 million on 9 March, against the usual 10-20 million), then fell back to RM4.05.
AdWise shows it as a very high-risk share and the optimiser keeps its weight small.

## Checked in the app

With these files the optimiser finds valid portfolios for all three profiles, for example:

- Conservative, two sukuk funds + the money market index + KLCC + Tenaga: 4.8% expected return,
  3.3% volatility (limit 6%).
- Moderate, all 12 compliant assets: 8.4% return, 4.3% volatility, Sharpe ratio 1.29.
- Aggressive, all 12 compliant assets: 11.7% return, 7.5% volatility.

Known limit: a Conservative investor who ticks all 12 compliant assets gets an odd mix, because
only about 1 in 20,000 random mixes puts 70% into the three safe assets when nine of the twelve
are shares or REITs. Picking the sukuk funds, the money market index and two or three others
works well.

## Live prices

`data/quotes.txt` maps each asset to a live source. At start-up and on Refresh prices the app
fetches all of them at once (`io/LivePrices.java`):

- Bursa shares and REITs: Yahoo Finance's quote for the `.KL` code, in RM, during trading hours.
- Sukuk funds: their latest US-dollar price (the last New York close) × today's ringgit rate.
- Money market index: its November 2026 value grown to today at BNM's overnight Islamic rate.

These live prices value, buy and rebalance portfolios. The monthly prices above stay the only
input to returns, volatility and the optimiser. The last live prices are saved in
`data/live.txt` for offline use.

To refresh the prices later, repeat the same steps for the newest 36 months and keep the same
format: `code|startMonth|p1|p2|...` with prices oldest first.
