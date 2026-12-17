# IPNKS prep: Lab 6 (animations), 20-minute drill

Based on `Animations.pdf` (anime.js v4). For each pattern: an example to write out once, then an exercise to solve without looking. Answers are at the bottom. All of these are unrun, so tell me if one fails.

**Time plan (20 min):** P1 to P3 together 2 min, P4 to P7 about 3 min each, answers 3 min.

## Setup (one page for everything)

```html
<!DOCTYPE html>
<html>
<head>
  <script src="https://cdn.jsdelivr.net/npm/animejs@4.2.2/dist/bundles/anime.umd.min.js"></script>
  <style>
    .box { width: 60px; height: 60px; background: red; position: absolute; }
    .container { position: relative; }
    .card { width: 150px; height: 180px; }
  </style>
</head>
<body>
  <div class="box"></div>
  <div id="container" class="container"></div>
  <script>
    // your code here (script is AFTER the elements)
  </script>
</body>
</html>
```

`x`/`y` = translate in px, relative to where the element starts. Also `scale`, `rotate: '360deg'`, `backgroundColor`, `borderRadius`, `width`/`height`, `duration` in ms.

---

## P1. Move (`x`, `duration`)

Example:
```js
anime.animate('.box', { x: 300, duration: 500 });
```
**Exercise 1:** move the box down 200px in 1 second.

## P2. Several properties, from to

Example:
```js
anime.animate('.box', { scale: [1, 1.5], backgroundColor: ['red', 'blue'], duration: 800 });
```
A single value starts from the element's current value (CSS). An array `[from, to]` forces the start.

**Exercise 2:** rotate the box a full turn while it changes from green to orange, in 2 seconds.

## P3. Many elements with one selector

Example:
```js
anime.animate('.circle', { x: 300, scale: 1.5, duration: 5000 });
```
**Exercise 3:** three `.dot` elements all move right 400px and shrink to half size.

## P4. Keyframes (one element, several steps)

Example:
```js
anime.animate('.red-circle', {
  keyframes: [
    { x: 500, duration: 1000 },
    { y: 300, duration: 1000 },
    { x: 0, y: 0, duration: 1000 },
  ],
  loop: true,
});
```
**Exercise 4:** the box moves right 200px, then up 100px (`y: -100`), then back to the start. Once, with no loop.

## P5. Timeline (several elements in order)

Example:
```js
anime.createTimeline({ loop: true })
  .add('.red-circle',    { x: 300, duration: 1000 })
  .add('.green-circle',  { y: 300, duration: 1000 }, '-=500')
  .add('.orange-circle', { x: 300, y: 300, duration: 1000 });
```
`'-=500'` means 500ms before the current end of the timeline. No offset means it starts after the previous one ends.

**Exercise 5:** `.a` moves right 300px, then `.b` moves right 300px and starts 400ms before `.a` ends, then `.c` rotates 360deg. All take 1s.

## P6. Build elements in JS, then animate each

Example:
```js
const colors = ['green', 'orange', 'blue'];
colors.forEach((color, idx) => {
  const card = document.createElement('div');
  card.style.backgroundColor = color;
  card.style.position = 'absolute';
  card.style.left = `${idx * 10}px`;
  card.classList.add('card', `${color}-card`);
  document.getElementById('container').appendChild(card);
});
const timeline = anime.createTimeline();
colors.forEach((color, idx) => {
  timeline.add(`.${color}-card`, { x: 180 * idx }, '-=300');
});
```
Every card needs a unique class so the timeline can target it.

**Exercise 6:** create 5 squares from a color array, each stacked 20px lower than the last. Then move them one after another to the right, each 100px further than the previous one.

## P7. setInterval and clearInterval

Example:
```js
const box = document.querySelector('.box');
let position = 0;
const interval = setInterval(() => {
  position += 2;
  box.style.transform = `translateX(${position}px)`;
  if (position >= 300) clearInterval(interval);
}, 20);
```
**Exercise 7:** with `setInterval` only, move the box 4px down every 10ms and stop at 200px.

---

## Know these, no exercise

- `setTimeout(fn, 3000)` runs once after a delay.
- Start a Start button: `document.getElementById('start').addEventListener('click', () => { ... });`
- CSS: `transition: all 0.5s ease;` and `@keyframes` with `animation: name 1.5s infinite;`
- Extras, not in the slides: `alternate: true`, `ease: 'inOutQuad'`, `delay: 500`, `onComplete`, `anime.stagger(200)`.

## Slide bugs to avoid

- `getElementsById` does not exist, write `getElementById`.
- In slide Example 1 the `setInterval` line is not commented out, so it errors every 10ms.
- The timeline comment says "blue circles" but that step is `.orange-circle`.
- The `setInterval` example uses `#circle` (id) and the anime one uses `.circle` (class). Keep selectors consistent with your HTML.

---

## Answers (try first)

1. `anime.animate('.box', { y: 200, duration: 1000 });`
2. `anime.animate('.box', { rotate: '360deg', backgroundColor: ['green', 'orange'], duration: 2000 });`
3. `anime.animate('.dot', { x: 400, scale: 0.5, duration: 1000 });`
4. ```js
   anime.animate('.box', {
     keyframes: [
       { x: 200, duration: 1000 },
       { y: -100, duration: 1000 },
       { x: 0, y: 0, duration: 1000 },
     ],
   });
   ```
5. ```js
   anime.createTimeline()
     .add('.a', { x: 300, duration: 1000 })
     .add('.b', { x: 300, duration: 1000 }, '-=400')
     .add('.c', { rotate: '360deg', duration: 1000 });
   ```
6. ```js
   const colors = ['red', 'blue', 'green', 'orange', 'purple'];
   colors.forEach((color, idx) => {
     const sq = document.createElement('div');
     sq.style.backgroundColor = color;
     sq.style.position = 'absolute';
     sq.style.width = '60px';
     sq.style.height = '60px';
     sq.style.top = `${idx * 20}px`;
     sq.classList.add('sq', `${color}-sq`);
     document.getElementById('container').appendChild(sq);
   });
   const timeline = anime.createTimeline();
   colors.forEach((color, idx) => {
     timeline.add(`.${color}-sq`, { x: 100 * (idx + 1) }, '-=300');
   });
   ```
7. ```js
   let p = 0;
   const id = setInterval(() => {
     p += 4;
     box.style.transform = `translateY(${p}px)`;
     if (p >= 200) clearInterval(id);
   }, 10);
   ```
