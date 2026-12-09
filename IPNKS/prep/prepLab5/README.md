# IPNKS prep: Lab 5 (Plotly, 30-minute version)

**The lab (almost certainly):** you get an array of objects. Draw charts from it (bar, line, pie, scatter or bubble), and add filters (buttons or a `<select>`) that redraw the chart. Maybe a form adds new data.

**Based on:** `Visualizations.pdf` (Plotly) and `IP_AV5-1.pdf` (forms and DOM, which you already know). The file `plotly_crash.html` next to this README is the finished page for sections 1-6. Open it for reference.

**Format:** each section has a **Solved example** (read it, 1 min) and then a **Twist** (you do it, 2-3 min). Every twist reuses the same `workouts` data. Work in `practice.html`.

**Workflow:** open the file in the browser with F12 and the Console open. Save and refresh after every change. Hover a chart to see the values.

```js
const workouts = [
  { week: "W1", type: "Running", minutes: 120, calories: 900 },
  { week: "W2", type: "Cycling", minutes: 90,  calories: 600 },
  { week: "W3", type: "Running", minutes: 150, calories: 1100 },
  { week: "W4", type: "Cycling", minutes: 200, calories: 1300 },
  { week: "W5", type: "Running", minutes: 60,  calories: 450 },
];
```

---

## 1. Skeleton + bar chart

- `<script src="https://cdn.plot.ly/plotly-latest.min.js">` in `<head>` gives you the global `Plotly`. (That URL is frozen at v1.58.5, which is fine.)
- You need an **empty `<div id="...">`**.
- `Plotly.newPlot(divId, data, layout)`. `data` is an **array of traces**. Even one trace needs the `[ ]`, or you get an empty chart with no error.
- **Titles:** write `title: { text: "..." }`. A plain string works on old Plotly but is ignored on 3+.

**Solved example:**
```html
<div id="bar"></div>
<script>
  Plotly.newPlot("bar", [{
    x: workouts.map(w => w.week),      // map = pull one field out of every object
    y: workouts.map(w => w.minutes),
    type: "bar",
    name: "Minutes"                    // legend label
  }], {
    title: { text: "Minutes per week" },
    xaxis: { title: { text: "Week" } },
    yaxis: { title: { text: "Minutes" } }
  });
</script>
```

**Twist:** make a second chart in `<div id="hbar">`: a **horizontal** bar of **calories** per week. Hints: `orientation: "h"`, and **swap** x and y (numbers go on x, labels on y). Break it on purpose: delete the `[ ]` around the trace and see the blank chart.

## 2. Line and scatter (lines are `scatter`)

- There is no `type: "line"`. Use `type: "scatter"` and a `mode`: `"lines"`, `"lines+markers"` or `"markers"`.
- A second series is just a second object in the `data` array. Give each a `name`.

**Solved example:**
```js
Plotly.newPlot("line", [
  { x: weeks, y: mins, type: "scatter", mode: "lines+markers", name: "Minutes" },
  { x: weeks, y: cals, type: "scatter", mode: "lines+markers", name: "Calories" }
], { title: { text: "Minutes and calories" } });
```
(`weeks`, `mins` and `cals` are the `map` results from section 1.)

**Twist:** make calories **dots only** (no line), and give minutes a dashed line with `line: { dash: "dash" }`.

## 3. Pie + `reduce`

- Pie uses **`labels` and `values`**, not x and y. With x/y you get an empty chart.
- `reduce` turns the array into totals per category.

**Solved example:**
```js
const totals = workouts.reduce((acc, w) => {
  acc[w.type] = (acc[w.type] || 0) + w.minutes;   // start at 0, add
  return acc;
}, {});                                            // {} = starting value
// totals = { Running: 330, Cycling: 290 }
Plotly.newPlot("pie", [{
  labels: Object.keys(totals),
  values: Object.values(totals),
  type: "pie"
}], { title: { text: "Minutes by type" } });
```

**Twist:** make the pie show **calories** per type, as a **donut** (`hole: 0.4`). Expected totals: Running 2450, Cycling 1900.

## 4. Bubble chart (scatter with sizes)

- A bubble is `mode: "markers"` plus `marker: { size: [array] }`. The array has the same length as x. Use `text: [...]` for hover labels.
- Size values are in pixels. Divide big numbers, or the bubbles cover the chart.

**Solved example:**
```js
Plotly.newPlot("bubble", [{
  x: mins, y: cals, text: weeks,
  mode: "markers", type: "scatter",
  marker: { size: mins.map(m => m / 3) }
}], { title: { text: "Minutes vs calories" } });
```

**Twist:** make the **size depend on calories** (`c / 20`), and colour the bubbles by type: `color: workouts.map(w => w.type === "Running" ? "red" : "blue")` inside `marker`.

## 5. Buttons that filter and redraw

