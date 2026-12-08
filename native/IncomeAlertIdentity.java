package com.quickspend.app;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Compares payment alerts without treating amount and time as a transaction ID. */
final class IncomeAlertIdentity {
    private static final Pattern UPI = Pattern.compile("\\bUPI\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern ACCOUNT = Pattern.compile(
            "(?i)(?:a/c|acct|account|\\bac\\b)\\s*(?:no\\.?)?\\s*[:#-]?\\s*[x*•-]*\\s*([0-9]{4})(?![0-9])");
    private static final Pattern ACCOUNT_END = Pattern.compile("(?:^|[^0-9])([0-9]{4})$");
    private static final Pattern REFERENCE = Pattern.compile(
            "(?i)\\b(?:rrn|utr|ref(?:erence)?)(?:\\s*(?:no\\.?|number|id))?\\s*[:#/-]?\\s*([0-9]{12})(?![0-9])");
    private static final Pattern PAYER = Pattern.compile(
            "(?iu)\\bfrom\\s+([\\p{L}\\p{M}][\\p{L}\\p{M} .&'’]{2,60}?)(?=\\s+(?:on|via|ref|upi|avl|bal|vpa|rrn|utr|at)\\b|[;,()]|\\.$|$)");

    static String bankAccount(String body) { return group(ACCOUNT, body); }
    static String appAccount(String account) { return group(ACCOUNT_END, account.trim()); }
    static String reference(String body) { return group(REFERENCE, body); }
    static boolean isUpiCredit(String body) { return UPI.matcher(body).find(); }

    static String bankPayer(String body, String merchant) {
        String payer = group(PAYER, body);
        return payer(payer.isEmpty() ? merchant : payer);
    }

    static String payer(String label) {
        String name = label.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{M} ]", " ").replaceAll("\\s+", " ").trim();
        if (name.length() < 3 || name.matches("(?:bank payment|upi payment|bank account|vpa|a c|.* account)")) return "";
        return name;
    }

    private static String group(Pattern pattern, String value) {
        Matcher matcher = pattern.matcher(value);
        return matcher.find() ? matcher.group(1) : "";
    }

    static boolean sameReference(String reference, String bank, String account,
                                 String otherReference, String otherBank, String otherAccount) {
        return !reference.isEmpty() && reference.equals(otherReference)
                && (bank.equals(otherBank) || (!account.isEmpty() && account.equals(otherAccount)))
                && (account.isEmpty() || otherAccount.isEmpty() || account.equals(otherAccount));
    }

    static boolean sameBankAndAppCredit(boolean bankUpi, String bankAccount, String bankPayer,
                                        String appAccount, String appPayer, long timeGap) {
        if (!bankUpi) return false;
        boolean accountsKnown = !bankAccount.isEmpty() && !appAccount.isEmpty();
        if (accountsKnown && !bankAccount.equals(appAccount)) return false;
        if (!bankPayer.isEmpty() && !appPayer.isEmpty()) return bankPayer.equals(appPayer);
        return accountsKnown && timeGap <= 15_000;
    }
}
