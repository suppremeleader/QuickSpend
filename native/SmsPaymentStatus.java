package com.quickspend.app;

import java.util.regex.Pattern;

/** Filters SMS notices that do not report money moving for the customer. */
final class SmsPaymentStatus {
    private static final Pattern NON_POSTED = Pattern.compile("(?i)\\b(?:pending|in progress|under process|awaiting (?:confirmation|completion|processing|settlement))\\b|\\b(?:will|shall|would|to)\\s+be\\s+(?:auto[-\\s\\u2010-\\u2015]*)?(?:debited|deducted|charged|presented|collected|credited|refunded|reversed)\\b|\\b(?:emi|instal{1,2}ment|loan repayment|nach|e[- ]?mandate|auto[- ]?debit)\\b(?=.*\\b(?:due|reminder|upcoming|scheduled|please (?:pay|maintain|ensure)|keep sufficient balance)\\b)|\\b(?:reminder|upcoming|scheduled)\\b(?=.*\\b(?:emi|instal{1,2}ment|loan repayment|nach|e[- ]?mandate|auto[- ]?debit)\\b)");
    private static final Pattern CONDITIONAL_PAYMENT = Pattern.compile("(?i)\\bignore(?:\\s+this(?:\\s+(?:message|sms|reminder|notice))?)?\\s+if\\s+(?:(?:you(?:\\s+have|'ve)\\s+|payment\\s+(?:is\\s+|was\\s+|has\\s+been\\s+))?already\\s+(?:paid|recharged|renewed|made\\s+(?:the|your)\\s+payment))\\b");
    private static final Pattern SERVICE_EXPIRY = Pattern.compile("(?i)\\b(?:will\\s+expire|expires\\s+on|(?:has|have)\\s+expired|about\\s+to\\s+expire)\\b");
    private static final Pattern RENEWAL_PROMPT = Pattern.compile("(?i)\\b(?:recharge\\s+(?:with|now|before|to\\s+continue)|(?:to|please)\\s+(?:recharge|renew)|renew\\s+(?:now|before))\\b");
    private static final Pattern COMPLETED_PAYMENT = Pattern.compile("(?i)\\b(?:debited|credited|deducted|withdrawn|paid\\s+(?:to|via|using)|(?:recharge|renewal|payment)\\s+(?:(?:was|is|has\\s+been)\\s+)?(?:successful|completed|received|confirmed))\\b");

    private static final Pattern LOAN_PAYMENT = Pattern.compile("(?i)\\b(?:emi|instal{1,2}ment|loan\\s+(?:payment|repayment|instal{1,2}ment)|instal{1,2}ment\\s+(?:payment|repayment))\\b");
    private static final Pattern LENDER_ACKNOWLEDGEMENT = Pattern.compile("(?i)\\b(?:we\\s+(?:(?:have|successfully)\\s+)*received|received\\s+(?:your|from\\s+you)|(?:your|emi|loan)\\s+(?:(?:loan|emi)\\s+)?(?:payment|repayment)\\b[^;!?]{0,120}\\breceived|(?:payment|repayment)\\b[^;!?]{0,120}\\b(?:has\\s+been|was|successfully)\\s+received|thank\\s+you\\s+for\\s+(?:your\\s+(?:(?:loan|emi)\\s+)?(?:payment|repayment)|paying))\\b|\\b(?:emi|instal{1,2}ment|loan\\s+(?:payment|repayment))\\s+(?:(?:amount|of\\s+(?:rs\\.?|inr|₹)\\s*[0-9][0-9,.]*)\\s+)?(?:(?:has\\s+been|was|is|successfully)\\s+)*received\\b|\\breceived\\s+(?:the\\s+)?(?:emi|instal{1,2}ment|loan\\s+(?:payment|repayment))\\b|\\bpayment\\s+received\\b(?!\\s+(?:in(?:to)?|to)\\s+(?:your\\s+)?(?:bank\\s+)?(?:account|a/c|acct?)\\b)");
    private static final Pattern BANK_DEBIT = Pattern.compile("(?i)\\b(?:debited|deducted|withdrawn)\\b[^;!?]{0,24}\\bfrom\\s+(?:(?:your|the|registered|linked|bank|savings|current|hdfc|sbi|icici|axis|kotak)\\s+)*(?:account|a/c|acct?|card)\\b|\\b(?:account|a/c|acct?|card)\\b[\\s:.*x#-]*[0-9]*\\s+(?:(?:has\\s+been|was|is)\\s+)?(?:debited|deducted)\\b");
    private static final Pattern BANK_CREDIT = Pattern.compile("(?i)\\b(?:credited|refunded|reversed|disbursed|deposited)\\b[^;!?]{0,45}\\b(?:to|in(?:to)?)\\s+(?:your\\s+)?(?:bank\\s+)?(?:account|a/c|acct?)\\b|\\byou\\s+(?:(?:have|just|successfully)\\s+)*received\\b|\\breceived\\b[^;!?]{0,90}\\b(?:in(?:to)?|to)\\s+your\\s+(?:bank\\s+)?(?:account|a/c|acct?)\\b");

    private SmsPaymentStatus() {}

    static String accountMovement(String text) {
        if (!LOAN_PAYMENT.matcher(text).find() || !LENDER_ACKNOWLEDGEMENT.matcher(text).find()) return null;
        if (BANK_DEBIT.matcher(text).find()) return "Expense";
        return BANK_CREDIT.matcher(text).find() ? "Income" : null;
    }

    static boolean ignore(String body) {
        String text = body.replaceAll("\\s+", " ");
        if (NON_POSTED.matcher(text).find()) return true;
        // A lender can receive a repayment without the customer's balance increasing.
        if (LOAN_PAYMENT.matcher(text).find() && LENDER_ACKNOWLEDGEMENT.matcher(text).find()
                && accountMovement(text) == null) return true;
        boolean reminder = CONDITIONAL_PAYMENT.matcher(text).find()
                || (SERVICE_EXPIRY.matcher(text).find() && RENEWAL_PROMPT.matcher(text).find());
        return reminder && !COMPLETED_PAYMENT.matcher(text).find();
    }
}
