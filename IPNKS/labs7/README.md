# IPNKS Lab 7 (Plotly + fetch), the real lab (2026-12-23)

One task. The charts are made with Plotly, and the data is loaded with `fetch`. The CDN link is given in the lab:

```html
<script src="https://cdn.plot.ly/plotly-3.3.0.min.js" charset="utf-8"></script>
```

API URL: `https://api.openligadb.de/getbltable/bl1/2023`

---

## Task 1: Bundesliga 2023/24 final table on two charts

Create a web page that shows the final table of the German football league (Bundesliga) for the 2023/24 season on two charts. The team data is not written in the code: it is loaded from the public OpenLigaDB API with the `fetch` function, from the URL given above. When the page loads, the data is loaded and both charts are shown.

- The first chart is a bar chart that shows the points won (`points`) by each team in the response.
- The second chart is a bar chart that shows, for each team, the goals scored (`goals`) and the goals conceded (`opponentGoals`) as two bars next to each other. Its legend shows the names "Goals scored" and "Goals conceded".
- The x-axis of both charts shows the short names of the teams (`shortName`).
- Each chart has a title, and the axes have titles.

Sample response (shortened):

```json
[
  {
    "teamName": "Bayer 04 Leverkusen",
    "shortName": "Leverkusen",
    "points": 90,
    "opponentGoals": 24,
    "goals": 89,
    "matches": 34,
    "won": 28,
    "lost": 0,
    "draw": 6,
    ...
  },
  {
    "teamName": "VfB Stuttgart",
    "shortName": "Stuttgart",
    "points": 73,
    "opponentGoals": 39,
    "goals": 78,
    "matches": 34,
    ...
  },
  ...
]
```

Expected result (screenshot):

![Task 1 expected result](1.png)
