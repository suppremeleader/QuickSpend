package com.quickspend.app;

public final class SmsPaymentStatusTest {
    public static void main(String[] args) {
        String[] notices = {
            "EMI received: Rs.552.40. Thank you.",
            "Your instalment of INR 552.40 was received and deposited in your loan account.",
            "Payment received for your EMI: INR 552.40.",
            "Dear customer, we have received your EMI payment of Rs.3430. Thank you for paying your Zype loan EMI.",
            "Payment of INR 3,430 towards your loan EMI has been received.",
            "Your EMI payment of Rs.3430 has been received and credited to your loan account.",
            "Validity for your Airtel Wi-Fi ID 1234567890 will expire on 02-DEC-26. Recharge with Rs 3003 to enjoy uninterrupted services. To recharge, visit the Airtel app. Please ignore if already paid.",
            "Your broadband service expires on 02 Dec.\nPlease recharge with INR 499.",
            "Your electricity bill is Rs 850. Ignore this message if you've already paid.",
            "Upcoming EMI reminder. INR 6100 will be debited tomorrow.",
            "Dear customer, your Zype loan EMI of Rs.3430 will be auto-debited from your registered bank account on 02 December 2026. Maintain sufficient balance - Zype",
            "Your EMI of INR 3430 is to be auto‑debited tomorrow.",
            "Your EMI of INR 3430 will be auto debited tomorrow.",
            "Your EMI of INR 3430 will be autodebited tomorrow."
        };
        for (String notice : notices) {
            if (!SmsPaymentStatus.ignore(notice)) throw new AssertionError("Accepted non-transaction SMS: " + notice);
        }

        String[] payments = {
            "INR 3,430 has been auto-debited from your bank account for the EMI. Your EMI payment has been received.",
            "You received INR 3,430 from Example Sender for your loan EMI.",
            "INR 3,430 credited to your bank account. Your loan repayment payment has been received.",
            "INR 3,430 has been refunded to your bank account for your loan EMI payment. Your loan payment was received twice.",
            "INR 3430 was received in your bank account for your loan EMI.",
            "Recharge successful. Your Airtel Wi-Fi plan expires on 02-DEC-26. Recharge with Rs 3003 to renew next month.",
            "INR 3003 debited from account XX1234 for Airtel recharge.",
            "Your Zype loan EMI of Rs.3430 has been auto-debited from your registered bank account on 02 December 2026.",
            "INR 25000.00 deposited in HDFC Bank A/c XX1234 for NEFT Cr. Cheque deposits are subject to clearing."
        };
        for (String payment : payments) {
            if (SmsPaymentStatus.ignore(payment)) throw new AssertionError("Discarded payment: " + payment);
        }
        String mixedDebit = "EMI received: INR 552.40. Your A/c XX0173 was debited.";
        if (SmsPaymentStatus.ignore(mixedDebit) || !"Expense".equals(SmsPaymentStatus.accountMovement(mixedDebit))) {
            throw new AssertionError("Classified a bank debit as a receipt");
        }
        String mixedCredit = "EMI payment received. INR 552.40 refunded to your bank account.";
        if (SmsPaymentStatus.ignore(mixedCredit) || !"Income".equals(SmsPaymentStatus.accountMovement(mixedCredit))) {
            throw new AssertionError("Discarded a real bank refund");
        }
        System.out.println("PASS: expiry, bill and EMI reminders ignored, completed debits and credits preserved");
    }
}
