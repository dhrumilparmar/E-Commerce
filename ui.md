# Design System & Anti-Slop Specification (`design.md`)

## 1. Executive Summary: Eliminating "UI Slop"
The reference UI suffers from classic "Dribbble-ware" or AI-generated UI slop: prioritizes superficial visual novelty (floating review bubbles, decorative price histograms, full-bleed hover takeovers) at the expense of usability, visual hierarchy, and scannability. 

This specification strips away decorative clutter and establishes a high-converting, accessible, and mathematically consistent e-commerce design system.

---

## 2. Visual Audit: "Slop" vs. Production-Grade Solutions

| Component | The "Slop" in Reference Image | Why It Fails (UX/UI) | Production-Grade Solution (`design.md` Rule) |
| :--- | :--- | :--- | :--- |
| **Product Card Hover State** | Card 5 (Nike Hoodie) transforms into a full-bleed purple gradient card with 3 floating user-avatar rating bubbles (`4.7/5`, `4.6/5`, `5/5`). | Breaks grid alignment, hides the clean product shot, creates severe text-contrast issues, and displays redundant/confusing individual review scores instead of an aggregate rating. | **Consistent Card Anatomy:** Keep card backgrounds uniform (`#FFFFFF`). On hover, subtly elevate the card (`shadow-md`) or crossfade to a secondary lifestyle image within the *same* image container bounds. Show a single aggregate star rating (`★ 4.7 (128)`) below the title. |
| **Price & CTA Button** | Price is trapped inside an outlined pill button (`[ 🛍️ $454.00 ]`), center-aligned. On discounted items, the strikethrough price sits awkwardly outside the button to the left. | Blurs the line between *information* (price) and *action* (Add to Cart). Center alignment makes scanning prices down a column difficult. | **Decouple Price from Action:** Left-align all card metadata. Display price as bold typography (`$196.84`) with strikethrough original price (`$275.57`) inline. Use a dedicated, unmistakable icon button (`+` or `Add`) on the right, or a full-width primary button on hover. |
| **Title Truncation** | Single-line center-aligned titles truncated aggressively (`Smart Watch WH22-6 Fitne...`, `Lightweight White Nike T...`). | Users cannot read the actual product name or differentiating specs. Center-aligned text creates ragged edges that hurt scannability. | **2-Line Left-Aligned Clamp:** Left-align all text. Allow up to 2 lines of text (`line-clamp: 2`) with a consistent fixed height (`2.5rem`) so all cards remain equal height regardless of title length. |
| **Price Range Filter** | Smooth spline area chart behind the slider with huge black tooltips (`$20`, `$1130`) that overlap the slider track. | Decorative spline chart doesn't accurately reflect discrete price buckets. Uneditable tooltips force users to drag tiny handles for a `$1,110` range. | **Discrete Histogram + Inputs:** Use discrete vertical bars (`4px` width, `2px` gap) if showing distribution, and replace floating black bubbles with **two editable numeric text inputs** (`Min $` and `Max $`) below the slider track. |
| **Brand Filter List** | 6 out of 7 brands are checked by default; uses heavy purple checkboxes on the right and tiny brand logos on the left. | When almost everything is checked, the visual weight of 6 bright purple boxes overwhelms the sidebar. "More Brand" is grammatically incorrect. | **Clean Multi-Select:** Left-align standard checkboxes (`16px`), followed by the brand name and an item count in muted text on the right (e.g., `Nike (42)`). Rename link to `+ Show 12 more`. |
| **Category Bar** | Mixes broad verticals (`Crypto`, `Fashion`, `Art`, `Sport`, `Gaming`) with promotional buckets (`Deals`). | No e-commerce store sells Crypto, Art, and Tennis Rackets in the same flat hierarchy. Pill shapes compete with the sidebar cards. | **Contextual Sub-Navigation:** If the user is in `Sport`, the horizontal bar should show sport subcategories (`All Sports`, `Tennis`, `Boxing`, `Running`, `Archery`, `Fitness Tech`), not unrelated site-wide verticals. |

---

## 3. Design Tokens

### 3.1 Color Palette (High-Contrast & Accessible)
*Eliminates the muddy gray-purple backgrounds and low-contrast yellow badges.*

* **Surfaces:**
  * `--bg-canvas`: `#F8FAFC` (Cool Alabaster - main page background)
  * `--bg-surface`: `#FFFFFF` (Pure White - cards, sidebar, header)
  * `--bg-subtle`: `#F1F5F9` (Light Slate - product image well background, input fills)
