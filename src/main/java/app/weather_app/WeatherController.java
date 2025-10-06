package app.weather_app;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;

public class WeatherController {

    // FXML привязки:
    @FXML
    private TextField city;

    @FXML
    private Button getData;

    @FXML
    private Label getFeels;

    @FXML
    private Label getMax;

    @FXML
    private Label getMin;

    @FXML
    private Label getPressure;

    @FXML
    private Label getTemp;

    @FXML
    void getData() {
        String userCity = city.getText().trim();
        if (userCity.isEmpty() || userCity.equalsIgnoreCase("ENTER CITY...")) {
            getTemp.setText("Введите город!");
            return;
        }
        String apiKey = "3f54a76b2139d10a2c6b8f956d33b2ad";
        String apiUrl = String.format(
                "http://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric",
                userCity, apiKey
        );

        String output = getUrlContent(apiUrl);

        if (!output.isEmpty()) {
            parseWeatherData(output);
        } else {
            getTemp.setText("Город не");
            getFeels.setText("найден или");
            getMin.setText("ошибка");
            getMax.setText("API");
            getPressure.setText("-");
        }
    }

    private String getUrlContent(String urlAddress) {
        StringBuffer content = new StringBuffer();

        try {
            URL url = new URL(urlAddress);
            URLConnection urlConn = url.openConnection();

            // Автоматическое закрытие ресурсов с try-with-resources
            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(urlConn.getInputStream()))) {
                String line;
                while((line = bufferedReader.readLine()) != null) {
                    content.append(line);
                }
            }
        } catch(Exception e) {
            System.out.println("Ошибка при подключении к API или неверный город. Детали: " + e.getMessage());
            return "";
        }
        return content.toString();
    }
    private void parseWeatherData(String jsonResponse) {
        JSONObject obj = new JSONObject(jsonResponse);
        JSONObject main = obj.getJSONObject("main");
        getTemp.setText(String.format("%.0f °C", main.getDouble("temp")));
        getFeels.setText(String.format("%.0f °C", main.getDouble("feels_like")));
        getMin.setText(String.format("%.0f °C", main.getDouble("temp_min")));
        getMax.setText(String.format("%.0f °C", main.getDouble("temp_max")));
        // OpenWeatherMap возвращает давление в hPa, его можно оставить как есть
        getPressure.setText(String.valueOf(main.getInt("pressure")));
    }
}
