import java.util.List;
import java.util.Scanner;

public class Plot {
    // [WEATHER] constants (settings you can tune while playtesting)
    private static final int MAX_MOISTURE = 5;
    private static final int DAMAGE_AT_DRY_DAYS = 2;
    private static final int DEATH_AT_DRY_DAYS = 3;
    private static final int DAMAGE_AT_WATERLOG = 2;
    private static final int DEATH_AT_WATERLOG = 4;
    private static final int DAMAGE_AT_COLD = 2;
    private static final int DEATH_AT_COLD = 3;

    private Seed seed;
    private double daysLeft;
    private double growthDuration;

    private boolean speedFertilizerApplied;
    private boolean qualityFertilizerApplied;

    // [WEATHER] new fields, one set per plot
    private int moisture;        // soil moisture, 0 to 5
    private int dryDays;         // consecutive days at moisture 0
    private int waterlogDays;    // too-wet counter (Heavy Rain)
    private int coldDays;        // cold-exposure counter (Extreme Cold)
    private boolean damaged;     // damaged plants grow at half speed

    public Plot() {
        seed = null; // "plot is empty"
        daysLeft = 0;
        growthDuration = 0.0;
        speedFertilizerApplied = false;
        qualityFertilizerApplied = false;
        resetWeatherState();   // [WEATHER]
    }

    public boolean isEmpty() {
        return seed == null;
    }

    public boolean isReady() {
        return seed != null && daysLeft <= 0.0;
    }

    // Returns the remaining time rounded up to a whole day.
    public int getDaysLeft() {
        return (int) Math.ceil(daysLeft);
    }

    // Returns the precise remaining growth time.
    public double getExactDaysLeft() {
        return daysLeft;
    }

    public boolean plant(Seed newSeed) {
        if (isEmpty() == false) {
            return false;
        } 
        seed = newSeed;
        growthDuration = newSeed.getGrowthDays();
        daysLeft = growthDuration;
        speedFertilizerApplied = false;
        qualityFertilizerApplied = false;
        resetWeatherState();   // [WEATHER] a new plant starts with fresh soil
        return true;
    }

    // [WEATHER] This REPLACES the old nextDay(). It is now called by
    // WeatherSystem.nextDay() instead of directly from Main.
    // Order: moisture -> health -> growth.
    // Plants that are already ready to harvest are no longer affected by weather.
    public void nextDay(WeatherType weather, int dayInWeather, int plotNumber) {
        if (isEmpty() || isReady()) {
            return;
        }

        updateMoisture(weather, dayInWeather);
        updateHealth(weather, plotNumber);

        if (isEmpty() == false) {   // the plant may have just died
            grow(weather);
        }
    }

    // [WEATHER] The weather changes the soil moisture (always kept between 0 and 5)
    private void updateMoisture(WeatherType weather, int dayInWeather) {
        int change = 0;

        switch (weather) {
            case SUNNY:
                if (dayInWeather % 2 == 1) {   // gradual: loses 1 every 2nd sunny day
                    change = -1;
                }
                break;
            case RAINY:
                change = 2;
                break;
            case WINDY:
                change = -1;   // every day, so faster than Sunny
                break;
            case EXTREME_HEAT:
                change = -2;
                break;
            case HEAVY_RAIN:
                change = 3;
                break;
            default:
                break;   // CLOUDY and EXTREME_COLD: moisture unchanged
        }

        moisture = Math.max(0, Math.min(MAX_MOISTURE, moisture + change));
    }

