# SDKI prep: Lab 5 (AJAX + jQuery UI Sortable / Tooltip / Tabs)

**Guess, not confirmed:** the lab follows the latest auds, so it should mix **book_app** (AJAX, JSONP, details panel, delegated clicks) and **aud 9** (Sortable, Tooltip, Tabs, dialog on drop, jQuery hover). Aud 7/8 stuff (dialog, autocomplete, progressbar, datepicker) can come back as the twist, so it is reused here.

**How this works:** each section shows an example snippet. You copy the idea into `index.html` and do the **Twist** yourself. Don't peek at later sections. Every exercise extends the same page, so the last one is basically a lab.

**Practice project:** a bookshelf. Add a book by ISBN (AJAX), see its details, drag it between "To read" and "Already read", rate it in a dialog, hover for a tooltip, and tabs around it. `index.html` is the starter with all the HTML already there. Only the script is empty.

**Workflow:** open `index.html` in WebStorm/Chrome, F12 then Console, refresh after every change. Errors show up in red.

**Modern:** a "Modern:" line says what's newer. The aud way is fine for the lab, so pick one style and stay consistent.

---

## 1. `$(document).ready` and the libraries (aud 9 "Implementation (2)")

- jQuery goes first, jQuery UI second, the UI theme CSS in `<head>`. Wrong order gives `$ is not defined` or `.sortable is not a function`.
- All your code goes inside `$(document).ready(function () { ... })`.
- **Modern:** `$(function () { ... })` does the same, shorter. Plain JS has `DOMContentLoaded` or `<script defer>`.

```js
$(document).ready(function () {
    console.log("jQuery " + $.fn.jquery + ", UI " + $.ui.version);
});
```

**Twist:** run it, check the console shows the versions. Then delete the jQuery UI `<script>` line and see which error appears. Put it back.

## 2. AJAX with `$.ajax` (book_app)

- `$.ajax({ url, dataType, success })`. `success` gets the parsed response.
- book_app uses `dataType: "jsonp"` because OpenLibrary didn't allow cross-origin requests that way. The response is wrapped in a function call. For JSONP you don't write the callback yourself, jQuery handles it.
- The data is keyed by ISBN: `data["ISBN:" + isbn]`.
- Add `error: function () {...}` or you get silence when the ISBN is wrong. Check what is missing before reading nested fields (`publishers` may not exist).
- **Modern:** `fetch(url).then(r => r.json()).then(data => ...)`, or `$.getJSON(url, function (data) {...})`. With fetch the API must allow CORS, so JSONP is not needed.

```js
$("#add").click(function () {
    var isbn = $("#isbn").val();
    $.ajax({
        url: "https://openlibrary.org/api/books?bibkeys=ISBN:" + isbn + "&jscmd=details&callback=mycallback",
        dataType: "jsonp",
        success: function (data) {
            var book = data["ISBN:" + isbn];
            $("<li isbn='" + isbn + "'>" + book.details.title + "</li>").appendTo("#toread");
        },
        error: function () { alert("Could not load " + isbn); }
    });
});
```

Test with ISBN `0451526538`. **Twist:** also store the publisher (`book.details.publishers[0]`) as a `publishers` attribute, and show an alert with the text `No such book` if `data["ISBN:" + isbn]` is `undefined` (a wrong ISBN gives an empty object, not an error).

If you are offline or the API is down, use a fake response: `var data = {"ISBN:1": {details: {title: "Test", publishers: ["Pub"]}}};` and call `success`-style code with it.

## 3. Delegated clicks, `.attr`, `.hide` / `.show` (book_app)

- A plain `$("#toread li").click(...)` does **nothing** for `<li>` added later. Use delegation: `$(document).on("click", "#toread li", function () {...})`.
- `$(this)` is the clicked element, `.attr("name")` reads an attribute, `.html()` / `.text()` set content.
- `.hide()` at start, `.show()` when there is something to show.
- **Modern:** keep data in `data-*` attributes and read it with `.data("isbn")`. Use `.text()` instead of `.html()` for plain text.

```js
$("#details").hide();
$(document).on("click", "#toread li, #read li", function () {
    $("#title").text($(this).text());
    $("#isbn_book").text($(this).attr("isbn"));
    $("#publ").text($(this).attr("publishers"));
    $("#details").show();
});
```

**Twist:** highlight the clicked book (`.addClass("ui-state-highlight")`) and remove the highlight from the others (`$("li").removeClass(...)`). Only one book is highlighted at a time.

## 4. Dialog (aud 7/8 recap, aud 9 "Implementation (4), (7)")

- The HTML `<div id="rating-form" title="Rate the book">` is the dialog. Its `title` is the dialog title.
- `autoOpen: false` keeps it hidden until `.dialog("open")`. `modal: true` blocks the page behind it. `buttons: { Name: function () {...} }` makes the buttons.
- Inside a button, `this` is the dialog div, so `$(this).dialog("close")` closes it.
- `dialogClass: "no-close"` plus the CSS in the starter hides the X button, so the user must press a button.
- Clear the input in the `close` callback so it is empty next time.

```js
var $rating = $("#rating");
$("#rating-form").dialog({
    autoOpen: false,
    modal: true,
    dialogClass: "no-close",
    buttons: {
        Save: function () {
            var r = $.trim($rating.val());
            if (r === "") { alert("Rating is required"); return; }
            console.log("rating:", r);
            $(this).dialog("close");
        }
    },
    close: function () { $rating.val(""); }
});
$("#add").click(function () { $("#rating-form").dialog("open"); }); // temporary, just to see it
```

**Twist:** only accept 1 to 5 (`$.isNumeric` plus a range check). Leave the temporary open line for now and remove it in section 5.

