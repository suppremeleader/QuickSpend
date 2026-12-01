package com.quickspend.app;

import java.util.regex.Pattern;

/** Filters payment notices that describe a future or conditional transaction. */
final class SmsPaymentStatus {
    private static final Pattern NON_POSTED = Pattern.compile("(?i)\\b(?:pending|in progress|under process|awaiting (?:confirmation|completion|processing|settlement))\\b|\\b(?:will|shall|would|to)\\s+be\\s+(?:auto[-\\s\\u2010-\\u2015]*)?(?:debited|deducted|charged|presented|collected|credited|refunded|reversed)\\b|\\b(?:emi|instal{1,2}ment|loan repayment|nach|e[- ]?mandate|auto[- ]?debit)\\b(?=.*\\b(?:due|reminder|upcoming|scheduled|please (?:pay|maintain|ensure)|keep sufficient balance)\\b)|\\b(?:reminder|upcoming|scheduled)\\b(?=.*\\b(?:emi|instal{1,2}ment|loan repayment|nach|e[- ]?mandate|auto[- ]?debit)\\b)");
    private static final Pattern CONDITIONAL_PAYMENT = Pattern.compile("(?i)\\bignore(?:\\s+this(?:\\s+(?:message|sms|reminder|notice))?)?\\s+if\\s+(?:(?:you(?:\\s+have|'ve)\\s+|payment\\s+(?:is\\s+|was\\s+|has\\s+been\\s+))?already\\s+(?:paid|recharged|renewed|made\\s+(?:the|your)\\s+payment))\\b");
    private static final Pattern SERVICE_EXPIRY = Pattern.compile("(?i)\\b(?:will\\s+expire|expires\\s+on|(?:has|have)\\s+expired|about\\s+to\\s+expire)\\b");
    private static final Pattern RENEWAL_PROMPT = Pattern.compile("(?i)\\b(?:recharge\\s+(?:with|now|before|to\\s+continue)|(?:to|please)\\s+(?:recharge|renew)|renew\\s+(?:now|before))\\b");
    private static final Pattern COMPLETED_PAYMENT = Pattern.compile("(?i)\\b(?:debited|credited|deducted|withdrawn|paid\\s+(?:to|via|using)|(?:recharge|renewal|payment)\\s+(?:(?:was|is|has\\s+been)\\s+)?(?:successful|completed|received|confirmed))\\b");

    private SmsPaymentStatus() {}

    static boolean ignore(String body) {
        String text = body.replaceAll("\\s+", " ");
        if (NON_POSTED.matcher(text).find()) return true;
        boolean reminder = CONDITIONAL_PAYMENT.matcher(text).find()
                || (SERVICE_EXPIRY.matcher(text).find() && RENEWAL_PROMPT.matcher(text).find());
        return reminder && !COMPLETED_PAYMENT.matcher(text).find();
    }
}
