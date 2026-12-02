# Custom hard midterm: Package hub

Harder than any past midterm. It combines the toughest parts of the past ones (radio + checkbox, code split by `-`, cross-field validation, text transform, "golden" digits, disabled buttons, history lists, averages, rounds with random numbers) with things none of them had (moving cards by 2, sort, live filter, counts per category, errors on the page instead of `alert`).

**Time: 100 minutes. 80 points. One .html file. No solution included.**

Visuals barely matter: anything that resembles the picture is fine. The points are in the functionality.

![Layout](layout.png)

---

## Task

Create a web page for a package delivery hub.

At the top, the user enters a package: the **recipient's name and surname**, a **tracking code**, the **weight** in kg, the **city** from a dropdown (Skopje, Bitola, Ohrid), the **delivery type** with radio buttons (Standard, Express), and whether the package is **fragile** (checkbox). Next to the form is an info panel, below it the package cards, and at the bottom two lists: **Delivered** and **Returned**.

1. **Errors on the page (5 points).** Every error message is written into a red paragraph under the form (no `alert`). After a successful add, the paragraph is cleared. All fields, including the radio buttons, must be filled; otherwise show an error.

2. **Recipient (5 points).** It must be exactly two words separated by one space, containing only letters (any case). On the card it is shown capitalized: `ana PETROVA` → `Ana Petrova`.

3. **Tracking code (10 points).** The format is `XX-0000-XX`: two uppercase letters, a dash, four digits, a dash, two uppercase letters. The first two letters must match the selected city: **SK** for Skopje, **BT** for Bitola, **OH** for Ohrid. A wrong format and a city mismatch show two different error messages.

4. **Weight (5 points).** An integer from 1 to 50, otherwise an error.

5. **Duplicates (5 points).** A code that already exists on any card on the page (delivered or not) cannot be added again.

6. **Adding (5 points).** If everything is valid, a card is added at the end, and then **all fields are reset**: inputs empty, the first city selected, no radio button selected, the checkbox unticked.

7. **Price and style (5 points).** Price = `100 + 20 × weight`. Express doubles it, and then a fragile package adds 150. **Golden code:** if all four digits of the code are the same (`SK-7777-ZZ`), the price is 0 and the card gets a gold border. Card color by weight: up to 5 kg green, 6–20 kg yellow, over 20 kg red.

8. **Moving cards (10 points).** Each card has four buttons. ‹ and › move it one position left or right. « and » move it **two** positions left or right. If there are fewer than two cards in that direction, the card moves to the very start or end. At the edge, nothing happens.

9. **Deliver / Return (5 points).** **Deliver**: the card turns gray, gets a "DELIVERED" line, and **all six of its buttons are disabled**. An item `code - name - price` is added to the Delivered list. **Return**: the card is removed from the page, and an item `code - name` is added to the Returned list.

10. **Info panel (5 points).** It always shows, for packages that are in the hub (on the page and not delivered):
    - the total price,
    - the average weight with 1 decimal (0 when there are none),
    - the number of packages per city, listing only cities with at least one package, e.g. `Skopje: 2, Bitola: 1`.

    It must be correct after every add, move, deliver, return and dispatch.

11. **Sort and filter (5 points).** **Sort by price** reorders the cards from most to least expensive (delivered ones included). The **filter** input, on every key press, shows only the cards whose recipient name or city contains the typed text, case-insensitive. Clearing it shows all cards again.

12. **Dispatch truck (10 points).** Each click draws a random truck capacity from **10 to 40 kg**. Going through the cards **from left to right** (hidden or not), each undelivered package is loaded if it still fits in the remaining capacity; packages that don't fit are skipped. Every loaded package is delivered exactly as with the Deliver button. The panel shows the dispatch number (`1/3`), the capacity and the loaded weight. After the **3rd** dispatch, the button is disabled and all packages still undelivered are **returned** (exactly as with Return).

**Points:** 5 + 5 + 10 + 5 + 5 + 5 + 5 + 10 + 5 + 5 + 5 + 10 = 80

---

## Test cases

**Validation** (start each one from a valid package: `ana petrova`, `SK-1234-AB`, `4`, Skopje, Standard)

| Change | Expected |
|---|---|
| no radio selected | error, nothing added |
| recipient `ana` / `ana petrova ivanova` / `ana p3trova` | error (not exactly two words of letters) |
| code `sk-1234-ab` / `SK1234AB` / `SK-123-AB` | error: format |
| code `BT-1234-AB` with Skopje selected | error: city mismatch (a different message) |
| weight `0` / `51` / `2.5` / `abc` | error |
| everything valid | card `Ana Petrova`, price 180, green; error paragraph cleared; all fields reset |
| same code `SK-1234-AB` again | error: duplicate |

**Price / style**

| Package | Price | Card |
|---|---|---|
| 4 kg, Standard | 180 | green |
| 4 kg, Express | 360 | green |
| 4 kg, Express, Fragile | 510 | green |
| 30 kg, Express, Fragile (BT, Bitola) | 1550 | red |
| 12 kg, Express, code `SK-7777-ZZ` | 0 | yellow, gold border |
| 9 kg, Standard (OH, Ohrid) | 280 | yellow |

**Moving** (cards A B C D E)

| Click | Result |
|---|---|
| ‹ on C | A C B D E |
| « on D | A D B C E |
| « on B | B A C D E (only 1 to the left → goes first) |
| » on B | A C D B E |
| » on D | A B C E D |
| ‹ on A, › on E | nothing |
| any button on a delivered card | disabled |

**Info panel** (four packages from the price table)

| State | Total | Avg weight | Per city |
|---|---|---|---|
| after adding: 4 kg Std SK (180), 30 kg BT (1550), 12 kg SK golden (0), 9 kg OH (280) | 2010 | 13.8 | Skopje: 2, Bitola: 1, Ohrid: 1 |
| Deliver the 9 kg OH | 1730 | 15.3 | Skopje: 2, Bitola: 1 |
| Return the 30 kg BT | 180 | 8.0 | Skopje: 2 |
| deliver or return everything | 0 | 0 | (empty) |

**Dispatch** (undelivered weights left to right: 4, 30, 12, 9)

| Capacity drawn | Loaded / delivered |
|---|---|
| 25 | 4, then 30 skipped, 12, then 9 → 25 kg, all but the 30 kg delivered |
| 10 | 4, 30 skipped, 12 skipped, then 9 doesn't fit (13 > 10) → only 4 kg |
| 40 | 4, 30 → 34 kg, 12 skipped, 9 skipped |

To test, temporarily hard-code the capacity (and **remove it afterwards**). After the 3rd dispatch: the button is disabled, and every remaining undelivered card is in the Returned list and gone from the page.

**Sort / filter** (the 4 cards from the picture, none delivered: Ana Petrova, Marko Ristov, Iva Nikolova, Petar Petrov)

| Action | Expected |
|---|---|
| Sort by price | 1550, 280, 180, 0 (delivered cards are sorted too) |
| filter `sko` | only the Skopje cards |
| filter `PETR` | the cards whose name contains "petr" (Ana Petrova, Petar Petrov) |
| clear the filter | all cards visible |

---

## Before you hand in

- Go through the spec sentence by sentence; each numbered part is points.
- After every action, check the info panel numbers against the cards by hand.
- No hard-coded test values left (capacity!), no red errors in the Console.
