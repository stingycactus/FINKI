# IPNKS Lab 4

| Task | File |
|---|---|
| 1. Repair service | `1.html` |
| 2. Restaurant inspection | `2.html` |

---

## Task 1: Repair service

Create a web page for registering repairs in a device repair service. At the top of the web page, the user inputs data about the repair including the client's name and surname, device, repair code, number of working hours, and selects the urgency of the repair (regular, urgent) from a dropdown menu. Below the form, there are two tables: one table to which regular repairs are added, and another table to which urgent repairs are added.

- When the Add button is clicked, if all fields are filled, a new repair is added to the corresponding table according to the urgency, and the input fields are not reset **(15 points)**.
- If not all fields are filled, an error message is displayed **(5 points)**.
- Before adding the new repair, it must be checked whether a repair with that code already exists in either of the two tables. If a repair with that code has already been added, an error message must be displayed and the repair must not be added **(10 points)**.
- The repair code must be validated: it should be exactly 8 characters long, the first six characters should be digits, and the last two should be uppercase Latin letters; otherwise, an error message is displayed and the repair is not added **(15 points)**.
- The number of working hours should be an integer greater than 0; otherwise, an error message is displayed and the repair is not added **(5 points)**.
- For each repair, the client's name and surname, device, code, number of hours, price and a Repaired button are displayed. The price is calculated as follows: `300 + hours*500`, and if the repair is urgent, another 400 is added **(5 points)**.
- When the Repaired button is clicked, the row is colored green and the button is removed from the row **(10 points)**.
- In a field above the tables, there is a counter that shows the total price of the repairs from both tables that have not been finished yet **(5 points)**.
- Attached is the appearance of the page **(10 points)**.

The entire code must be written in a single .html file, named `ime_prezime_indeks.html`.

![Repair service page](repair_service.png)

### Test cases

| Input | Expected |
|---|---|
| Any field empty, click Add | error message, nothing added |
| `Ana`, `Laptop`, `123456AB`, `2`, regular | row in Regular, price `1300`, total `1300`, fields keep their values |
| `Bo`, `Phone`, `654321CD`, `1`, urgent | row in Urgent, price `1200`, total `2500` |
| code `123456AB` again, urgent | error (code exists in the other table), not added |
| code `12345ABC` / `123456ab` / `123456ABC` | error (invalid code) |
| hours `0` / `-2` / `2.5` / `abc` | error (invalid hours), total unchanged |
| Repaired on the 1300 row | row green, button gone, total `1200` |
| add another repair after that | the green row stays green and keeps no button |

---

## Task 2: Restaurant inspection

Create a web page for restaurant inspection. At the top of the web page, the user inputs data about the restaurant including the restaurant name, the owner's name and surname, city, and selects the size of the restaurant (small, large) from a dropdown menu. Below the form, all previously registered restaurants are displayed as cards.

- When the Add restaurant button is clicked, if all fields are filled, a card with the newly registered restaurant is added, and the input fields are not reset **(15 points)**.
- If not all fields are filled, an error message is displayed **(5 points)**.
- Before adding a new restaurant, it must be checked whether the restaurant name is available (nobody has used it so far) and whether it is in the correct format, i.e. it must not contain numbers, # or @ **(15 points)**. If the conditions are met, the restaurant is registered and added; otherwise, an error message is displayed and the restaurant is not added.
- Once at least 3 restaurants are registered, the inspection can start. When the Start inspection button is clicked, the form and the Start inspection button are hidden, and for each restaurant the number of violations, an integer from 0 to 10, is randomly generated and displayed **(10 points)**.
- Cards of restaurants with 3 or fewer violations are colored green, 4 to 7 violations yellow, and 8 to 10 violations red **(10 points)**.
- At this point, all cards are given -1 and Close buttons. When the -1 button is clicked, the number of violations of that restaurant decreases by 1, down to a minimum of 0, and the fine and the color of the card are updated accordingly **(5 points)**.
- If the Close button on a given card is clicked, the card is removed from the screen, and the total fine is reduced by the fine of that restaurant **(5 points)**.
- After the inspection starts, there is a counter above the cards that shows the fine of all restaurants together. The fine of a single restaurant is `violations*500`, and if the restaurant is large, another 2000 is added **(5 points)**.
- Attached is the appearance of the page before and after the inspection starts **(10 points)**.

The entire code must be written in a single .html file, named `ime_prezime_indeks.html`.

![Restaurant inspection page, before the inspection](restaurant_inspection.png)

### Test cases

| Input | Expected |
|---|---|
| Any field empty, click Add restaurant | error message, nothing added |
| `Stara Kula`, `Petar Petrovski`, `Bitola`, large | card added, fields keep their values |
| `Stara Kula` again | error (name taken), not added |
| `Pizza1` / `Bar#` / `Cafe@` | error (invalid name) |
| Start inspection with only 2 restaurants | nothing happens |
| Start inspection with 3+ restaurants | form and button hidden; each card shows violations 0-10 and its fine; total fine shown above the cards |
| a card with 3 / 4 / 7 / 8 violations | green / yellow / yellow / red |
| large restaurant with 2 violations | fine `3000`; small with 2 violations: `1000` |
| -1 on a card with 4 violations | 3 violations, card turns green, fine and total drop by 500 |
| -1 on a card with 0 violations | stays 0, fine and total unchanged |
| Close on a card | card disappears, total drops by that card's fine |
