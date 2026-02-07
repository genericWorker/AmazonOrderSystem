package com.amazon.order;

public class Payment {
    public enum PaymentType { CREDIT_CARD, BANK_TRANSFER, GIFT_CARD, REWARD_POINTS}

    private PaymentType type;
    private String accountNumber;
    private String issuer;
    private double paymentAmount;  // e.g., "Amazon Visa" or "Chase"

    public double getPaymentAmount() {
        return paymentAmount;
    }


    public Payment(PaymentType type, String accountNumber, String issuer,double paymentAmount) {
        this.type = type;
        this.accountNumber = accountNumber;
        this.issuer = issuer;
        this.paymentAmount = paymentAmount;
    }

    /**
     * Returns a masked version of the account: **** 4321
     */
    public String getMaskedAccountNumber() {
        if (accountNumber.length() > 4) {
            return "**** " + accountNumber.substring(accountNumber.length() - 4);
        }
        return accountNumber;
    }

    public String getIssuer() { return issuer; }
    public PaymentType getType() { return type; }
}