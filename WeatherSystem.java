import java.util.List;
import java.util.Random;

/**
 * Chooses the weather, decides how long it lasts, and tells every plot about it.
 * It does NOT decide how plants react - Plot does that.
 *
 * How a day works: the weather shown in the morning is "today's weather".
 * When the player sleeps, it is applied overnight. Then we check whether it
 * has run out of days and, if so, roll a new one.
 */
public class WeatherSystem {
    private static final int LAST_NORMAL_DAY = 10;     // Days 1-10: normal weather only
    private static final int NORMAL_WEATHER_COUNT = 4; // Sunny, Rainy, Cloudy, Windy

    private WeatherType currentWeather;
    private int daysLeft;       // days this weather will still last
    private int dayInWeather;   // 1 = first day of this weather, 2 = second, ...
    private final Random random = new Random();

    public WeatherSystem() {
        pickNewWeather(1);   // the game starts on Day 1
    }

    public WeatherType getCurrentWeather() {
        return currentWeather;
    }

    public int getDaysLeft() {
        return daysLeft;
    }

    public String getWeatherReport() {
        return "Weather: " + currentWeather.getName() + " (" + daysLeft + " day(s) left)";
    }

    private void pickNewWeather(int day) {
        WeatherType[] all = WeatherType.values();   // array of all 7 weathers, in enum order
        int choices;

        if (day <= LAST_NORMAL_DAY) {
            choices = NORMAL_WEATHER_COUNT;   // only the first 4 (normal) weathers
        } else {
            choices = all.length;             // all 7, equal chance each
        }

        currentWeather = all[random.nextInt(choices)];
        daysLeft = random.nextInt(currentWeather.getMaxDays()) + 1;   // 1 to maxDays
        dayInWeather = 1;
    }

    // Called from Main when the player sleeps. currentDay = the NEW day number.
    public void nextDay(int currentDay, List<Plot> plots) {

        // Every plot reacts to today's weather (plot numbers start at 1 for the player)
        for (int i = 0; i < plots.size(); i++) {
            plots.get(i).nextDay(currentWeather, dayInWeather, i + 1);
        }

        daysLeft = daysLeft - 1;   // one day of this weather is used up

        if (daysLeft <= 0) {
            pickNewWeather(currentDay);   // expired -> roll a new weather
        } else {
            dayInWeather = dayInWeather + 1;
        }

        if (currentDay == LAST_NORMAL_DAY + 1) {
            System.out.println("\n!! Extreme weather can now appear. Keep your crops healthy!");
        }
    }
}
