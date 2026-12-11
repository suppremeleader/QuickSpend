package com.quickspend.app;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Compares payment alerts without treating amount and time as a transaction ID. */
final class IncomeAlertIdentity {
    private static final Pattern UPI = Pattern.compile("\\b(?:UPI|VPA)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CREDIT = Pattern.compile("(?i)\\b(?:credited|deposited|received|cr)\\b");
    private static final Pattern ACCOUNT = Pattern.compile(
            "(?i)(?:a/c|acct|account|\\bac\\b)\\s*(?:no\\.?)?\\s*[:#-]?\\s*[x*•-]*\\s*([0-9]*[0-9]{4})(?![0-9])");
    private static final Pattern ACCOUNT_END = Pattern.compile("(?:^|[^0-9])([0-9]{4})$");
    private static final Pattern REFERENCE = Pattern.compile(
            "(?i)\\b(?:rrn|utr|ref(?:erence)?|upi\\s+(?:txn|transaction)\\s*(?:id)?)(?:\\s*(?:no\\.?|number|id))?\\s*[:#/-]?\\s*([0-9]{12})(?![0-9])");
    private static final Pattern PAYER = Pattern.compile(
            "(?iu)\\bfrom\\s+([\\p{L}\\p{M}][\\p{L}\\p{M} .&'’]{2,60}?)(?=\\s+(?:on|via|ref|upi|avl|bal|vpa|rrn|utr|at)\\b|[;,()]|\\.$|$)");

    static boolean isBankCredit(String body) { return CREDIT.matcher(body).find(); }

    static String bankSender(String sender) {
        return sender.trim().toLowerCase(Locale.ROOT).replaceFirst("^[a-z]{2}-", "").replaceFirst("-[a-z]$", "");
    }

    static String bankAccount(String body) {
        String account = group(ACCOUNT, body);
        return account.isEmpty() ? account : account.substring(account.length() - 4);
    }
    static String appAccount(String account) { return group(ACCOUNT_END, account.trim()); }
    static String reference(String body) { return group(REFERENCE, body); }
    static String withoutTrailingReference(String text) {
        Matcher matcher = REFERENCE.matcher(text);
        if (!matcher.find() || !text.substring(matcher.end()).matches("[\\s.)]*")) return text;
        return text.substring(0, matcher.start()).replaceFirst("(?i)[\\s,;.(]*(?:UPI[\\s(]+)?[\\s,;.(]*$", "").trim();
    }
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

    static boolean sameAccountOrUnknown(String account, String other) {
        return account.isEmpty() || other.isEmpty() || account.equals(other);
    }

    static boolean shouldReviewCompanion(boolean bankUpi, String bankAccount, String bankPayer,
                                         String appAccount, String appPayer, long timeGap) {
        return bankUpi && timeGap <= 30_000 && sameAccountOrUnknown(bankAccount, appAccount)
                && (bankPayer.isEmpty() || appPayer.isEmpty());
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
