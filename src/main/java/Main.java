
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

class Main {
    private static final List<String> POPULAR_CURRENCIES = Arrays.asList(
            "USD", "EUR", "GBP", "JPY", "CNY", "AUD", "CAD", "CHF", "INR", "MXN"
    );

    public static void main(String[] args) {
        CurrencyConverter converter = new CurrencyConverter();

        System.out.println("===================================");
        System.out.println("  Real-Time Currency Converter");
        System.out.println("===================================\n");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                try {
                    System.out.println("Popular currencies: " + String.join(", ", POPULAR_CURRENCIES));
                    System.out.println();

                    System.out.print("Enter source currency (e.g., USD) or 'exit' to quit: ");
                    String fromCurrency = scanner.nextLine().trim().toUpperCase();

                    if (fromCurrency.equals("EXIT")) {
                        System.out.println("Thank you for using Currency Converter!");
                        break;
                    }

                    if (fromCurrency.isEmpty()) {
                        System.out.println("Error: Currency cannot be empty.\n");
                        continue;
                    }

                    System.out.print("Enter target currency (e.g., EUR): ");
                    String toCurrency = scanner.nextLine().trim().toUpperCase();

                    if (toCurrency.isEmpty()) {
                        System.out.println("Error: Currency cannot be empty.\n");
                        continue;
                    }

                    System.out.print("Enter amount to convert: ");
                    String amountStr = scanner.nextLine().trim();

                    if (amountStr.isEmpty()) {
                        System.out.println("Error: Amount cannot be empty.\n");
                        continue;
                    }

                    double amount;
                    try {
                        amount = Double.parseDouble(amountStr);
                        if (amount <= 0) {
                            System.out.println("Error: Amount must be greater than 0.\n");
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Invalid amount. Please enter a valid number.\n");
                        continue;
                    }

                    System.out.println("\nFetching real-time exchange rates...");

                    CurrencyConverter.ExchangeRateResponse rateResponse = converter.getExchangeRates(fromCurrency);

                    if (!rateResponse.rates.has(toCurrency)) {
                        System.out.println("Error: Currency " + toCurrency + " not found in exchange rates.\n");
                        continue;
                    }

                    double rate = rateResponse.rates.get(toCurrency).getAsDouble();
                    double result = amount * rate;

                    Date updateTime = new Date(rateResponse.timestamp * 1000);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                    System.out.println("\n--- Conversion Result ---");
                    System.out.printf("%.2f %s = %.2f %s%n", amount, fromCurrency, result, toCurrency);
                    System.out.printf("Exchange Rate: 1 %s = %.6f %s%n", fromCurrency, rate, toCurrency);
                    System.out.println("Last Updated: " + sdf.format(updateTime));
                    System.out.println("-------------------------\n");

                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                    System.out.println("Please check your currency codes and try again.\n");
                }
            }
        }
    }
}