## 5. Sortable lists and `receive` (aud 9 "Sortable")

- `$("#a, #b").sortable({ connectWith: ".list" })` lets items move inside a list and between connected lists. Add `class="list"` or use the other list's id.
- One-way: only the source list gets `connectWith`. Then items go `#toread` to `#read` but not back. (aud 9: `#list1` has `connectWith: "#list2"`, `#list2` has none.)
- `receive: function (event, ui)` runs on the **target** list when an item arrives. `ui.item` is the dragged `<li>` and `ui.sender` is the list it left.
- `.disableSelection()` stops text being selected while dragging.
- Trap: the dropped item must be remembered in a variable. The dialog button runs later, so `ui` is gone by then.

```js
var $moved;
$("#toread").sortable({ connectWith: "#read" }).disableSelection();
$("#read").sortable({
    receive: function (event, ui) {
        $moved = $(ui.item);
        $("#rating-form").dialog("open");
    }
}).disableSelection();
```

Now change the `Save` button from section 4: `$moved.attr("title", r);` (the rating becomes the book's title attribute, used in section 6). Delete the temporary `$("#add").click(... open)` line.

**Twist:** `Cancel` button. If the user cancels, send the book back: `$("#toread").append($moved);`. Also print `ui.sender.attr("id")` in the console on every drop.

## 6. Tooltip (aud 9 "Tooltip")

- `$(document).tooltip()` shows the `title` attribute of every element as a jQuery UI tooltip. It also works for elements added later.
- `items: "#read li"` limits it, and `content: function () {...}` builds custom HTML. In `content`, `this` is the hovered element.
- `position: { my: "left+15 center", at: "right center" }` moves it. `track: true` follows the mouse.

```js
$(document).tooltip({
    items: "#read li",
    content: function () {
        return "Rating: <b>" + $(this).attr("title") + "</b>";
    }
});
```

**Twist:** show the book title and the rating in the tooltip (`$(this).text()`), and show the tooltip to the right of the item.

## 7. Tabs (aud 9 "Tabs")

- `$("#tabs").tabs()`. Each `<a href="#tab-2">` points to the id of its panel.
- `active: 0` is the open tab (index from 0). `beforeActivate` and `activate` give `ui.newTab`, `ui.newPanel`, `ui.oldTab`, `ui.oldPanel`.
- `ui.newTab.index()` is the number of the tab that is about to open.

```js
$("#tabs").tabs({
    beforeActivate: function (event, ui) {
        if (ui.newTab.index() === 1) {
            $("#tab-2").text("Read: " + $("#read li").length + ", to read: " + $("#toread li").length);
        }
    }
});
```

**Twist:** `event: "mouseover"` instead of click, and the Stats tab also lists the titles of the read books (`$("#read li").each(function () {...})`).

## 8. jQuery hover cursor, striping (aud 9 "Task 1")

- The aud task says "pointer cursor with jQuery, not CSS". **CSS way (use it if the task doesn't forbid it):** `li { cursor: pointer; }` and `li:nth-child(odd) { background: lightgray; }`.
- The jQuery way is `.hover(inFn, outFn)` and `.css("cursor", "pointer")`.
- Trap: `.hover` on `$("li")` only binds the `<li>` that exist **right now**. A book added later needs its own call, so wrap it in a function like aud 9's `liMouseOver($items)` and call it on each new `<li>`.

```js
function liMouseOver($items) {
    $items.hover(function () { $(this).css("cursor", "pointer"); },
                 function () { $(this).css("cursor", "auto"); });
}
// in the ajax success:
var $li = $("<li>...</li>").appendTo("#toread");
liMouseOver($li);
```

**Twist:** also change the background on hover (`.css("background", ...)`), and then reproduce the same with plain CSS `li:hover`.

## 9. The lab-style assembly (your "final")

Build this on one page without looking at the snippets. Check each item as you go:

1. ISBN input and **Add** put the book (title from the API) into **To read**. Empty input shows an alert and adds nothing.
2. Clicking any book fills the details panel (title, ISBN, publisher). The panel is hidden at start.
3. Dragging a book from **To read** to **Already read** opens a modal dialog without an X. **Save** needs a rating from 1 to 5. **Cancel** returns the book.
4. Books in **Already read** show a tooltip with the rating.
5. A tab **Stats** shows the number of books in each list each time you open it.
6. A progress bar (aud 7/8) under the lists fills as `read / total`. It's the usual twist.

## Test checklist

| Action | Expected |
|---|---|
| Add `0451526538` | The title appears in To read |
| Add a wrong ISBN | Alert, nothing added |
| Click a book | Details show, the book is highlighted |
| Drag to Already read | Dialog opens, no X |
| Save with `7` | Rejected |
| Save with `4` | Closes, tooltip over the book says Rating: 4 |
| Cancel | Book goes back to To read |
| Open the Stats tab | Counts are correct after a drop |

## Common mistakes

- `$(...).sortable is not a function`: jQuery UI isn't loaded, or is loaded before jQuery.
- Click on a new `<li>` does nothing: you used `.click` instead of `$(document).on("click", selector, fn)`.
- Dialog opens, but `$moved` is `undefined`: you set it in the button instead of in `receive`.
- Tooltip shows the browser's yellow box, not the jQuery UI one: you forgot `$(document).tooltip()`.
- Tab content never changes: `ui.newTab.index()` counts from 0, so Stats is `1`.
- Nothing happens on Add and no error: AJAX failed silently. Add `error:` and look at the Network tab.

Sources: aud 9 (Sortable, Tooltip, Tabs, Task 1 and Zadaca1/1.2), `book_app.html`.
