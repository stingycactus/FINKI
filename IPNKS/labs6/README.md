# IPNKS Lab 6 (animations), the real lab (2026-12-16)

Two tasks. Both use anime.js v4 for the animations. The CDN link is given in the lab:

```html
<script src="https://cdn.jsdelivr.net/npm/animejs@4.2.2/dist/bundles/anime.umd.min.js"></script>
```

(The lab text is given in Macedonian and English. The English version is below.)

---

## Task 1: Direction input and blue circle

Create a web page that initially has one input field and a blue circle. The user types a direction into the field and confirms it with the Enter key.

- If `up` is entered, the circle moves 50px up. Accordingly, `down` moves it 50px down, `left` 50px to the left and `right` 50px to the right.
- If anything other than `up`, `down`, `left` or `right` is entered, an `alert` error message should be shown.
- After each entry, the field should be cleared.
- When hovering over the circle, it turns into a square, and when the mouse leaves, it turns back into a circle.
- There should be no additional buttons on the page.
- Make the animations with the anime.js library.

![Task 1 demo](1.gif)

## Task 2: Green square in a frame with a Jump button

Create a web page that contains a green square inside a frame and a `Jump` button.

- When hovering over the square, it rotates by 45 degrees and changes its color to orange.
- When the mouse leaves the square, it turns back upright and gets back the color it had before the hover.
- On click of the `Jump` button, the square moves to a random position inside the frame, without going outside of it, and changes its color to a random color.
- Make the animations with the anime.js library.

![Task 2 demo](2.gif)

---

## Which patterns each task uses (from `prepLab6/README.md`)

| Part of the task | Pattern |
|---|---|
| Move 50px up, down, left, right | P1 (`x` / `y`). For repeated moves, see the note below |
| Circle to square and back on hover | P2 (`borderRadius`), plus `mouseenter` / `mouseleave` events |
| Enter key | `keydown` or `keyup` event, check `event.key === 'Enter'` |
| Rotate 45deg and change color on hover | P2 (`rotate`, `backgroundColor`) |
| Back to the original color | read it first with `getComputedStyle`, or just animate back to the known value |
| Jump to a random position inside the frame | `Math.random()`, frame size minus square size, then P1 |
| Random color | build a color string from random numbers, for example `rgb(r, g, b)` |
| Jump button click | `addEventListener('click', ...)` (pattern 10) |

## Notes

- **Relative moves:** `x` and `y` are measured from where the element started, so a second `x: 50` doesn't move it 50px further. To move 50px from where it is now, use a relative value like `x: '+=50'`, or keep the current position in a variable and animate to the new total. I haven't tested `'+=50'` in a browser.
- **Hover:** use `mouseenter` and `mouseleave`, not `mouseover`, so child elements don't retrigger it.
- **Clear the field:** `input.value = ''` after each Enter.
- **Frame:** the random position should be between `0` and `frameWidth - squareWidth` (and the same for height).
