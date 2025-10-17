package com.example.weather_app_j;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText; // Changed from TextView to EditText for user input
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

// PROBLEM 1 FIX: Removed the 'static' keyword.
public class MainActivity extends AppCompatActivity {

    // It's better practice to use EditText for user input.
    EditText cityName;
    Button searchButton; // Renamed to avoid confusion
    TextView show;
    String url;

    // The inner class doesn't need to be static if it updates UI elements of the outer class.
    class getWeather extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... urls) {
            StringBuilder result = new StringBuilder();
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.connect();

                InputStream inputStream = urlConnection.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

                String line = "";
                while ((line = reader.readLine()) != null) {
                    result.append(line).append("\n");
                }
                return result.toString();
            } catch (Exception e) {
                e.printStackTrace();
                // Return null if an exception occurs
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            // PROBLEM 4 FIX: All UI updates and result processing happen here.
            if (result == null) {
                show.setText("Invalid City Name or Network Error.");
                return;
            }
            try {
                JSONObject jsonObject = new JSONObject(result);
                // Check if the city was found
                if (jsonObject.has("main")) {
                    String weatherInfo = jsonObject.getString("main");
                    weatherInfo = weatherInfo.replace("temp", "Temperature");
                    weatherInfo = weatherInfo.replace("feels_like", "Feels Like");
                    weatherInfo = weatherInfo.replace("temp_min", "Minimum Temperature");
                    weatherInfo = weatherInfo.replace("temp_max", "Maximum Temperature");
                    weatherInfo = weatherInfo.replace("humidity", "Humidity");
                    weatherInfo = weatherInfo.replace("pressure", "Pressure");
                    weatherInfo = weatherInfo.replace("{", "");
                    weatherInfo = weatherInfo.replace("}", "");
                    weatherInfo = weatherInfo.replace(",", "\n");
                    weatherInfo = weatherInfo.replace(":", " : ");
                    show.setText(weatherInfo);
                } else {
                    show.setText("Invalid City Name.");
                }

            } catch (JSONException e) {
                e.printStackTrace();
                show.setText("Error parsing weather data.");
            }
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // PROBLEM 2 & 3 FIX: Initialize all views correctly from the content view.
        // Assuming R.id.cityName is an EditText in your layout.
        cityName = findViewById(R.id.cityName);
        // Renamed variable to searchButton to be more descriptive and avoid shadowing.
        searchButton = findViewById(R.id.search);
        // Assuming R.id.weather is a TextView in your layout for showing results.
        show = findViewById(R.id.weather);

        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String city = cityName.getText().toString();

                // It's good practice to check if the input is empty
                if (!city.isEmpty()) {
                    url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=8294ab847d84321b0dd3a6dd6b81b25c&units=metric"; // Added units=metric for Celsius

                    // PROBLEM 4 & 5 FIX: Create an instance and execute it without calling .get()
                    getWeather task = new getWeather();
                    task.execute(url);
                } else {
                    Toast.makeText(MainActivity.this, "Please enter a city name.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
