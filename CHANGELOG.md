## `1.6` - 2026-12-31 (31.12.2026)

### Additions
- Added **trimming placeholders**, a step up from primitive ones, allowing for precise manipulation of the information substring:
  - They come in **two types**: **Standard** (`xA$By`, where `x` and `y` are operators as  `{` and `}`, `A` and `B` - capture groups), which can be shortened to `xA$` or `$By` and **Alternative** (`${AxyzB}`, where `x`, `y` and `z` are operators as `+` or `-` signs, `A` and `B` - capture groups); only the text representation is different, the resulted output substring is identical with equal parameters;
  - **A Capture Group** consists of the Value, the Rounding and the Operation;
  - A Capture Group **Value** can be a set number of characters to “grab” (like `6`), or a fraction of the string’s total length; with the latter, it can be written in Decimal (`0.25`), Percentage (`75%`) or Proper (`12/31`) forms;
  - A Capture Group **Rounding** solves unclear cases for fractions (like capturing a `1/3` part of a 4-chars-long input substring): it is placed right before or after the Value and can be a `+`/`C` for rounding up (Ceil) or `-`/`F` for rounding down (Floor), as well as `A` for automatic decision (default, doesn’t need to be written) (for the Alternative type, only the letter variations are available);
  - Capture Group **Operations** - **Trim Off** and **Preserve** for the Standard, **Drop** and **Keep** for the Alternative type - decide whether the specified amount should be trimmed off or kept;
  - For example, `{3$` would remove the first 3 characters of the input substring, `$15%{` - only leave the last 15% of the substring and remove everything else, `}-1/3$1/3-{` - combine the first and the last thirds with rounding down and remove the part in between, and `${U0.25-+-1}` - remove the first rounded up quarter and the last character, and display the leftover middle part;
  - Any trimming placeholder can be escaped the same way as the primitive one - with a backslash `\` beforehand;
- Added two **Placeholder Flags** - added in a separate section marked with single quotation marks (`$’…’`), each one modifies the whole information substring in a unique way:
  - **Reversed** (enabled with exclamation mark `!`): reverses the information substring (example: `Drawer` with the placeholder `$’!’` would end up displayed as `rewarD`);
  - **Bifurcatable** (enabled with colon `:`): allows the capture groups, whenever both are of type “Trim Off” (or “Drop”) and their combined values are greater than the length of the input string, to both grab the part where their reaches overlap, thus duplicating it (example: `toolbox` with a placeholder of `}5$6{` displays `toolboolbox`, where `oolb` gets grabbed by both left and right groups);
  - **Escaped** is now also considered a Flag, even though it is still placed before the placeholder, rather than inside the dedicated section;
- Added **Rich Label Editor** - a brand new sub-interface of the Display Link, created for easier addition and configuration of trimming placeholders:
  - Navigate through the set of placeholders within the label in a form of **browser-like tabs**: selecting one opens a configuration menu, where the Type, its Capture Groups and Flags can be fine-tuned with intuitive toggles and scroll inputs;
  - In the label field itself, every placeholder has background highlighting with a color corresponding to the Type, to better differentiate between them;
  - Finally, there’s an **Input Information Example** field: after typing something in it, the **Formatted Output** field will display the final result just like the actual Display Target would;
- Added `/createidlx displaylinks passiveupdates [suppress/reactivate/query]` - a server-side utility command:
  - `suppress` stops every Display Link in the world from passively refreshing - in this state only opening the GUI or giving a redstone pulse can trigger an update;
  - `reactivate` brings the passive updates back again;
  - `query` returns the current state of passive updates in the world;
- Added two new **Display Sources**:
  - **Fluid Reservoir Volume** (for **Hose Pulley**): displays how much fluid blocks are in the fluid body the hose is lowered into (optionally only the non-flowing source blocks can be considered);
  - **Held Item Durability** (for **Deployer**): outputs the durability of an item in the Deployer’s hand in a wide selection of display formats;
- Added a ton of new **configuration fields** for various aspects throughout the mod;
- Added `tr_tr` (Turkish) translation by [@Xserio618](https://github.com/Xserio617).
### Improvements
- Improved the Copy Nixies Display Source:
  - Restored **Attached Label** functionality;
  - Added new configuration parameters: **Copy Over the Text Color** (only works with the Display Board as the Target) and **Preserve Formatting** caused by Visualization Settings (the ellipsis and the centering spaces);
- Added Visualization Settings support for the **Nixie Tube**;
- Made Visualization Settings **copiable** by the Clipboard;
- Improved names of some existing configuration field - it is recommended to reconfigure the client settings from scratch.
### Fixes
- Fixed **dedicated server crashing** due to the mod accidentally attempting to re-register Create’s own Display Sources ([#22](https://github.com/VladisCrafter/Create-IDLX/issues/22));
- Fixed the Copying/Applying Display Link Properties GUI being accessible to spectators, thanks to a Pull Request ([#28](https://github.com/VladisCrafter/Create-IDLX/pull/28)) by [@rianfalltwilight-lab](https://github.com/rianfalltwilight-lab).



---

## `1.5` - 2026-05-26 (26.05.2026)

### Additions
- Added **Visualization Settings** to the Display Link Interface:
  - **Center Text**: `the displayed text will be center-aligned on the Board`;
  - **Mark Truncation with Ellipsis**: `in case of the displayed text not fitting onto the Board and getting truncated, its last visible character will be replaced with ellipsis (…)`;

Currently, those options are available only for **single line** display sources and only for **Display Boards** as Target Displays (expanded support for both the sources and the targets is in the works).
### Improvements
- Massively improved - revamped from the ground-up, to be precise - the core architecture of the **flap display sections assembly**, thanks to which all the flap cycling animations now look how they were supposed to.
### Fixes
- Fixed **progress bars rendering incorrectly** when used with placeholders (being the mod's oldest issue) thanks to the abovementioned rework ([#1](https://github.com/VladisCrafter/Create-IDLX/issues/1));
- Fixed crashing on **dedicated server** ([#14](https://github.com/VladisCrafter/Create-IDLX/issues/14)) thanks to a Pull Request ([#19](https://github.com/VladisCrafter/Create-IDLX/pull/19)) by [@Flinkpfote](https://github.com/Flinkpfote);
- Fixed crashing on opening the **Types of Copiable Display Link Properties** ponder scene ([#15](https://github.com/VladisCrafter/Create-IDLX/issues/15));
- Fixed some formats of **Mechanical Piston Extension State** display source being incorrectly transposed ([#16](https://github.com/VladisCrafter/Create-IDLX/issues/16));
- Fixed visual glitching of **Guide Buttons** in the Display Link Interface when scrolling through available sources.


---

## `1.4` - 2026-04-18 (18.04.2026)

### Additions
- Added ability to **duplicate Display Link properties** using a Clipboard:
  However, unlike how it's done with existing Create mod components being the simple R-click here and L-click there, the properties of Display Links to copy & apply are selected through a **brand-new GUI**;
- Added two new **ponder scenes** that explain Clipboard interaction with Display Links in the tiniest details;
- Added a **Duplicating Display Link Properties** button to the Display Link Interface, that opens the abovementioned ponder scenes on clicked;
- Added a fancy **block outline** for Display Links when holding a Clipboard (somewhat conditional and highly configurable);
- Added a new **display source**:
  - **Mechanical Piston Extension State** (for **Mechanical Piston**, both regular and sticky): with the idea taken from the [Create Addon Hub](https://discord.gg/3AvrppcgG3) Discord server (suggested by [Nerd](https://discord.com/channels/891929048895356948/1449264811635376138)), it displays how much the Piston is currently retracted in the following display formats:
    - `Progress Bar`;
    - `Used Extension Poles Percentage`;
    - `Spare Extension Poles Percentage`;
    - `Used Extension Poles`;
    - `Spare Extension Poles`;
    - `Total Extension Poles`;
    - `Used to Total Extension Poles Ratio`;
    - `Spare to Total Extension Poles Ratio`.
### Improvements
- Improved the **Placeholders Usage Guide** button in the Display Link Interface: now clicking it will open the respective ponder scene, and the Placeholders status details were hidden behind holding Shift;
- Improved the **Mysterious Cuckoo Clock** from Create: now it supports all the Display Sources as its normal counterpart.
### Fixes
- Fixed hours not being displayed by the by Countdown display source ([#13](https://github.com/VladisCrafter/Create-IDLX/issues/13)).


---

## `1.3` - 2026-03-29 (29.03.2026)

### Additions
- Added two new **display sources**:
  - **Elevator Target Floor** (for **Elevator Contact**): oppositely to **Elevator Location with Extra Formats** displaying the floor the elevator _has just passed_, this one displays the floor the elevator was _called to_, and utilizes the same display formats:
    - `Floor Name`;
    - `Floor Description`;
    - `Floor Identifier & Description`;
    - `Floor Description & Identifier`;
  - **Elevator Movement Direction** (for **Elevator Pulley**): with the idea taken from the `@suggestions` channel of [Create's Discord server](https://discord.gg/AjRTh6B) (suggested twice, by [The Tiny Desk Engineer](https://discord.com/channels/620934202875183104/620937151915360268/1289411309347143764) and [Pfluck](https://discord.com/channels/620934202875183104/620937151915360268/1404243477952462869) respectively), it simply displays the elevator's movement direction one of the available formats:
    - `Arrows`: `×`, `↑` and `↓`;
    - `Triangles`: `■`, `▲` and `▼`;
    - `Words`: `standing still`, `heading up` and `heading down`;
- Added a new client config option:
  - **Show Tooltip For Single Option Selector**: `show the 'Type of Information' selector tooltip if it only has a single option` (should be useful if that single option is truncated, but you need to see it the whole for a moment);
- Added `fr_fr` (French) translation by [@JustArthur](https://github.com/JustArthur).
### Improvements
- Improved the Display Link Interface further by also **truncating** the overflowing Source Type strings even if they are not part of a selection, i.e. the single available option ([#7](https://github.com/VladisCrafter/Create-IDLX/issues/7));
- Improved the **Current Floor Extended** display source - now it features a simple `Show Empty Floor Descriptions as '????'` toggler to indicate whether the empty descriptions of floors that don't have it specified should be ignored or displayed as `????`;
- Improved the **Countdown** display source - now it features a simple `Overlap the Attached Label with the Finish Label` toggler to indicate whether the Finish Label, once the time is out, should be put in place of the placeholders or straight up overlap the whole string;
- Improved the **"Display Sources" Ponder Tag** from base Create - now it features the Elevator Contact (and, since now, the Elevator Pulley as well).
### Fixes
- Fixed the **Countdown** display source, specifically its Countdown Finish Label, not overriding the attached label if no placeholders are present (that eventually inspired the `Overlap the Attached Label with the Finish Label` toggler) ([#8](https://github.com/VladisCrafter/Create-IDLX/issues/8));
- Fixed the **Target** widget tooltip (`Set To`) being unrendered in the Display Link interface ([#9](https://github.com/VladisCrafter/Create-IDLX/issues/9));
- Fixed the **Current Floor Extended** display source displaying the description of the floor the elevator was _called to_, not the floor the elevator _has just passed_ (that eventually inspired the new **Elevator Target Floor** display source) ([#10](https://github.com/VladisCrafter/Create-IDLX/issues/10)).

---

## `1.2` - 2026-03-22 (22.03.2026)

### Additions
- Added a **ponder** about **using Display Links' Attached Label and Placeholders** (can be found after Create's ponders for the **Display Link**);
- Added two new **display sources**:
  - **Elevator Location with Extra Formats** (for **Elevator Contact**): a format-richer alternative to the existing **Elevator Location** display source - instead of just the `Floor Identifier`, the new version allows to also display:
    - `Floor Description`;
    - `Floor Identifier & Description`;
    - `Floor Description & Identifier`;
  - **Countdown** (for **Cuckoo Clock**): a counterpart to the Create's **Stopwatch** display source, has the following input fields:
    - `Countdown Timer` (Scroll to select seconds, Scroll with Ctrl to select minutes, hold Shift to multiply the step value by 10);
    - `Countdown Finish Label` (the text that will be displayed once the time is out);
- Added `nl_nl` (Dutch) translation by [@Siepert123](https://github.com/Siepert123).
### Improvements
- Improved the Display Link interface by **truncating** the overflowing strings in selection input fields and giving them the **"Marquee" (AKA "Running Line") effect**, which can be turned off or thoroughly customized in the client config - the changeable values are:
  - **Fixed Chat Travel Time**: `the fixed time for the truncated string to scroll through, per overflowing character.`;
  - **Fixed String Travel Time** (disabled by default): `the fixed time for the truncated string to scroll through, independently of its length.`;
  - **Maximal String Travel Time** (disabled by default): `the maximal time for the truncated string to scroll through, independently of its length.`;
  - **Minimal String Travel Time** (disabled by default): `the minimal time for the truncated string to scroll through, independently of its length.`;
  - **String Pause Time**: `the fixed time for the truncated string to stay still once at the start or the end of scrolling.`;
- Improved the **Current Floor** and **Train Status** display sources from base Create - now both have Attached Label functionality (can be reverted in the server config).

---

## `1.1` - 2026-02-18 (18.02.2026)

### Additions
- Added tooltip customization options to the client config:
  - **Enable Active Placeholders Tooltip**: `show the Active placeholders part of the Placeholders Usage Guide tooltip`;
  - **Enable Progress Bar Support State Tooltip**: `show the Progress Bar display format support part of the Placeholders Usage Guide tooltip`;
- Added `zh_cn` (Chinese Simplified) translation by [@KEricMinecraft](https://github.com/KEricMinecraft).
### Improvements
- Organized both configs - condensed some pairs of similar options into groups.

---

## `1.0` - 2026-02-08 (08.02.2026)

Initial public release.

---

## `0.2-dev1` - 2026-01-26 (26.01.2026)

### Additions
- Added a **Placeholders Usage Guide** hover-on button that displays a tooltip containing all the information about using placeholders (it was moved from the Attached Label tooltip which now doesn't get modified altogether);
- Added **client and server configs** with following parameters:
  - Client config:
    - **Enable Guide Buttons**: `show the hover-on Placeholders & String Slicing Usage Guides tooltip buttons in Display Link interface`;
  - Server config:
    - **Enable Dollar Sign Placeholder**: `treat $ (dollar sign) as a placeholder for the Attached Label`;
    - **Enable Curly Brackets Placeholder**: `treat {} (curly brackets) as a placeholder for the Attached Label`.
### Improvements
- The last string of the **Placeholders Usage Guide** tooltip now displays which placeholders are active (available to use) based on the server config.
### Removals
- Removed the **Overwrite** of the Attached Label's tooltip as the **Placeholders Usage Guide** strings were moved into their special hover-on button.

---

## `0.1-dev1` - 2026-01-22 (22.01.2026)

Initial **beta** release.

---

