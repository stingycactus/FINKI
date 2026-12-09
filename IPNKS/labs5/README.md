# IPNKS Lab 5 (Plotly), the real lab (2026-12-09)

Two tasks, same shape: one chart from **all** the data, one chart for the **selected item** from a dropdown that redraws on change. The Plotly CDN is given and the test data is given.

```html
<script src="https://cdn.plot.ly/plotly-3.3.0.min.js" charset="utf-8"></script>
```
**Plotly 3.3.0**: a plain string title is ignored, write `title: { text: "..." }` (same for axis titles).

---

## Task 1: Phone review scores

Create a web page that visualizes phone review scores.
- A **bar chart** showing the average rating per category (Camera, Battery, Display, Performance), calculated across all phones.
- A **line chart** showing the ratings of the selected phone across all categories.
- The user selects the phone with a **dropdown menu**. When the selection changes, the line chart updates automatically to show that phone.

Expected look: `phones_expected.png` (h1 "Phone review scores"; bar chart titled "Average rating per category (all phones)", axes Category / Average rating; a "Phone:" dropdown; line chart titled "Ratings of Nova X by category", axes Category / Rating).

![expected](phones_expected.png)

```js
const phones = [
  { model: "Nova X",  ratings: { Camera: 82, Battery: 74, Display: 90, Performance: 86 } },
  { model: "Orbit 5", ratings: { Camera: 68, Battery: 88, Display: 72, Performance: 70 } },
  { model: "Luma Pro", ratings: { Camera: 91, Battery: 79, Display: 94, Performance: 93 } }
];
```
Note: `ratings` is an **object** (keys are the categories), not an array. `Object.keys(...)` and `Object.values(...)` turn it into arrays.

## Task 2: Weekly training of several athletes

Create a web page that visualizes the weekly training of several athletes.
- A **scatter plot** showing the daily training time (in minutes) for the past week for **all** athletes.
- A **pie chart** showing the distribution of activities (running, cycling, swimming) for the **selected** athlete.
- The user selects the athlete with a **dropdown menu**. When the selection changes, the pie chart updates automatically.

Expected look: `athletes_expected.png` (h1 "Weekly training of several athletes"; chart titled "Daily training time in the past week", axes Day / Training time (min), one coloured line with dots per athlete and a legend; an "Athlete:" dropdown; pie titled "Training activities of Ana (past week)"). The screenshot shows lines with dots, which is `mode: 'lines+markers'`.

![expected](athletes_expected.png)

```js
const trainingData = [
  { athlete: "Ana", week: [
      { day: "Mon", minutes: 55, activity: "Running" },
      { day: "Tue", minutes: 65, activity: "Cycling" },
      { day: "Wed", minutes: 50, activity: "Running" },
      { day: "Thu", minutes: 45, activity: "Swimming" },
      { day: "Fri", minutes: 60, activity: "Running" },
      { day: "Sat", minutes: 70, activity: "Cycling" },
      { day: "Sun", minutes: 65, activity: "Running" } ] },
  { athlete: "Petar", week: [
      { day: "Mon", minutes: 25, activity: "Swimming" },
      { day: "Tue", minutes: 20, activity: "Cycling" },
      { day: "Wed", minutes: 15, activity: "Swimming" },
      { day: "Thu", minutes: 30, activity: "Cycling" },
      { day: "Fri", minutes: 35, activity: "Running" },
      { day: "Sat", minutes: 40, activity: "Cycling" },
      { day: "Sun", minutes: 30, activity: "Running" } ] },
  { athlete: "Elena", week: [
      { day: "Mon", minutes: 85, activity: "Cycling" },
      { day: "Tue", minutes: 90, activity: "Running" },
      { day: "Wed", minutes: 95, activity: "Running" },
      { day: "Thu", minutes: 85, activity: "Cycling" },
      { day: "Fri", minutes: 80, activity: "Running" },
      { day: "Sat", minutes: 100, activity: "Running" },
      { day: "Sun", minutes: 95, activity: "Running" } ] }
];
```

---

## How it maps to the lecture (Visualizations.pdf)

| Lab part | Closest slide |
|---|---|
| Dropdown + redraw on change | Example 3 (slide 21): `onchange`, read `.value` |
| One trace per item (one line per athlete) | Example 1 (slides 12-13): loop or `map` over the array |
| Pie from labels and values | Slide 6 and Example 2 (slide 17) |
| Line chart | Slide 5 (`scatter` + `mode`) |
| Bar chart | Slide 4 |

## Notes for checking a solution
- Task 1 averages (all 3 phones): Camera 80.33, Battery 80.33, Display 85.33, Performance 83. The screenshot bars match (Display is the tallest).
- Task 1 for "Nova X" the line is 82, 74, 90, 86.
- Task 2 for "Ana": Running 4 days (57.1%), Cycling 2 days (28.6%), Swimming 1 day (14.3%). **The screenshot's pie counts days**, not minutes: that is, one slice per day using `activity`, not summed minutes. Summed minutes for Ana would give a different split (Running 230, Cycling 135, Swimming 45).
