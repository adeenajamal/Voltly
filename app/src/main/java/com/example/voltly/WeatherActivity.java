
package com.example.voltly;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WeatherActivity extends AppCompatActivity {

    private EditText editLocation;
    private Button btnGetWeather;
    private ProgressBar weatherProgress;

    private TextView textWeatherStatus;
    private TextView textSelectedLocation;

    private LinearLayout layoutWeatherResults;
    private LinearLayout layoutForecast;
    private LinearLayout layoutRecommendations;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        editLocation = findViewById(R.id.editLocation);
        btnGetWeather = findViewById(R.id.btnGetWeather);
        weatherProgress = findViewById(R.id.weatherProgress);

        textWeatherStatus =
                findViewById(R.id.textWeatherStatus);

        textSelectedLocation =
                findViewById(R.id.textSelectedLocation);

        layoutWeatherResults =
                findViewById(R.id.layoutWeatherResults);

        layoutForecast =
                findViewById(R.id.layoutForecast);

        layoutRecommendations =
                findViewById(R.id.layoutRecommendations);

        btnGetWeather.setOnClickListener(v -> {

            String city = editLocation.getText()
                    .toString().trim();

            if (city.length() < 2) {
                editLocation.setError(
                        "Please enter a valid city name"
                );
                return;
            }

            searchLocation(city);
        });
    }

    private void searchLocation(String city) {

        setLoading(true);

        layoutWeatherResults.setVisibility(View.GONE);

        textWeatherStatus.setText(
                "Searching for your location..."
        );

        executor.execute(() -> {

            try {

                String encodedCity =
                        URLEncoder.encode(city, "UTF-8");

                String geocodingUrl =
                        "https://geocoding-api.open-meteo.com"
                                + "/v1/search?name=" + encodedCity
                                + "&count=5&language=en&format=json";

                JSONObject response = new JSONObject(
                        getApiResponse(geocodingUrl)
                );

                JSONArray results =
                        response.optJSONArray("results");

                if (results == null || results.length() == 0) {

                    runOnUiThread(() -> {
                        if (!isActivityAvailable()) return;

                        setLoading(false);

                        textWeatherStatus.setText(
                                "Location not found. "
                                        + "Try another city name."
                        );
                    });

                    return;
                }

                String[] names =
                        new String[results.length()];

                double[] latitudes =
                        new double[results.length()];

                double[] longitudes =
                        new double[results.length()];

                for (int i = 0; i < results.length(); i++) {

                    JSONObject location =
                            results.getJSONObject(i);

                    String name =
                            location.getString("name");

                    String state =
                            location.optString("admin1", "");

                    String country =
                            location.optString("country", "");

                    names[i] = name
                            + (state.isEmpty()
                            ? "" : ", " + state)
                            + (country.isEmpty()
                            ? "" : ", " + country);

                    latitudes[i] =
                            location.getDouble("latitude");

                    longitudes[i] =
                            location.getDouble("longitude");
                }

                runOnUiThread(() -> {

                    if (!isActivityAvailable()) return;

                    setLoading(false);

                    if (names.length == 1) {

                        fetchWeather(
                                names[0],
                                latitudes[0],
                                longitudes[0]
                        );

                    } else {

                        new AlertDialog.Builder(this)
                                .setTitle("Select Your Location")
                                .setItems(names, (dialog, which) -> {

                                    fetchWeather(
                                            names[which],
                                            latitudes[which],
                                            longitudes[which]
                                    );

                                })
                                .setNegativeButton(
                                        "Cancel",
                                        (dialog, which) ->
                                                textWeatherStatus.setText(
                                                        "Enter a city to try again."
                                                )
                                )
                                .setOnCancelListener(dialog ->
                                        textWeatherStatus.setText(
                                                "Enter a city to try again."
                                        )
                                )
                                .show();
                    }
                });

            } catch (Exception e) {

                showError();
            }
        });
    }

    private void fetchWeather(
            String locationName,
            double latitude,
            double longitude) {

        setLoading(true);

        textWeatherStatus.setText(
                "Retrieving weather forecast..."
        );

        executor.execute(() -> {

            try {

                String weatherUrl =
                        "https://api.open-meteo.com/v1/forecast"
                                + "?latitude=" + latitude
                                + "&longitude=" + longitude
                                + "&daily=weather_code,"
                                + "temperature_2m_max,"
                                + "temperature_2m_min,"
                                + "precipitation_probability_max"
                                + "&timezone=auto"
                                + "&forecast_days=3";

                JSONObject response = new JSONObject(
                        getApiResponse(weatherUrl)
                );

                JSONObject daily =
                        response.getJSONObject("daily");

                JSONArray dates =
                        daily.getJSONArray("time");

                JSONArray maxTemps =
                        daily.getJSONArray(
                                "temperature_2m_max"
                        );

                JSONArray minTemps =
                        daily.getJSONArray(
                                "temperature_2m_min"
                        );

                JSONArray rainProbabilities =
                        daily.getJSONArray(
                                "precipitation_probability_max"
                        );

                JSONArray weatherCodes =
                        daily.getJSONArray("weather_code");

                runOnUiThread(() -> {

                    if (!isActivityAvailable()) return;

                    setLoading(false);

                    layoutForecast.removeAllViews();
                    layoutRecommendations.removeAllViews();

                    textSelectedLocation.setText(locationName);

                    for (int i = 0; i < dates.length(); i++) {

                        String date =
                                dates.optString(i, "Unknown date");

                        double maxTemp =
                                maxTemps.optDouble(i, Double.NaN);

                        double minTemp =
                                minTemps.optDouble(i, Double.NaN);

                        int rainProbability =
                                rainProbabilities.optInt(i, -1);

                        int weatherCode =
                                weatherCodes.optInt(i, -1);

                        String condition =
                                getWeatherCondition(weatherCode);

                        String forecast =
                                condition
                                        + "\nMaximum temperature: "
                                        + formatTemperature(maxTemp)
                                        + "\nMinimum temperature: "
                                        + formatTemperature(minTemp)
                                        + "\nRain probability: "
                                        + (rainProbability < 0
                                        ? "Unavailable"
                                        : rainProbability + "%");

                        addCard(
                                layoutForecast,
                                date,
                                forecast
                        );

                        generateRecommendation(
                                date,
                                maxTemp,
                                rainProbability
                        );
                    }

                    textWeatherStatus.setText(
                            "Weather forecast updated successfully."
                    );

                    layoutWeatherResults.setVisibility(
                            View.VISIBLE
                    );
                });

            } catch (Exception e) {

                showError();
            }
        });
    }

    private void generateRecommendation(
            String date,
            double temperature,
            int rainProbability) {

        boolean rainy = rainProbability >= 70;

        boolean hot = !Double.isNaN(temperature)
                && temperature >= 33;

        if (rainy) {

            addCard(
                    layoutRecommendations,
                    "Rainy Weather - " + date,
                    "A high chance of rain is forecast. "
                            + "Consider planning laundry around "
                            + "drier days to reduce the need for "
                            + "an electric tumble dryer."
            );
        }

        if (hot) {

            addCard(
                    layoutRecommendations,
                    "Hot Weather - " + date,
                    "High temperatures may increase "
                            + "air-conditioning usage. Use fans "
                            + "when comfortable, close curtains "
                            + "during peak sunlight and choose "
                            + "energy-efficient cooling settings."
            );
        }

        if (!rainy && !hot) {

            if (rainProbability < 0
                    || Double.isNaN(temperature)) {

                addCard(
                        layoutRecommendations,
                        "General Energy Advice - " + date,
                        "Some forecast data is unavailable. "
                                + "Continue practicing energy-saving habits."
                );

            } else if (rainProbability <= 30) {

                addCard(
                        layoutRecommendations,
                        "Lower Rain Chance - " + date,
                        "Consider drying clothes naturally "
                                + "if local conditions permit. "
                                + "Use natural daylight and ventilation "
                                + "when comfortable."
                );

            } else {

                addCard(
                        layoutRecommendations,
                        "Energy Saving Advice - " + date,
                        "Weather conditions may vary. "
                                + "Check the forecast before doing "
                                + "laundry and avoid unnecessary "
                                + "appliance usage."
                );
            }
        }
    }

    private String getWeatherCondition(int code) {

        if (code == 0) return "Clear sky";

        if (code == 1) return "Mainly clear";

        if (code == 2) return "Partly cloudy";

        if (code == 3) return "Overcast";

        if (code == 45 || code == 48)
            return "Foggy";

        if (code >= 51 && code <= 57)
            return "Drizzle";

        if (code >= 61 && code <= 67)
            return "Rain";

        if (code >= 71 && code <= 77)
            return "Snow";

        if (code >= 80 && code <= 82)
            return "Rain showers";

        if (code == 85 || code == 86)
            return "Snow showers";

        if (code >= 95 && code <= 99)
            return "Thunderstorm";

        return "Weather condition unavailable";
    }

    private String formatTemperature(double value) {

        if (Double.isNaN(value)) {
            return "Unavailable";
        }

        return String.format(
                Locale.US,
                "%.1f °C",
                value
        );
    }

    private void addCard(
            LinearLayout container,
            String title,
            String description) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setBackgroundResource(
                R.drawable.rounded_card
        );

        card.setPadding(
                dp(18), dp(18), dp(18), dp(18)
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(12));

        card.setLayoutParams(params);

        TextView titleView = new TextView(this);

        titleView.setText(title);

        titleView.setTextSize(17);

        titleView.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        titleView.setTextColor(
                ContextCompat.getColor(
                        this,
                        R.color.voltly_dark
                )
        );

        TextView descriptionView = new TextView(this);

        descriptionView.setText(description);

        descriptionView.setTextSize(14);

        descriptionView.setPadding(0, dp(8), 0, 0);

        descriptionView.setLineSpacing(dp(4), 1.0f);

        descriptionView.setTextColor(
                ContextCompat.getColor(
                        this,
                        R.color.voltly_dark
                )
        );

        card.addView(titleView);
        card.addView(descriptionView);

        container.addView(card);
    }

    private String getApiResponse(String urlString)
            throws Exception {

        HttpURLConnection connection =
                (HttpURLConnection)
                        new URL(urlString).openConnection();

        try {

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            int responseCode =
                    connection.getResponseCode();

            if (responseCode != 200) {

                throw new Exception(
                        "HTTP Error: " + responseCode
                );
            }

            StringBuilder response =
                    new StringBuilder();

            try (BufferedReader reader =
                         new BufferedReader(
                                 new InputStreamReader(
                                         connection.getInputStream(),
                                         "UTF-8"
                                 )
                         )) {

                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
            }

            return response.toString();

        } finally {

            connection.disconnect();
        }
    }

    private void setLoading(boolean loading) {

        weatherProgress.setVisibility(
                loading ? View.VISIBLE : View.GONE
        );

        btnGetWeather.setEnabled(!loading);
        editLocation.setEnabled(!loading);
    }

    private void showError() {

        runOnUiThread(() -> {

            if (!isActivityAvailable()) return;

            setLoading(false);

            layoutWeatherResults.setVisibility(View.GONE);

            textWeatherStatus.setText(
                    "Unable to retrieve weather data. "
                            + "Please check your internet connection "
                            + "and try again."
            );
        });
    }

    private boolean isActivityAvailable() {
        return !isFinishing() && !isDestroyed();
    }

    private int dp(int value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    @Override
    protected void onDestroy() {

        executor.shutdownNow();

        super.onDestroy();
    }
}