- Put the drawing code in a function that takes the filter. Buttons call it. **`newPlot` again** redraws the chart.
- Pattern: `filter` the array, then `map` the result.

**Solved example:**
```html
<button onclick="draw('all')">All</button>
<button onclick="draw('Running')">Running</button>
<button onclick="draw('Cycling')">Cycling</button>
<script>
  function draw(type) {
    const rows = type === "all" ? workouts : workouts.filter(w => w.type === type);
    Plotly.newPlot("bar", [{
      x: rows.map(w => w.week), y: rows.map(w => w.minutes), type: "bar"
    }], { title: { text: "Minutes: " + type } });
  }
  draw("all");     // first draw on load
</script>
```

**Twist:** add a button **"Over 100 min"** that shows only workouts with `minutes > 100`. A different kind of filter can't go through `type`, so give `draw` a function instead: `draw(w => w.minutes > 100)` and use `workouts.filter(f)`.

## 6. `<select>` dropdown (build the options from data)

- `onchange="draw(this.value)"` passes the chosen option's value.
- Don't hardcode options. Build them from the data: `[...new Set(workouts.map(w => w.type))]` gives the unique types.

**Solved example:**
```html
<select id="sel" onchange="draw(this.value)"></select>
<script>
  const sel = document.getElementById("sel");
  sel.innerHTML = '<option value="all">All</option>' +
    [...new Set(workouts.map(w => w.type))]
      .map(t => `<option value="${t}">${t}</option>`).join("");
</script>
```

**Twist:** add a **second select** for the week (all weeks plus W1 to W5), so both selects filter at once. Hint: `draw()` reads both `.value`s itself instead of getting an argument.

## 7. Form that adds data, then redraws

- Same as the midterm DOM. Read inputs, **validate**, `push` into the array, call `draw()` again.
- Input values are **strings**. Use `Number(...)` or the chart axis turns into text.

**Solved example:**
```html
<input id="w" placeholder="Week"> <input id="t" placeholder="Type">
<input id="m" type="number" placeholder="Minutes"> <input id="c" type="number" placeholder="Calories">
<button onclick="add()">Add</button>
<script>
  function add() {
    const week = document.getElementById("w").value.trim();
    const type = document.getElementById("t").value.trim();
    const minutes = Number(document.getElementById("m").value);
    const calories = Number(document.getElementById("c").value);
    if (!week || !type || minutes <= 0 || calories <= 0) { alert("Invalid input"); return; }
    workouts.push({ week, type, minutes, calories });
    draw("all");
  }
</script>
```

**Twist:** after adding, the type must also show up in the select (rebuild the options), and the select keeps the current filter after redraw.

## 8. Layout extras (one line each)

| Want | Write |
|---|---|
| Stacked bars | `layout: { barmode: "stack" }` (default `"group"`) |
| Cut-off long y labels | `yaxis: { automargin: true }` |
| Axis titles | `xaxis: { title: { text: "..." } }` |
| Chart height | `layout: { height: 400 }` |
| Bar colour | `marker: { color: "orange" }` |
| Numbers on bars | `text: values, textposition: "auto"` |
| Nested data (array inside objects) | `data.flatMap(p => p.items)` flattens it; use `reduce` per outer object |

**Twist:** make a **stacked** bar per week with two traces: one for Running minutes and one for Cycling minutes. Hint: per week, `filter` by type to get each trace's y values, and use `0` where the type is missing. (Each trace is the same `x: weeks` with a different `y`.)

---

# 2. Mini lab (no solution)

Build **one page** with these rules. Use `workouts` plus your own array if you want.

1. A **bar** chart of minutes per week and a **pie** of calories per type.
2. A `<select>` built from the data (types plus "All"). It filters **both** charts.
3. Buttons **"Over 100 min"** and **"Reset"**.
4. A form adds a workout, validates it (non-empty, numbers above 0), and redraws.
5. A **bubble** chart of minutes vs calories, with size by calories.

**Build order:** data array, then `draw(filter)` with one chart, then the other charts inside `draw`, then select and buttons, then the form. Test after each step.

**Test checklist:** All shows 5 bars. Running shows W1, W3 and W5. Add `W6, Cycling, 100, 700`, and Cycling should now show 3 bars. Empty input shows the alert.

**Common mistakes:**
| Symptom | Cause |
|---|---|
| Empty chart, no error | `data` not in `[ ]`, or pie given x/y instead of labels/values |
| `No DOM element with id` | Wrong id or the div is missing |
| Chart title missing | String title on a newer Plotly: use `title: { text }` |
| Line chart shows bars or odd mode | Wrote `type: "line"`, use `scatter` + `mode` |
| Filter does nothing | You filtered but passed the original array to `map` |
| New data shows as text on axis | Forgot `Number()` on the input value |

Sources: Visualizations.pdf, IP_AV5-1.pdf.
