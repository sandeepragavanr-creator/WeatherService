package com.example.weather;


import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@Component
public class WeatherService {

    @Autowired
    private static TwilioClient twilioClient;

    private static final String API_KEY = ""; // API Key for Open Weather API
    private static final String BASE_URL = "http://api.openweathermap.org/data/2.5/";

    static String weatherCondition;

    String city = "Dubai";


    public String weather(){
        String jsonResponse = makeHttpRequest(getWeatherUrl(city));
        parseJsonResponse(jsonResponse);
        return weatherCondition;
    }

    public static String sendSms(String phoneNumber, String message) {
        SmsRequest smsRequest = new SmsRequest(phoneNumber, message);
        return twilioClient.sendSms(smsRequest);
    }

    private static URL getWeatherUrl(String city) {
        try {
            return new URL(BASE_URL + "weather?q=" + city + "&units=metric&appid=" + API_KEY);
        } catch (MalformedURLException e) {
            System.err.println("Invalid URL: " + e.getMessage());
            return null;
        }
    }

    private  String makeHttpRequest(URL url) {
        if (url == null) return null;

        try {
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");

            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                System.err.println("Failed to get weather data. Response code: " + responseCode);
                return null;
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuffer response = new StringBuffer();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            return response.toString();
        } catch (IOException e) {
            System.err.println("Error making HTTP request: " + e.getMessage());
            return null;
        }
    }

    private static void parseJsonResponse(String jsonResponse) {
        if (jsonResponse == null) return;

        try {
            JSONObject jsonObject = new JSONObject(jsonResponse);
            double temp = jsonObject.getJSONObject("main").getDouble("temp");
            int humidity = jsonObject.getJSONObject("main").getInt("humidity");
            weatherCondition = jsonObject.getJSONArray("weather").getJSONObject(0).getString("description");


            System.out.println("Temperature: " + temp + "°C");
            System.out.println("Humidity: " + humidity + "%");
            System.out.println("Condition: " + weatherCondition);
            String msg = "It is" + weatherCondition + "please take care";
            if(weatherCondition.equalsIgnoreCase("Rainy")){
                sendSms("+91984XXXXXXX", msg);
            }
        } catch (JSONException e) {
            System.err.println("Error parsing JSON: " + e.getMessage());
        }
    }
}