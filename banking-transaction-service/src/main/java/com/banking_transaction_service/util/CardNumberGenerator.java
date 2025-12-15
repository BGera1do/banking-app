package com.banking_transaction_service.util;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Random;

@Component
public class CardNumberGenerator {

    private static final String BIN = "4532"; // Example Visa BIN

    /**
     * Generates a valid 16-digit card number using Luhn algorithm
     */
    public String generateCardNumber() {
        StringBuilder cardNumber = new StringBuilder(BIN);
        Random random = new Random();
        
        // Add 11 random digits (16 - 4 BIN - 1 check digit = 11)
        for (int i = 0; i < 11; i++) {
            cardNumber.append(random.nextInt(10));
        }
        
        // Calculate and append check digit using Luhn algorithm
        int checkDigit = calculateLuhnCheckDigit(cardNumber.toString());
        cardNumber.append(checkDigit);
        
        return cardNumber.toString();
    }

    private int calculateLuhnCheckDigit(String number) {
        int sum = 0;
        boolean alternate = true;
        
        for (int i = number.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(number.charAt(i));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        return (10 - (sum % 10)) % 10;
    }

    /**
     * Generates card expiry date (5 years from now)
     */
    public LocalDate generateExpiryDate() {
        return LocalDate.now().plusYears(5);
    }
}
