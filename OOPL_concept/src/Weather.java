

import java.util.*;
import java.net.*;
import java.io.*;
import org.json.*;

public class Weather {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter City: ");
        String city = sc.nextLine().trim();
        String apiKey = "ed5c8fa90f38ad7a00b1d15ffdb4d605"; // 🔑 Replace with your key
        String urlStr = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + apiKey + "&units=metric";

        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder res = new StringBuilder();
            for (String line; (line = br.readLine()) != null; ) res.append(line);

            JSONObject json = new JSONObject(res.toString());
            JSONObject main = json.getJSONObject("main");
            double temp = main.getDouble("temp");
            int hum = main.getInt("humidity");
            String cond = json.getJSONArray("weather").getJSONObject(0).getString("description");

            System.out.printf("\n🌤 %s Weather:\nTemp: %.1f°C\nHumidity: %d%%\nCondition: %s\n", city, temp, hum, cond);

        } catch (Exception e) {
            System.out.println("⚠️ Error: " + e.getMessage());
        }
    }
}
