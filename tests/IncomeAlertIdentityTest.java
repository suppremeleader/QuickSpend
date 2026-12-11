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
        String hdfcFormat = "Credit Alert! Rs.970.00 credited to Example Bank A/c XX0000 on 01-01-26 "
                + "from VPA *00-0@example (UPI Ref No 000000000000)";
        String maskedPayer = IncomeAlertIdentity.bankPayer(hdfcFormat, "Bank payment");
        check(IncomeAlertIdentity.isBankCredit(hdfcFormat) && IncomeAlertIdentity.isUpiCredit(hdfcFormat)
                && IncomeAlertIdentity.bankAccount(hdfcFormat).equals("0000")
                && maskedPayer.isEmpty(), "masked VPA bank alert provides no payer name");
        check(IncomeAlertIdentity.shouldReviewCompanion(true, "0000", maskedPayer, "", "example payer", 5_000),
                "send a possible second ₹970 alert with missing identity to Review without another popup");
        check(!IncomeAlertIdentity.shouldReviewCompanion(true, "0000", maskedPayer, "0001", "example payer", 5_000),
                "a different destination still gets its own alert");
        check(!IncomeAlertIdentity.shouldReviewCompanion(false, "0000", maskedPayer, "", "example payer", 5_000),
                "a non-UPI SMS cannot suppress a separate UPI alert");
        String withReference = "Example Payer paid you ₹970 (UPI Ref No 000000000000)";
        check(IncomeAlertIdentity.reference(withReference).equals(IncomeAlertIdentity.reference(hdfcFormat))
                && IncomeAlertIdentity.withoutTrailingReference(withReference).equals("Example Payer paid you ₹970"),
                "extract the shared reference while preserving the payment text");
        check(IncomeAlertIdentity.bankSender("VM-EXAMPLEB-S").equals(IncomeAlertIdentity.bankSender("AD-EXAMPLEB-T")),
                "equivalent SMS gateway headers retain the same bank identity");
        System.out.println("PASS: bank SMS and UPI credit identity");
    }
}
