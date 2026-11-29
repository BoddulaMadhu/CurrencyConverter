import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class CurrencyConverter {
    private static final String API_URL = "https://api.exchangerate-api.com/v4/latest/";
    private final HttpClient httpClient;

    public CurrencyConverter() {
        this.httpClient = HttpClient.newHttpClient();
    }

    public ExchangeRateResponse getExchangeRates(String baseCurrency) throws Exception {
        String url = API_URL + baseCurrency;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new Exception("Failed to fetch exchange rates. Status code: " + response.statusCode());
        }

        JsonObject jsonObject = JsonParser.parseString(response.body()).getAsJsonObject();
        String base = jsonObject.get("base").getAsString();
        long timestamp = jsonObject.get("time_last_updated").getAsLong();
        JsonObject rates = jsonObject.getAsJsonObject("rates");

        return new ExchangeRateResponse(base, timestamp, rates);
    }

    public static class ExchangeRateResponse {
        public final String base;
        public final long timestamp;
        public final JsonObject rates;

        public ExchangeRateResponse(String base, long timestamp, JsonObject rates) {
            this.base = base;
            this.timestamp = timestamp;
            this.rates = rates;
        }
    }
}