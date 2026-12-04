# Where AdWise's data comes from

`data/assets.txt` and `data/prices.txt` hold 21 real assets with 36 month-end prices each,
**December 2023 to November 2026**, in ringgit. Collected on 4 December 2026 (13 assets) and
5 December 2026 (8 more).

## The assets

| Code | Asset | Type | Shariah status | Price source |
|---|---|---|---|---|
| TENAGA | Tenaga Nasional Bhd (5347) | Share | Compliant | Yahoo Finance `5347.KL` |
| IHH | IHH Healthcare Bhd (5225) | Share | Compliant | Yahoo Finance `5225.KL` |
| PCHEM | PETRONAS Chemicals Group Bhd (5183) | Share | Compliant | Yahoo Finance `5183.KL` |
| BIMB | Bank Islam Malaysia Bhd (5258) | Share | Compliant | Yahoo Finance `5258.KL` |
| SDG | SD Guthrie Bhd (5285) | Share | Compliant | Yahoo Finance `5285.KL` |
| TM | Telekom Malaysia Bhd (4863) | Share | Compliant | Yahoo Finance `4863.KL` |
| PETGAS | PETRONAS Gas Bhd (6033) | Share | Compliant | Yahoo Finance `6033.KL` |
| MAXIS | Maxis Bhd (6012) | Share | Compliant | Yahoo Finance `6012.KL` |
| QL | QL Resources Bhd (7084) | Share | Compliant | Yahoo Finance `7084.KL` |
| GAMUDA | Gamuda Bhd (5398) | Share | Compliant | Yahoo Finance `5398.KL` |
| NESTLE | Nestle (Malaysia) Bhd (4707) | Share | Compliant | Yahoo Finance `4707.KL` |
| MISC | MISC Bhd (3816) | Share | Compliant | Yahoo Finance `3816.KL` |
| MAYBANK | Malayan Banking Bhd (1155) | Share | **Not compliant** | Yahoo Finance `1155.KL` |
| KLCC | KLCC Property Holdings and KLCC REIT, stapled (5235SS) | REIT | Compliant | Yahoo Finance `5235SS.KL` |
| AXREIT | Axis REIT (5106) | REIT | Compliant | Yahoo Finance `5106.KL` |
| ALAQAR | Al-'Aqar Healthcare REIT (5116) | REIT | Compliant | Yahoo Finance `5116.KL` |
| ALSALAM | Al-Salam REIT (5269) | REIT | Compliant | Yahoo Finance `5269.KL` |
| SUNREIT | Sunway REIT (5176) | REIT | **Not compliant** | Yahoo Finance `5176.KL` |
| SPSK | SP Funds Dow Jones Global Sukuk ETF | Sukuk fund | Compliant | Yahoo Finance `SPSK`, in US dollars |
| FGSUKUK | Franklin Global Sukuk Fund (X Qdis USD) | Sukuk fund | Compliant | Yahoo Finance `0P00011R8U`, in US dollars |
| IMMF | Islamic Money Market Index | Money market | Compliant | Built from Bank Negara Malaysia's rates (below) |

Maybank and Sunway REIT are there on purpose: they are not Shariah-compliant, so Shariah-only
mode has something to hide, and an investor who turns it off has a bank and another REIT to pick.

## Shariah status

- **Shares:** the Securities Commission Malaysia's *List of Shariah-Compliant Securities by the
  Shariah Advisory Council*, effective **27 November 2026** (the latest; the SC updates it every
  May and November). All twelve compliant shares are in its main list under their stock codes.
  Maybank is not on it.
- **REITs:** the SC's list of approved REITs, which marks Shariah funds with `*`: KLCC Real
  Estate Investment Trust \*, Axis Real Estate Investment Trust \*, Al-`Aqar Healthcare REIT \*,
  Al-Salam Real Estate Investment Trust \*. Sunway REIT is on the list without `*`. (AME REIT is
  also marked `*` but listed only in 2024, too late for 36 months of prices.)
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
| PETGAS | 4.9% | 8.2% |
| MAXIS | 5.7% | 18.1% |
| QL | 4.2% | 16.5% |
| GAMUDA | 29.5% | 29.7% |
| NESTLE | -0.7% | 28.8% |
| MISC | 10.2% | 12.4% |
| MAYBANK | 12.1% | 11.8% |
| KLCC | 11.0% | 8.5% |
| AXREIT | 6.0% | 11.4% |
| ALAQAR | 3.6% | 9.9% |
| ALSALAM | 8.7% | 19.1% |
| SUNREIT | 15.4% | 15.5% |
| SPSK | -1.0% | 6.5% |
| FGSUKUK | 0.0% | 6.4% |
| IMMF | 2.9% | 0.0% |

**PETRONAS Chemicals' 72.6% is real, not an error.** Its price fell to RM3.00 by the end of
February 2026, rallied to RM6.07 during March 2026 on very heavy trading (over 76 million shares
on 6 March and 83 million on 9 March, against the usual 10-20 million), then fell back to RM4.05.
AdWise shows it as a very high-risk share and the optimiser keeps its weight small.

## Checked in the app

With these files the optimiser finds valid portfolios for every profile, even when all 19
compliant assets are ticked (Conservative: 5.0% expected return, 3.9% volatility; Moderate:
9.6% and 7.8%; Aggressive: 14.1% and 11.0%). It first draws how much goes into shares and REITs
(never more than the profile allows), then splits each part randomly, so a careful investor's
mixes still put enough into the sukuk funds and the money market index.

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
