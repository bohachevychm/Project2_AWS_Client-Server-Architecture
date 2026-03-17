package de.tub.webimpl;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

import static java.lang.Double.parseDouble;

public class Weather_Now {

    static String Open_Weather_API_Key = "196aa71625b8892e4e39cbe9eef383e2";

    public static void main(String[] args) throws Exception {
        System.out.println("Welcome to Weather Now App!");
        while(true) {
            int operation = get_operation();
            switch(operation) {
                case 0:
                    System.out.println("Invalid operation, please enter operation between 1 and 3");
                    break;
                    case 1:
                        int on = 1;
                        while (on == 1) {
                            String[] currentlatlon = get_current_lat_lon();
                            if (currentlatlon != null) {
                                System.out.println("Current weather in " + currentlatlon[2] + " is:");
                                get_weather_lat_lon(parseDouble(currentlatlon[0]), parseDouble(currentlatlon[1]));
                            }else{
                                System.out.println(" An error occurred, please try again");
                            }
                            System.out.println("Please choose an option:");
                            System.out.println("1. Update weather");
                            System.out.println("2. Exit to main menu");
                            Scanner scanner = new Scanner(System.in);
                            String option = scanner.nextLine();
                            switch(option) {
                                case "1":
                                    break;
                                    case "2":
                                        on = 0;
                                        break;
                                        default:
                                            System.out.println("Invalid option, please try again");
                            }

                        }
                        break;
                case 2:
                    int on2 = 1;
                    Scanner scanner = new Scanner(System.in);
                    System.out.println("Please enter the name of the city you're interested in");
                    String city = scanner.nextLine();
                    while (on2 == 1) {
                        double [] currentlatlon = get_city_lat_lon(city);
                        if (currentlatlon != null) {
                            System.out.println("Current weather in " + city + " is:");
                            get_weather_lat_lon(currentlatlon[0], currentlatlon[1]);
                        }else{
                            System.out.println(" An error occurred, please try again");
                        }
                        System.out.println("Please choose an option:");
                        System.out.println("1. Update weather");
                        System.out.println("2. Exit to main menu");
                        String option = scanner.nextLine();
                        switch(option) {
                            case "1":
                                break;
                            case "2":
                                on2 = 0;
                                break;
                                default:
                                    System.out.println("Invalid option, please try again");
                                    break;

                        }
                    }
                    break;
                    case 3:
                        System.exit(0);
                        break;
                        default:
                            System.out.println("Invalid operation, please try again");
            }
        }

    }
    public static int get_operation(){
        Scanner scanner = new Scanner(System.in);
        int operation = 0;
        System.out.println("Please choose an option");
        System.out.println("1. Weather at a current location");
        System.out.println("2. Weather at a chosen location");
        System.out.println("3. Exit");

        switch(scanner.nextLine()){
            case "1" ->  operation = 1;
            case "2" -> operation = 2;
            case "3" -> operation = 3;
            default -> System.out.println("Invalid option");
        }
        return operation;
    }

    public static String extractFromAPI(String key, HttpResponse<String> response) {
        String body = response.body();

        String quotedKey = "\"" + key + "\":\"";
        int start = body.indexOf(quotedKey);
        if (start != -1) {
            start += quotedKey.length();
            int end = body.indexOf("\"", start);
            String res = body.substring(start, end);
            //System.out.println(key + ": " + res);
            return res;
        }

        String numericKey = "\"" + key + "\":";
        start = body.indexOf(numericKey);
        if (start != -1) {
            start += numericKey.length();
            int end = start;
            while (end < body.length() &&
                    (Character.isDigit(body.charAt(end)) || body.charAt(end) == '.' || body.charAt(end) == '-')) {
                end++;
            }
            String res = body.substring(start, end);
            //System.out.println(key + ": " + res);
            return res;
        }

        //System.out.println(key + " not found in response.");
        return null;
    }

    public static void get_weather_lat_lon(double lat, double lon) throws IOException, InterruptedException, URISyntaxException {

            String url = String.format(
                    "https://api.openweathermap.org/data/2.5/weather?lat=%f&lon=%f&appid=%s&units=metric",
                    lat, lon, Open_Weather_API_Key);

            HttpClient client2 = HttpClient.newHttpClient();
            HttpRequest request2 = HttpRequest.newBuilder()
                    .uri(new URI(url))
                    .GET()
                    .build();

            HttpResponse response2 = client2.send(request2, HttpResponse.BodyHandlers.ofString());

            //System.out.println("Status code: " + response2.statusCode());
            if (response2.statusCode() == 200) {
                String weather = extractFromAPI("description", response2);
                double temp = parseDouble(extractFromAPI("temp", response2));
                double feels_like = parseDouble(extractFromAPI("feels_like", response2));

                //System.out.println("Body:\n" + response2.body());

                //System.out.println(city);
                System.out.print(weather + " with temperature ");
                System.out.print(temp + "° that feels like ");
                System.out.println(feels_like + "°");
                System.out.println();
            }else{
                System.out.println(response2.statusCode() + " sorry but an error occurred");
            }

        }

        public static String[] get_current_lat_lon() throws IOException, InterruptedException, URISyntaxException {

            HttpClient client1 = HttpClient.newHttpClient();

            URI uri1 = new URI("http://ip-api.com/json/");

            HttpRequest request1 = HttpRequest.newBuilder()
                    .uri(uri1)
                    .GET()
                    .build();

            HttpResponse<String> response1 = client1.send(request1, HttpResponse.BodyHandlers.ofString());

            //System.out.println("Status code: " + response1.statusCode());
            //System.out.println("Body:\n" + response1.body());

            String lat = extractFromAPI("lat", response1);
            String lon = extractFromAPI("lon", response1);

            String [] response = new String[3];
            if (lat != null && lon != null) {
                response[0] = lat;
                response[1] = lon;
                response[2] = extractFromAPI("city", response1);
                return response;
            }
            return null;
        }

        public static double[] get_city_lat_lon(String city) throws URISyntaxException, IOException, InterruptedException {

            String url = String.format(
                    "https://api.openweathermap.org/geo/1.0/direct?q=%s&limit=1&appid=%s",
                    city, Open_Weather_API_Key);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(url))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                //System.out.println("Response:\n" + response.body());
                double[] response2 = new double[2];

                String lat = extractFromAPI("lat", response);
                String lon = extractFromAPI("lon", response);

                if (lat != null && lon != null) {
                    response2[0] = parseDouble(lat);
                    response2[1] = parseDouble(lon);
                    return response2;


                } else {
                    System.out.println("City not found");
                }
            }
            return null;
        }
    }




