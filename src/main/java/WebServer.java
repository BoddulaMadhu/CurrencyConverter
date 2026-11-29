import com.google.gson.Gson;
import com.google.gson.JsonObject;
import spark.Request;
import spark.Response;
import static spark.Spark.*;

import java.util.HashMap;
import java.util.Map;

public class WebServer {
    private static final CurrencyConverter converter = new CurrencyConverter();
    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        port(5000);

        staticFiles.location("/public");

        after((req, res) -> {
            res.header("Access-Control-Allow-Origin", "*");
            res.header("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            res.header("Access-Control-Allow-Headers", "Content-Type");
        });

        get("/api/currencies", (req, res) -> getCurrencies(req, res));

        get("/api/convert", (req, res) -> convert(req, res));

        get("/api/rates/:base", (req, res) -> getRates(req, res));

        System.out.println("Currency Converter Web Server running on http://localhost:5000");
    }

    private static String getCurrencies(Request req, Response res) {
        res.type("application/json");

        Map<String, String> currencies = new HashMap<>();
        currencies.put("USD", "US Dollar ($) ");
        currencies.put("FR", "France - Euro (€)");
        currencies.put("INR", "Indian Rupee (₹)");
        currencies.put("DE", "Germany - Euro (€)");
        currencies.put("IT", "Italy - Euro (€)");
        currencies.put("NPR", "Nepalese Rupee (Rs.)");
        currencies.put("ES", "Spain - Euro (€)");
        currencies.put("UK", "United Kingdom - British Pound (£)");
        currencies.put("JPY", "Japanese Yen (¥)");
        currencies.put("CNY", "Chinese Yuan (¥)");
        currencies.put("AUD", "Australian Dollar (A$)");
        currencies.put("CAD", "Canadian Dollar (C$)");
        currencies.put("CHF", "Swiss Franc (CHF)");
        currencies.put("MXN", "Mexican Peso (MX$)");
        currencies.put("BRL", "Brazilian Real (R$)");
        currencies.put("KRW", "South Korean Won (₩)");
        currencies.put("RUB", "Russian Ruble (₽)");
        currencies.put("ZAR", "South African Rand (R)");
        currencies.put("SGD", "Singapore Dollar (S$)");


        return gson.toJson(currencies);
    }

    private static String convert(Request req, Response res) {
        res.type("application/json");

        try {
            String from = req.queryParams("from");
            String to = req.queryParams("to");
            String amountStr = req.queryParams("amount");

            if (from == null || to == null || amountStr == null) {
                res.status(400);
                return gson.toJson(Map.of("error", "Missing required parameters: from, to, amount"));
            }

            double amount = Double.parseDouble(amountStr);

            if (amount <= 0) {
                res.status(400);
                return gson.toJson(Map.of("error", "Amount must be greater than 0"));
            }

            CurrencyConverter.ExchangeRateResponse rateResponse = converter.getExchangeRates(from.toUpperCase());

            if (!rateResponse.rates.has(to.toUpperCase())) {
                res.status(404);
                return gson.toJson(Map.of("error", "Currency " + to + " not found"));
            }

            double rate = rateResponse.rates.get(to.toUpperCase()).getAsDouble();
            double result = amount * rate;

            Map<String, Object> response = new HashMap<>();
            response.put("from", from.toUpperCase());
            response.put("to", to.toUpperCase());
            response.put("amount", amount);
            response.put("result", result);
            response.put("rate", rate);
            response.put("timestamp", rateResponse.timestamp);

            return gson.toJson(response);

        } catch (NumberFormatException e) {
            res.status(400);
            return gson.toJson(Map.of("error", "Invalid amount format"));
        } catch (Exception e) {
            res.status(500);
            return gson.toJson(Map.of("error", e.getMessage()));
        }
    }

    private static String getRates(Request req, Response res) {
        res.type("application/json");

        try {
            String base = req.params(":base");
            CurrencyConverter.ExchangeRateResponse rateResponse = converter.getExchangeRates(base.toUpperCase());

            Map<String, Object> response = new HashMap<>();
            response.put("base", rateResponse.base);
            response.put("timestamp", rateResponse.timestamp);
            response.put("rates", rateResponse.rates);

            return gson.toJson(response);

        } catch (Exception e) {
            res.status(500);
            return gson.toJson(Map.of("error", e.getMessage()));
        }
    }
}
