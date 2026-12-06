# Farm-IE
 
A farming game written in Java. The player buys seeds, plants them, waters them, survives the weather, and harvests plants of random rarity (Common, Rare, Legendary) to sell for gold.
 
Made for **CIT 240 (Object-Oriented Programming)** as a group final project. Everything runs in memory (no database). It has a console version and a Swing GUI version.
 
## How the game works
 
1. Start with 100 gold and 4 plots.
2. Buy seeds (Basic, Silver, Golden) and fertilizers at the Shop. Better seeds cost more and have better odds of rare plants.
3. Plant a seed in an empty plot.
4. Water your plots (this does not end the day). Soil moisture goes from 0 to 5.
5. Sleep to move to the next day. The weather changes the soil moisture, and every planted plot grows.
6. Plants become **damaged** (grow at half speed) after too many bad days, and **die** if conditions stay bad. Fixing the soil lets a damaged plant recover.
7. Harvest a ready plot to get a random plant: Flower, Vegetable or Fruit, in Common, Rare or Legendary rarity.
8. Sell harvested plants in the Shop for gold, then buy more plots (cost = number of plots x 50) or fertilizers.
 
## Seeds
 
| Seed | Cost | Days to grow | Rare chance | Legendary chance |
|---|---|---|---|---|
| Basic | 25g | 2 | 10% | 1% |
| Silver | 50g | 3 | 30% | 8% |
| Golden | 150g | 4 | 40% | 25% |
 
Plant value = base value (Flower 20, Vegetable 30, Fruit 40) x rarity multiplier (Common x1, Rare x5, Legendary x20).
A seed's resale value is half its cost (shown in the inventory and GUI; there is no sell-seed option).
 
## Items
 
| Item | Cost | Effect |
|---|---|---|
| Basic Speed Fertilizer | 40g | Reduces a plant's growth time by 1 day (once per plant) |
| Basic Quality Fertilizer | 50g | Raises rare and legendary chances by 10% of their value (once per plant) |
 
## Weather
 
Seven weather types: Sunny, Rainy, Cloudy and Windy (days 1-10), plus Extreme Heat, Heavy Rain and Extreme Cold (from day 11). Each weather lasts a random number of days. Weather changes soil moisture, and long dry, waterlogged or cold spells damage or kill plants.
 
## Console menu
 
| Option | What it does |
|---|---|
| 1 Manage Farm | View plots, plant seeds, apply fertilizer, harvest |
| 2 Shop | Buy seeds and fertilizers, sell harvested plants |
| 3 View Inventory | See seeds, harvested plants and fertilizers |
| 4 Add Farm Plots | Buy one more plot (plots x 50 gold) |
| 5 Water Plants | Add +2 moisture to a plot (max 5) |
| 6 Sleep | Go to the next day |
| 7 Exit Game | Quit |
 
## OOP design
 
| Concept | Where it's used |
|---|---|
| Encapsulation | Private fields with controlled access, e.g. `Player.gold` changes only through `addGold` / `spendGold`; private `Plot` fields such as `moisture` and `damaged` |
| Inheritance | `Plant` -> `Flower`, `Vegetable`, `Fruit`; `Seed` -> `BasicSeed`, `SilverSeed`, `GoldenSeed` |
| Polymorphism | `Plant` and `Seed` implement `Sellable.getSellPrice()` differently (Plant: base value x rarity, Seed: cost / 2). `Inventory.printValue(Sellable)` accepts either one |
| Abstraction | Abstract classes `Plant` and `Seed`; interface `Sellable` |
| Custom exception | `InsufficientFundsException` (thrown by `Player.spendGold` when gold is not enough) |
| Collections | `ArrayList` for plots, seeds and harvested plants |
 
`Inventory` is the menu screen; `InventoryData` holds the real data.
 
## Project status
 
- [x] Rarity, Sellable
- [x] Plant, Flower, Vegetable, Fruit
- [x] Seed, BasicSeed, SilverSeed, GoldenSeed
- [x] Player, InsufficientFundsException
- [x] Plot (planting, watering, growth, harvest)
- [x] Weather system (WeatherSystem, WeatherType)
- [x] Inventory and InventoryData
- [x] Items (Speed and Quality Fertilizer)
- [x] Shop
- [x] Main menu connected to the real classes
- [x] Input validation
- [x] Swing GUI
- [x] Testing table and UML diagram (see Project Documentation)
 
## How to run
 
Requires Java 21 (OpenJDK) or newer. Put all `.java` files in one folder, then:
 
```
javac *.java
java Main        # console version
java GuiMain     # GUI version
```
 
The GUI needs the `assets/` folder in the same folder as the `.java` files.
 
## Known limitations
 
- No cap on the number of plots.
- The GUI keeps its own plot list and day counter, separate from the console version.
- No Collection Book, no selling seeds back, no saving or loading.
- A damaged plant can still be harvested; damage only halves its growth speed. (java 25 bug)
 
## Team
 
- Rico Alimonsurin
- Michael Juan Dy Quiangco
- Rembrandt Monteclaro
- Ralph Justin Roxas
- Franklin Richard Zerrudo Jr.
 