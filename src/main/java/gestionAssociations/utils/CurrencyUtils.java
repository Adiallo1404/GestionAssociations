package gestionAssociations.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Locale;

public final class CurrencyUtils {

    private CurrencyUtils() {
    }

    public static String normalize(String currencyCode) {

        if (currencyCode == null || currencyCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Currency code is required"
            );
        }

        String normalized = currencyCode
                .trim()
                .toUpperCase(Locale.ROOT);

        Currency currency;

        try {
            currency = Currency.getInstance(normalized);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid currency code: " + normalized
            );
        }

        if (currency.getDefaultFractionDigits() < 0) {
            throw new IllegalArgumentException(
                    "Unsupported monetary currency: " + normalized
            );
        }

        return currency.getCurrencyCode();
    }

    public static int getFractionDigits(String currencyCode) {

        return Currency.getInstance(normalize(currencyCode))
                .getDefaultFractionDigits();
    }

    public static BigDecimal round(
            BigDecimal amount,
            String currencyCode) {

        if (amount == null) {
            throw new IllegalArgumentException(
                    "Amount is required"
            );
        }

        return amount.setScale(
                getFractionDigits(currencyCode),
                RoundingMode.HALF_UP
        );
    }

    public static BigDecimal convert(
            BigDecimal amount,
            BigDecimal exchangeRate,
            String targetCurrency) {

        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Amount must be non-negative"
            );
        }

        if (exchangeRate == null || exchangeRate.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Exchange rate must be strictly positive"
            );
        }

        return round(
                amount.multiply(exchangeRate),
                targetCurrency
        );
    }
}