* **Typography:**
  * `--text-primary`: `#0F172A` (Slate 900 - titles, prices, active states)
  * `--text-secondary`: `#475569` (Slate 600 - brand names, filter labels)
  * `--text-muted`: `#94A3B8` (Slate 400 - strikethrough prices, placeholders, reset links)
* **Brand & Accent:**
  * `--accent-primary`: `#4F46E5` (Indigo 600 - primary buttons, active filters, selected checkboxes)
  * `--accent-hover`: `#4338CA` (Indigo 700 - hover states)
  * `--accent-subtle`: `#EEF2FF` (Indigo 50 - active pill background, subtle highlights)
* **Semantic & Badges:**
  * `--badge-warning-bg`: `#FEF3C7` (Amber 100 - replaces the harsh neon yellow `#FFE600`)
  * `--badge-warning-text`: `#92400E` (Amber 800 - high-contrast text for "Top Item" / "Bestseller")
  * `--star-fill`: `#F59E0B` (Amber 500 - star ratings)
  * `--danger`: `#EF4444` (Red 500 - active wishlist heart, sale badge, cart notification dot)
* **Borders:**
  * `--border-default`: `#E2E8F0` (Slate 200 - `1px solid` on all cards and inputs)
  * `--border-hover`: `#CBD5E1` (Slate 300 - card hover border)

### 3.2 Typography & Scannability
* **Font Family:** `'Inter'`, `-apple-system`, `BlinkMacSystemFont`, sans-serif.
* **Numeric Discipline:** Apply `font-variant-numeric: tabular-nums` to all prices, ratings, and filter counts so numbers align vertically.
* **Type Scale:**
  * **Section Header (Sidebar):** `0.875rem` (`14px`), `font-weight: 600`, uppercase, `letter-spacing: 0.04em`, color `--text-secondary`.
  * **Product Title:** `0.9375rem` (`15px`), `font-weight: 500`, `line-height: 1.4`, color `--text-primary`.
  * **Product Price (Current):** `1.125rem` (`18px`), `font-weight: 700`, color `--text-primary`.
  * **Product Price (Original/Strikethrough):** `0.875rem` (`14px`), `font-weight: 400`, `text-decoration: line-through`, color `--text-muted`.
  * **Filter Label / Body:** `0.875rem` (`14px`), `font-weight: 400`, color `--text-secondary`.

### 3.3 Spacing, Grid & Radii
* **Base Unit:** `4px` (`0.25rem`) spatial system.
* **Layout Grid:**
  * Max container width: `1440px`, centered with `24px` (`1.5rem`) horizontal padding.
  * Sidebar width: `280px` fixed on desktop (`>= 1024px`), collapsible drawer on tablet/mobile.
  * Product Grid: `display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 20px;`
* **Border Radius Hierarchy (Nested Radius Rule):**
  * Outer Card / Sidebar Module: `12px` (Reduced from the overly bubbly `24px` in the reference).
  * Inner Image Container: `8px` (`12px` outer radius minus `4px` padding, or flush top corners).
  * Buttons, Inputs & Checkboxes: `6px` to `8px`.
  * Category Pills & Status Badges: `9999px` (Full pill).

---

## 4. Component Architecture & Anti-Slop Rules

### 4.1 Top Navigation Header
* **Height:** `64px` fixed, bottom border `1px solid var(--border-default)`.
* **Search Bar:** Width `360px`–`480px`. Include a clear shortcut hint (`⌘K` or `/`) on the right inside the input.
* **Utility Actions:** Group `Orders`, `Favorites`, and `Cart` with `24px` spacing.
* **Cart Badge Fix:** Do not overlap the text label with the orange notification badge. Place the badge strictly on the top-right corner of the **icon**, or display it inline as a pill: `🛒 Cart (16)`.

### 4.2 Left Filter Sidebar
Instead of 4 disconnected floating white islands (which create excessive horizontal border noise), unify the sidebar into a **single clean container** (`background: #FFFFFF`, `border: 1px solid var(--border-default)`, `border-radius: 12px`, `padding: 20px`) divided by `1px solid var(--border-default)` horizontal hairlines (`margin: 20px 0`).

