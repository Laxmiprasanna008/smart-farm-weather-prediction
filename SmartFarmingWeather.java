import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class SmartFarmingWeather {

    private static final String API_KEY = "b5553f2f1db732621894e9b04e55e0bf";  // Your API Key
    private static final String CITY = "Hyderabad";

    public static void main(String[] args) {
        try {
            System.out.println("Fetching real-time weather for: " + CITY);
            WeatherData weather = fetchWeather(CITY);

            System.out.println("\n----- Current Weather -----");
            System.out.println("Temperature: " + weather.temp + "°C");
            System.out.println("Humidity: " + weather.humidity + "%");
            System.out.println("Pressure: " + weather.pressure + " hPa");
            System.out.println("Wind Speed: " + weather.windSpeed + " m/s");
            System.out.println("Condition: " + weather.condition);

            System.out.println("\n----- Smart Farming Recommendation -----");
            System.out.println(recommend(weather.temp, weather.humidity));

        } catch (Exception e) {
            System.err.println("Error fetching weather: " + e.getMessage());
        }
    }

    public static WeatherData fetchWeather(String city) throws Exception {
        String urlStr = "https://api.openweathermap.org/data/2.5/weather?q="
                + city + "&appid=" + API_KEY + "&units=metric";

        URL url = new URL(urlStr);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuilder content = new StringBuilder();
        while ((inputLine = in.readLine()) != null) {
            content.append(inputLine);
        }
        in.close();
        con.disconnect();

        JsonObject json = JsonParser.parseString(content.toString()).getAsJsonObject();
        JsonObject main = json.getAsJsonObject("main");
        double temp = main.get("temp").getAsDouble();
        double humidity = main.get("humidity").getAsDouble();
        double pressure = main.get("pressure").getAsDouble();
        double wind = json.getAsJsonObject("wind").get("speed").getAsDouble();
        String condition = json.getAsJsonArray("weather").get(0).getAsJsonObject()
                .get("description").getAsString();

        return new WeatherData(temp, humidity, pressure, wind, condition);
    }

    public static String recommend(double temp, double humidity) {
        if (temp > 35) return "High temperature — Increase irrigation.";
        if (temp < 15) return "Low temperature — Protect crops from cold.";
        if (humidity < 30) return "Low humidity — Water crops immediately.";
        if (humidity > 70) return "High humidity — Risk of fungal diseases.";
        return "Moderate conditions — Light irrigation recommended.";
    }
}

class WeatherData {
    double temp, humidity, pressure, windSpeed;
    String condition;

    WeatherData(double t, double h, double p, double w, String c) {
        temp = t;
        humidity = h;
        pressure = p;
        windSpeed = w;
        condition = c;
    }
}