    // [WEATHER] Update the counters, then decide: dead, damaged, or recovered
    private void updateHealth(WeatherType weather, int plotNumber) {
        boolean wasDamaged = damaged;
        String plantName = seed.getName();

        // Drought counter: resets as soon as the soil is not dry
        if (moisture == 0) {
            dryDays++;
        } else {
            dryDays = 0;
        }

        // Waterlogging counter: only counts in Heavy Rain when the soil is already very wet.
        // On other days it drains by 1, so plants can recover.
        if (weather == WeatherType.HEAVY_RAIN && moisture >= 4) {
            waterlogDays++;
        } else if (waterlogDays > 0) {
            waterlogDays--;
        }

        // Cold counter works the same way
        if (weather == WeatherType.EXTREME_COLD) {
            coldDays++;
        } else if (coldDays > 0) {
            coldDays--;
        }

        // The worst outcome is checked first
        if (dryDays >= DEATH_AT_DRY_DAYS
                || waterlogDays >= DEATH_AT_WATERLOG
                || coldDays >= DEATH_AT_COLD) {
            System.out.println("!! The " + plantName + " in Plot [" + plotNumber + "] has died.");
            clearPlot();

        } else if (dryDays >= DAMAGE_AT_DRY_DAYS
                || waterlogDays >= DAMAGE_AT_WATERLOG
                || coldDays >= DAMAGE_AT_COLD) {
            damaged = true;
            if (wasDamaged == false) {   // only print the message the first time
                System.out.println("! The " + plantName + " in Plot [" + plotNumber
                        + "] is damaged. Fix its soil conditions!");
            }

        } else if (damaged && dryDays == 0 && waterlogDays == 0 && coldDays == 0
                && moisture >= 2 && moisture <= 4) {
            damaged = false;
            System.out.println("The " + plantName + " in Plot [" + plotNumber + "] has recovered!");
        }
    }

    // [WEATHER] Growth is a double, so slower growth is just a smaller number.
    private void grow(WeatherType weather) {
        double amount = 1.0;   // a normal day = 1 full day of growth

        if (moisture == 0) {
            amount = 0.0;      // bone-dry soil: no growth
        } else {
            if (weather == WeatherType.EXTREME_COLD) {
                amount = amount * 0.5;   // cold: half speed
            }
            if (damaged) {
                amount = amount * 0.5;   // damaged: half speed (stacks with cold)
            }
        }

        daysLeft = Math.max(0.0, daysLeft - amount);
    }

    // [WEATHER] Watering adds 2 moisture (max 5). Does NOT advance the day.
    // Returns false if watering did nothing.
    public boolean water() {
        if (isEmpty() || isReady() || moisture >= MAX_MOISTURE) {
            return false;
        }
        moisture = Math.min(MAX_MOISTURE, moisture + 2);
        return true;
    }

    // [WEATHER] Resets everything weather-related (new plant, harvest, or death)
    private void resetWeatherState() {
        moisture = 3;
        dryDays = 0;
        waterlogDays = 0;
        coldDays = 0;
        damaged = false;
    }

    // [WEATHER] getters
    public int getMoisture() {
        return moisture;
    }

    public boolean isDamaged() {
        return damaged;
    }

    public String getMoistureLabel() {
        switch (moisture) {
            case 5:
                return "Fully Watered";
            case 4:
                return "Healthy";
            case 3:
                return "Normal";
            case 2:
                return "Getting Dry";
            case 1:
                return "Critical";
            default:
                return "Dry";
        }
    }

    // Applies Speed Fertilizer once, reducing growth duration by one full day.
    public boolean applySpeedFertilizer(InventoryData inventoryData) {
    if (isEmpty() || isReady() || speedFertilizerApplied || !inventoryData.hasItems(true, false)) {
        return false;
    }

    inventoryData.consumeItems(true, false);
    growthDuration = Math.max(0.0, growthDuration - 1.0);
    daysLeft = Math.max(0.0, daysLeft - 1.0);
    speedFertilizerApplied = true;

    return true;
}
    // Applies Quality Fertilizer once. Its effect is used during harvesting.
    public boolean applyQualityFertilizer(InventoryData inventoryData) {
        if (isEmpty() || isReady() || qualityFertilizerApplied
                || !inventoryData.hasItems(false, true)) {
            return false;
        }

        inventoryData.consumeItems(false, true);
        qualityFertilizerApplied = true;

        return true;
    }

