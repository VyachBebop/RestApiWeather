package com.example.restapiweather.model;

import java.util.List;

public class WeatherApiResponse {

    public String name;
    public Main main;
    public List<Weather> weather;
    public Wind wind;

    public static class Main {
        public double temp;
        public int humidity;
        public int pressure;
    }

    public static class Weather {
        public String description;
        public String icon;
    }

    public static class Wind {
        public double speed;
    }
    //3d39b6317b62452b81bc02fd704c87a4
}
