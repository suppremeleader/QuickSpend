package com.quickspend.app;

public final class IncomeAlertIdentityTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        // Synthetic fixtures only.
        String sms = "Rs.60 credited to A/c **0000 via UPI from Example Payer on 08 Dec. Ref No 000000000000.";
        String account = IncomeAlertIdentity.bankAccount(sms);
        String payer = IncomeAlertIdentity.bankPayer(sms, "Bank payment");
        check(account.equals("0000") && payer.equals("example payer"), "find matching account and payer in SMS");
        check(IncomeAlertIdentity.reference(sms).equals("000000000000"), "extract exact SMS transaction reference");
        check(IncomeAlertIdentity.sameBankAndAppCredit(IncomeAlertIdentity.isUpiCredit(sms),
                account, payer, IncomeAlertIdentity.appAccount("Example Bank 0000"), "example payer", 20_000),
                "one bank SMS and PhonePe alert for the same credit");
        check(IncomeAlertIdentity.sameBankAndAppCredit(true, account, payer, "", "example payer", 10_000),
                "Google Pay with no account suffix");
        check(!IncomeAlertIdentity.sameBankAndAppCredit(true, account, payer, "0001", "example payer", 1_000),
                "matching payer and amount on different accounts are distinct");
        check(!IncomeAlertIdentity.sameBankAndAppCredit(true, account, payer, "0000", "another example payer", 1_000),
                "equal amounts from different known payers are distinct");
        check(!IncomeAlertIdentity.sameBankAndAppCredit(false, account, payer, "0000", "example payer", 1_000),
                "a non-UPI bank credit cannot hide a UPI credit");
        check(!IncomeAlertIdentity.sameBankAndAppCredit(true, account, "", "", "example payer", 1_000),
                "an amount and timing match alone cannot hide a credit");
        check(IncomeAlertIdentity.sameBankAndAppCredit(true, account, "", "0000", "example payer", 5_000)
                && !IncomeAlertIdentity.sameBankAndAppCredit(true, account, "", "0000", "example payer", 40_000),
                "account-only match requires a short arrival gap");
        check(IncomeAlertIdentity.sameReference("000000000000", "samplebank", account,
                "000000000000", "samplebank", account) && !IncomeAlertIdentity.sameReference(
                "000000000000", "samplebank", account, "000000000001", "samplebank", account),
                "distinct bank transaction references survive");
        System.out.println("PASS: bank SMS and UPI credit identity");
    }
}
