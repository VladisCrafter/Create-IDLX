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

