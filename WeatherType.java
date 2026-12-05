/**
 * The seven weather conditions. Like FarmItem, each constant carries its own data:
 * a display name and the maximum number of days it can last.
 *
 * ORDER MATTERS: the 4 normal weathers come first, then the 3 extreme ones.
 * WeatherSystem relies on this to pick "normal only" on days 1-10.
 */
public enum WeatherType {
    // Normal weather
    SUNNY("Sunny", 5),
    RAINY("Rainy", 3),
    CLOUDY("Cloudy", 4),
    WINDY("Windy", 2),

    // Extreme weather (Day 11 onwards)
    EXTREME_HEAT("Extreme Heat", 3),
    HEAVY_RAIN("Heavy Rain", 3),
    EXTREME_COLD("Extreme Cold", 2);

    private final String name;
    private final int maxDays;

    WeatherType(String name, int maxDays) {
        this.name = name;
        this.maxDays = maxDays;
    }

    public String getName() {
        return name;
    }

    public int getMaxDays() {
        return maxDays;
    }
}
