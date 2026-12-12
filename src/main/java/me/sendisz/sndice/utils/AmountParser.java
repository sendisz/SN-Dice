package me.sendisz.sndice.utils;

import me.sendisz.sndice.files.ConfigFile;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Map;

public final class AmountParser {

    private AmountParser() {}

    public static Result parse(String raw) {
        if (raw == null) return Result.invalid();

        String numberPart = raw.trim();
        BigDecimal multiplier = BigDecimal.ONE;

        if (ConfigFile.areSmartAmountsEnabled()) {
            String amountInput = numberPart;
            Map.Entry<String, BigDecimal> suffix = ConfigFile.getSmartAmountSuffixes().entrySet().stream()
                    .filter(entry -> endsWith(amountInput, entry.getKey()))
                    .max(Comparator.comparingInt(entry -> entry.getKey().length()))
                    .orElse(null);

            if (suffix != null) {
                numberPart = numberPart.substring(0, numberPart.length() - suffix.getKey().length());
                multiplier = suffix.getValue();
            }
        }

        if (!numberPart.matches("^\\d+(\\.\\d+)?$")) return Result.invalid();

        int decimalIndex = numberPart.indexOf('.');
        if (decimalIndex >= 0 && numberPart.length() - decimalIndex - 1 > ConfigFile.getSmartAmountsMaxDecimalPlaces()) {
            return Result.tooManyDecimals();
        }

        try {
            double amount = new BigDecimal(numberPart).multiply(multiplier).doubleValue();
            if (!Double.isFinite(amount)) return Result.invalid();
            return Result.success(amount);
        } catch (NumberFormatException | ArithmeticException ignored) {
            return Result.invalid();
        }
    }

    private static boolean endsWith(String value, String suffix) {
        if (suffix.length() > value.length()) return false;
        if (ConfigFile.areSmartAmountsCaseSensitive()) return value.endsWith(suffix);
        return value.regionMatches(true, value.length() - suffix.length(), suffix, 0, suffix.length());
    }

    public enum Error {
        NONE,
        INVALID,
        TOO_MANY_DECIMALS
    }

    public record Result(double amount, Error error) {
        public static Result success(double amount) {return new Result(amount, Error.NONE);}
        public static Result invalid() {return new Result(0, Error.INVALID);}
        public static Result tooManyDecimals() {return new Result(0, Error.TOO_MANY_DECIMALS);}
        public boolean isSuccess() {return error == Error.NONE;}
    }
}