1. **Price Range Module:**
   * Header row: `Price Range` on the left, `Reset` button (`font-size: 12px`, `--text-muted`, hover `--accent-primary`) on the right.
   * Remove the subtitle `"The average price is $300"` unless it aids decision-making; replace with two side-by-side input boxes: `[ $ 20 ] — [ $ 1130 ]`.
   * Dual-thumb range slider (`height: 4px` track, `16px` circular thumbs with `2px solid var(--accent-primary)` border and white fill).
2. **Star Rating Module:**
   * Make interactive selection clear: Use radio-style rows (`★★★★☆ & up (84)`) or an interactive segmented bar where hovering highlights the threshold.
3. **Brand Module:**
   * Include a compact search input (`Filter brands...`) if total brands exceed 8.
   * Row height: `32px`. Left: Checkbox (`16x16px`). Middle: Brand Name (remove tiny `14px` brand logos inside circles—they are illegible at small sizes and create visual clutter). Right: Product count in `--text-muted`.
4. **Delivery Options Module:**
   * Segmented control (`background: var(--bg-subtle)`, `padding: 4px`, `border-radius: 8px`).
   * Active segment uses `--bg-surface` (white) with a subtle drop shadow (`0 1px 2px rgba(0,0,0,0.06)`) and `--text-primary` text, rather than a heavy solid purple fill that competes with primary CTAs.

### 4.3 Product Card (Strict Anatomy)
Every product card in the grid **must** follow the exact same structural DOM and visual rules. **Never** alter the card layout for a single item in the middle of a grid (eliminating the Card 5 purple hoodie anomaly).

```
+---------------------------------------+
|  [Badge: Top Item]              (♡)   |  <- Aspect Ratio 1:1 Image Well (#F1F5F9)
|                                       |     Badge top-left (8px), Wishlist top-right (8px)
|           [ Product Image ]           |
|                                       |
+---------------------------------------+
|  Nike                        ★ 4.7    |  <- Meta Row: Brand (muted) + Rating (right)
|  Lightweight White Nike Air Max       |  <- Title: Left-aligned, 2-line clamp
|  Training Shoes                       |
|                                       |
|  $196.84  ~$275.57~          [ + Add ]|  <- Footer Row: Price stack (left) + CTA (right)
+---------------------------------------+
```

* **Image Container:**
  * Aspect ratio: `1 / 1` (Square) or `4 / 3`, background `--bg-subtle` (`#F1F5F9`).
  * Product images must use `object-fit: contain`, centered, with `16px` internal padding so items never touch the card edges.
  * **Badges:** Positioned `top: 10px; left: 10px;` inside the image well (not straddling the bottom border of the image, which interrupts the eye path to the title).
  * **Wishlist Button:** `32x32px` circular button at `top: 10px; right: 10px;`, `background: rgba(255, 255, 255, 0.9)`, `backdrop-filter: blur(4px)`. Active state fills heart with `--danger` (`#EF4444`), not purple.
* **Content Area (`padding: 14px 16px 16px`):**
  * **Meta Row:** Brand name in `12px` `--text-muted` on the left; aggregate rating `★ 4.7` in `12px` `--text-secondary` on the right.
  * **Title:** Left-aligned, `15px` medium weight, `line-clamp: 2`, fixed `min-height: 42px`.
  * **Footer / Action Row (`margin-top: 12px`, `display: flex`, `justify-content: space-between`, `align-items: center`):**
    * **Left:** Current price (`$196.84`, bold `18px`) + Original price (`$275.57`, strikethrough `13px`, `--text-muted`) stacked or inline.
    * **Right:** Dedicated action button (`height: 36px`, `padding: 0 14px`, `border-radius: 8px`, `background: var(--accent-subtle)`, `color: var(--accent-primary)`, `font-weight: 600`). On card/button hover, transitions to `background: var(--accent-primary)` with `#FFFFFF` text.

---

## 5. Micro-Interactions & States
* **Card Hover:** `transform: translateY(-2px); box-shadow: 0 10px 15px -3px rgba(15, 23, 42, 0.06), 0 4px 6px -4px rgba(15, 23, 42, 0.04); border-color: var(--border-hover); transition: all 180ms cubic-bezier(0.16, 1, 0.3, 1);`
* **Image Hover:** If a secondary lifestyle image exists (like the model wearing the Nike hoodie in Card 5), smoothly crossfade (`opacity: 0` to `1` over `200ms`) inside the **existing image container**—never expand it over the text metadata or add floating review bubbles.
* **Focus States:** All interactive elements must display `outline: 2px solid var(--accent-primary); outline-offset: 2px;` on `:focus-visible`.