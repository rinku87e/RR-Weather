package com.rrweather;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.Context;
import org.json.JSONObject;
import org.json.JSONArray;
import java.net.URL;
import java.net.HttpURLConnection;
import java.util.Locale;

public class MainActivity extends Activity {

    LinearLayout root, content, forecastList, stats;
    TextView temperature, condition, locationText, details;
    double lat = 26.1445, lon = 91.7362;
    final int BLUE = Color.rgb(55, 145, 255);
    final int WHITE = Color.WHITE;
    final int MUTED = Color.rgb(165, 180, 205);

    int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density);
    }

    GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        c.setBackground(bg(Color.rgb(20, 32, 52), 20));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            -1, -2);
        p.setMargins(0, dp(10), 0, dp(10));
        root.addView(c, p);
        return c;
    }

    void space(LinearLayout box, int height) {
        View v = new View(this);
        box.addView(v, new LinearLayout.LayoutParams(1, dp(height)));
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(Color.rgb(8, 15, 29));
        getWindow().setNavigationBarColor(Color.rgb(8, 15, 29));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(20));
        root.setBackgroundColor(Color.rgb(8, 15, 29));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);
        setContentView(scroll);

        TextView brand = text("Rinku", 25, WHITE, true);
        root.addView(brand);
        TextView subtitle = text("WEATHER • LIVE FORECAST", 11, BLUE, true);
        root.addView(subtitle);

        space(root, 28);

        locationText = text("📍 Finding your location...", 15, MUTED, false);
        root.addView(locationText);

        temperature = text("--°", 76, WHITE, true);
        root.addView(temperature);

        condition = text("Loading weather...", 20, WHITE, true);
        root.addView(condition);

        details = text("Feels like --°", 14, MUTED, false);
        root.addView(details);

        space(root, 15);

        LinearLayout current = card();
        current.addView(text("TODAY'S WEATHER", 12, BLUE, true));
        space(current, 12);

        stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        current.addView(stats);

        addStat(stats, "💧", "Humidity", "--%");
        addStat(stats, "💨", "Wind", "-- km/h");
        addStat(stats, "🌧", "Rain", "-- mm");

        LinearLayout forecast = card();
        forecast.addView(text("16-DAY FORECAST", 16, WHITE, true));
        space(forecast, 10);
        forecastList = forecast;

        Button refresh = new Button(this);
        refresh.setText("↻  Refresh Weather");
        refresh.setTextColor(WHITE);
        refresh.setBackground(bg(Color.rgb(35, 105, 210), 16));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
            -1, dp(52));
        rp.setMargins(0, dp(12), 0, dp(15));
        root.addView(refresh, rp);
        refresh.setOnClickListener(v -> getWeather());

        TextView footer = text("Made with ♥ by Rinku", 12, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);

        if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            }, 101);
        } else {
            updateLocation();
        }

        getWeather();
    }

    void addStat(LinearLayout row, String icon, String name, String value) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        row.addView(item, new LinearLayout.LayoutParams(0, -2, 1));

        item.addView(text(icon, 23, WHITE, false));
        item.addView(text(name, 11, MUTED, false));

        TextView val = text(value, 14, WHITE, true);
        item.addView(val);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
        String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 101 && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            updateLocation();
        }
    }

    void updateLocation() {
        try {
            if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) return;

            LocationManager lm = (LocationManager)
                getSystemService(Context.LOCATION_SERVICE);

            Location best = null;
            for (String provider : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(provider);
                if (l != null && (best == null ||
                        l.getAccuracy() < best.getAccuracy())) {
                    best = l;
                }
            }

            if (best != null) {
                lat = best.getLatitude();
                lon = best.getLongitude();
            }
        } catch (Exception ignored) {}

        getWeather();
    }

    String description(int code) {
        if (code == 0) return "Clear Sky ☀️";
        if (code <= 3) return "Partly Cloudy ☁️";
        if (code <= 48) return "Foggy 🌫️";
        if (code <= 57) return "Drizzle 🌦️";
        if (code <= 67) return "Rainy 🌧️";
        if (code <= 77) return "Snowy ❄️";
        if (code <= 82) return "Rain Showers 🌧️";
        if (code <= 86) return "Snow Showers ❄️";
        return "Thunderstorm ⛈️";
    }

    void getWeather() {
        condition.setText("Updating weather...");
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                String address = "https://api.open-meteo.com/v1/forecast"
                    + "?latitude=" + lat
                    + "&longitude=" + lon
                    + "&current=temperature_2m,relative_humidity_2m,"
                    + "apparent_temperature,precipitation,weather_code,"
            + "wind_speed_10m"
            + "&hourly=temperature_2m,precipitation_probability,weather_code"
                    + "&daily=weather_code,temperature_2m_max,"
                    + "temperature_2m_min&timezone=auto&forecast_days=16";

                conn = (HttpURLConnection)new URL(address).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                JSONObject data = new JSONObject(
                    new String(conn.getInputStream().readAllBytes(), "UTF-8"));

                JSONObject now = data.getJSONObject("current");
                JSONObject daily = data.getJSONObject("daily");
            JSONObject hourly = data.getJSONObject("hourly");

                int temp = (int)Math.round(now.getDouble("temperature_2m"));
                int feels = (int)Math.round(now.getDouble("apparent_temperature"));
                int humidity = now.getInt("relative_humidity_2m");
                int wind = (int)Math.round(now.getDouble("wind_speed_10m"));
                double rain = now.getDouble("precipitation");
                int code = now.getInt("weather_code");

                JSONArray max = daily.getJSONArray("temperature_2m_max");
                JSONArray min = daily.getJSONArray("temperature_2m_min");
                JSONArray codes = daily.getJSONArray("weather_code");
                JSONArray dates = daily.getJSONArray("time");
            JSONArray hours = hourly.getJSONArray("time");
            JSONArray hourlyTemps = hourly.getJSONArray("temperature_2m");
            JSONArray rainChance = hourly.getJSONArray("precipitation_probability");

                runOnUiThread(() -> {
                    temperature.setText(temp + "°");
                    condition.setText(description(code));
                    details.setText("Feels like " + feels + "°");
                    locationText.setText("📍 " +
                        String.format(Locale.US, "%.2f, %.2f", lat, lon));


                    for (int i = 0; i < 3; i++) {
                        LinearLayout item = (LinearLayout)stats.getChildAt(i);
                        ((TextView)item.getChildAt(2)).setText(
                            i == 0 ? humidity + "%" :
                            i == 1 ? wind + " km/h" :
                            rain + " mm");
                    }

                    while (forecastList.getChildCount() > 2) {
                        forecastList.removeViewAt(2);
                    }

                    for (int i = 0; i < dates.length(); i++) {
                        LinearLayout line = new LinearLayout(this);
                        line.setGravity(Gravity.CENTER_VERTICAL);
                        line.setPadding(0, dp(9), 0, dp(9));

                        TextView day = text(
                            i == 0 ? "Today" : dates.optString(i),
                            13, WHITE, false);
                        line.addView(day, new LinearLayout.LayoutParams(0, -2, 1));

                        line.addView(text(description(codes.optInt(i)),
                            12, MUTED, false));

                        TextView degrees = text(
                            "   " + (int)max.optDouble(i) + "° / "
                            + (int)min.optDouble(i) + "°",
                            13, WHITE, true);
                        line.addView(degrees);

                        forecastList.addView(line);
                    }

        LinearLayout hourlyCard = new LinearLayout(this);
        hourlyCard.setOrientation(LinearLayout.VERTICAL);
        hourlyCard.setPadding(dp(18), dp(16), dp(18), dp(16));
        hourlyCard.setBackground(bg(Color.rgb(20, 32, 52), 20));
        LinearLayout.LayoutParams hourlyParams =
            new LinearLayout.LayoutParams(-1, -2);
        hourlyParams.setMargins(0, dp(10), 0, dp(10));
        hourlyCard.addView(text("24-HOUR FORECAST", 16, WHITE, true));
        space(hourlyCard, 12);

        HorizontalScrollView hourlyScroll = new HorizontalScrollView(this);
        hourlyScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout hourlyRow = new LinearLayout(this);
        hourlyRow.setOrientation(LinearLayout.HORIZONTAL);

        for (int h = 0; h < Math.min(24, hours.length()); h++) {
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(12), dp(12), dp(12), dp(12));
            item.setBackground(bg(Color.rgb(35, 48, 65), 14));

            String hourLabel = hours.optString(h);
            if (hourLabel.length() >= 16)
                hourLabel = hourLabel.substring(11, 16);

            item.addView(text(hourLabel, 12, MUTED, false));
            space(item, 8);
            item.addView(text(Math.round(hourlyTemps.optDouble(h)) + "°", 18, WHITE, true));
            space(item, 8);
            item.addView(text(rainChance.optInt(h) + "% rain", 11, BLUE, false));

            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(90), -2);
            ip.setMargins(0, 0, dp(8), 0);
            hourlyRow.addView(item, ip);
        }

        hourlyScroll.addView(hourlyRow);
        hourlyCard.addView(hourlyScroll);
        root.addView(hourlyCard, Math.max(0, root.getChildCount() - 2));
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                    condition.setText("Weather unavailable. Tap Refresh."));
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }
}
