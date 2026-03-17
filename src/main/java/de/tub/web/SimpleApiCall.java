package de.tub.web;

import lombok.Cleanup;
import lombok.SneakyThrows;
import org.apache.hc.core5.net.URIBuilder;
import org.json.JSONArray;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class SimpleApiCall {

	@SneakyThrows
	public static void main(String[] args) {

		// Example Call to Worldbank API
		// If you want to use the Worldbank in your Homework, use a different API

		// we want this URI: https://api.worldbank.org/V2/country?incomeLevel=LIC&format=json
		URI uri = new URIBuilder()
				.setScheme("https")
				.setHost("api.worldbank.org")
				.setPath("V2/country")
				.addParameter("incomeLevel", "LIC")
				// It is way easier to work with JSON than with XML ==> get the JSON representation
				.addParameter("format", "json")
				.build();

		HttpRequest req = HttpRequest.newBuilder(uri)
		                             .GET()
		                             .build();

		@Cleanup
		HttpClient client = HttpClient.newHttpClient();

		HttpResponse<String> response = client.send(req, HttpResponse.BodyHandlers.ofString());

		System.out.println("Response: " + response);

		System.out.println("Raw JSON:");
		System.out.println(response.body());

		JSONArray arr = new JSONArray(response.body()); // Most APIs return JSONObject, not JSONArray

		System.out.println();
		System.out.println("First country: " + arr.getJSONArray(1).getJSONObject(0));
	}
}
