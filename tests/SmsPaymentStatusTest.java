package com.quickspend.app;

public final class SmsPaymentStatusTest {
    public static void main(String[] args) {
        String[] reminders = {
            "Validity for your Airtel Wi-Fi ID 1234567890 will expire on 02-DEC-26. Recharge with Rs 3003 to enjoy uninterrupted services. To recharge, visit the Airtel app. Please ignore if already paid.",
            "Your broadband service expires on 02 Dec.\nPlease recharge with INR 499.",
            "Your electricity bill is Rs 850. Ignore this message if you've already paid.",
            "Upcoming EMI reminder. INR 6100 will be debited tomorrow.",
            "Dear customer, your Zype loan EMI of Rs.3430 will be auto-debited from your registered bank account on 02 December 2026. Maintain sufficient balance - Zype",
            "Your EMI of INR 3430 is to be auto‑debited tomorrow.",
            "Your EMI of INR 3430 will be auto debited tomorrow.",
            "Your EMI of INR 3430 will be autodebited tomorrow."
        };
        for (String reminder : reminders) {
            if (!SmsPaymentStatus.ignore(reminder)) throw new AssertionError("Accepted reminder: " + reminder);
        }

        String[] payments = {
            "Recharge successful. Your Airtel Wi-Fi plan expires on 02-DEC-26. Recharge with Rs 3003 to renew next month.",
            "INR 3003 debited from account XX1234 for Airtel recharge.",
            "Your Zype loan EMI of Rs.3430 has been auto-debited from your registered bank account on 02 December 2026.",
            "INR 25000.00 deposited in HDFC Bank A/c XX1234 for NEFT Cr. Cheque deposits are subject to clearing."
        };
        for (String payment : payments) {
            if (SmsPaymentStatus.ignore(payment)) throw new AssertionError("Discarded payment: " + payment);
        }
        System.out.println("PASS: expiry, bill and EMI reminders ignored, completed debits and credits preserved");
    }
}