    public boolean hasSpeedFertilizerApplied() {
        return speedFertilizerApplied;
    }

    public boolean hasQualityFertilizerApplied() {
        return qualityFertilizerApplied;
    }


    public Plant harvest() {
        if (!isReady()) {
            return null;
        }

        Plant harvestedPlant = seed.createPlant(qualityFertilizerApplied);

        clearPlot();

        return harvestedPlant;
    }

    private void clearPlot() {
        seed = null;
        daysLeft = 0.0;
        growthDuration = 0.0;

        speedFertilizerApplied = false;
        qualityFertilizerApplied = false;
        resetWeatherState();   // [WEATHER]
    }

    public Seed getSeed() {
        return seed;
    }

    public double getGrowthPercentage() {
        if (isEmpty()) {
            return 0.0;
        }

        if (isReady()) {
            return 100.0;
        }

        double elapsedDays = growthDuration - daysLeft;

        return (elapsedDays / growthDuration) * 100.0;
    }

    // Handles farm plot interaction from the main menu.
    public static void managePlots(Scanner scanner, List<Plot> plots, InventoryData inventoryData) 
    
    {
        System.out.println("-------------------------------------------------");
        System.out.println("                   FARM PLOTS                    ");
        System.out.println("-------------------------------------------------");

        for (int i = 0; i < plots.size(); i++) {
            Plot plot = plots.get(i);
            String status;

            if (plot.isEmpty()) {
                status = "Empty";
            } else if (plot.isReady()) {
                status = "Ready for Harvest (" + plot.getSeed().getName() + ")";
            } else {
                // [WEATHER] added moisture and damaged status to this line
                status = String.format(
                        "Growing %s - %.0f%% complete (%.1f days left) | Moisture %d/5 (%s)%s",
                        plot.getSeed().getName(),
                        plot.getGrowthPercentage(),
                        plot.getExactDaysLeft(),
                        plot.getMoisture(),
                        plot.getMoistureLabel(),
                        plot.isDamaged() ? " [DAMAGED]" : ""
                );
            }

            System.out.println("Plot [" + (i + 1) + "]: " + status);
        }

        System.out.print("\nEnter plot number to interact with (or 0 to return): ");

        try {
            int plotIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;

            if (plotIndex < 0 || plotIndex >= plots.size()) {
                return;
            }

            Plot target = plots.get(plotIndex);

            if (target.isReady()) {
                Plant harvested = target.harvest();

                if (harvested != null) {
                    inventoryData.addPlant(harvested);

                    System.out.println("Harvested " + harvested.getRarity()
                            + " " + harvested.getName() + "!");
                }

            } else if (target.isEmpty()) {
                List<Seed> seedList = inventoryData.getSeeds();

                if (seedList.isEmpty()) {
                    System.out.println(
                            "You have no seeds in your inventory. Visit the shop first."
                    );
                    return;
                }

                System.out.println("\n--- AVAILABLE SEEDS ---");

                for (int i = 0; i < seedList.size(); i++) {
                    Seed seed = seedList.get(i);

                    System.out.println("[" + (i + 1) + "] " + seed.getName()
                            + " (Growth: " + seed.getGrowthDays() + " days)");
                }

                System.out.print("Select seed number to plant (0 to cancel): ");

                int seedIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;

                if (seedIndex >= 0 && seedIndex < seedList.size()) {
                    Seed chosenSeed = seedList.get(seedIndex);
                    Seed removedSeed = inventoryData.takeSeed(chosenSeed.getName());

                    if (removedSeed != null && target.plant(removedSeed)) {
                        System.out.println("Successfully planted "
                                + removedSeed.getName() + ".");
                    }
                }

            } else {
                interactWithGrowingPlot(scanner, target, inventoryData);
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid input number.");
        }
    }

    // [WEATHER] NEW: the "Water Plants" menu. Stays open so the player can water
    // several plots. Watering does not advance the day.
    public static void waterPlots(Scanner scanner, List<Plot> plots) {
        boolean watering = true;

        while (watering) {
            System.out.println("\n---------------- WATER PLANTS ----------------");

            for (int i = 0; i < plots.size(); i++) {
                Plot plot = plots.get(i);
                String status;

                if (plot.isEmpty()) {
                    status = "Empty";
                } else if (plot.isReady()) {
                    status = "Ready for Harvest (no watering needed)";
                } else {
                    status = plot.getSeed().getName() + " | Moisture "
                            + plot.getMoisture() + "/5 (" + plot.getMoistureLabel() + ")"
                            + (plot.isDamaged() ? " [DAMAGED]" : "");
                }

                System.out.println("Plot [" + (i + 1) + "]: " + status);
            }

            System.out.print("\nEnter plot number to water (or 0 to return): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                watering = false;
            } else {
                try {
                    int plotIndex = Integer.parseInt(input) - 1;

                    if (plotIndex < 0 || plotIndex >= plots.size()) {
                        System.out.println("That plot does not exist.");
                    } else {
                        Plot target = plots.get(plotIndex);

                        if (target.isEmpty()) {
                            System.out.println("Nothing is planted in that plot.");
                        } else if (target.isReady()) {
                            System.out.println("That plant is fully grown and doesn't need water.");
                        } else if (target.water()) {
                            System.out.println("Watered! Moisture is now "
                                    + target.getMoisture() + "/5 ("
                                    + target.getMoistureLabel() + ").");
                        } else {
                            System.out.println("The soil is already fully watered.");
                        }
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input number.");
                }
            }
        }
    }

    // Allows the player to apply fertilizers to a growing plant.
    private static void interactWithGrowingPlot(Scanner scanner, Plot plot,
                                                InventoryData inventoryData) {

        boolean interacting = true;

        while (interacting) {
            System.out.println("\n---------------- GROWING PLOT ----------------");
            System.out.println("Planted Seed: " + plot.getSeed().getName());

            System.out.printf("Growth: %.1f%% | %.1f days remaining%n",
                    plot.getGrowthPercentage(),
                    plot.getExactDaysLeft());

            // [WEATHER] added this line
            System.out.println("Soil Moisture: " + plot.getMoisture() + "/5 ("
                    + plot.getMoistureLabel() + ")"
                    + (plot.isDamaged() ? " [DAMAGED]" : ""));

            System.out.println("\nFertilizers:");

            System.out.println("[1] Apply Basic Speed Fertilizer"
                    + (plot.hasSpeedFertilizerApplied() ? " (Applied)" : ""));

            System.out.println("[2] Apply Basic Quality Fertilizer"
                    + (plot.hasQualityFertilizerApplied() ? " (Applied)" : ""));

            System.out.println("[0] Return");

            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    if (plot.hasSpeedFertilizerApplied()) {
                        System.out.println("Speed Fertilizer has already been applied to this plant."
                        );

                    } else if (inventoryData.getItemCount(
                            FarmItem.BASIC_SPEED_FERTILIZER) == 0) {

                        System.out.println("You do not have any Basic Speed Fertilizer.");

                    } else if (plot.applySpeedFertilizer(inventoryData)) {
                        System.out.println("Speed Fertilizer applied! Growth duration reduced by 1 day.");
                    }
                    break;

                case "2":
                    if (plot.hasQualityFertilizerApplied()) {
                        System.out.println("Quality Fertilizer has already been applied to this plant.");

                    } else if (inventoryData.getItemCount(
                            FarmItem.BASIC_QUALITY_FERTILIZER) == 0) {
                        System.out.println("You do not have any Basic Quality Fertilizer.");

                    } else if (plot.applyQualityFertilizer(inventoryData)) {
                        System.out.println("Quality Fertilizer applied! Rare and Legendary chances increased by 10% relative.");
                    }
                    break;

                case "0":
                    interacting = false;
                    break;

                default:
                    System.out.println("Invalid selection. Please try again.");
            }

            if (plot.isReady()) {
                interacting = false;
            }
        }
    }
}
