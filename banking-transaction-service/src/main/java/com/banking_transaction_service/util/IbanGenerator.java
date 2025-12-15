package com.banking_transaction_service.util;

import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.util.Random;

@Component
public class IbanGenerator {

    private static final String COUNTRY_CODE = "AL"; // Albania
    private static final String BANK_CODE = "212"; // Example bank code
    private static final String BRANCH_CODE = "1100"; // Example branch code

    /**
     * Generates a valid IBAN for Albania
     * Albanian IBAN format: ALkk BBBS SSSC CCCC CCCC CCCC CCCC
     * - BB = Bank code (3 digits)
     * - SSS = Branch code (4 digits)  
     * - CCCC... = Account number (16 characters)
     */
    public String generateIban() {
        // Generate random 16-character account number
        String accountNumber = generateRandomAccountNumber(16);
        
        // BBAN (Basic Bank Account Number) = Bank code + Branch code + Account number
        String bban = BANK_CODE + BRANCH_CODE + accountNumber;
        
        // Calculate check digits
        String checkDigits = calculateCheckDigits(COUNTRY_CODE, bban);
        
        return COUNTRY_CODE + checkDigits + bban;
    }

    private String generateRandomAccountNumber(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private String calculateCheckDigits(String countryCode, String bban) {
        // Move country code and "00" to end
        String rearranged = bban + convertLettersToDigits(countryCode) + "00";
        
        // Convert to number and calculate mod 97
        BigInteger numericIban = new BigInteger(rearranged);
        int remainder = numericIban.mod(BigInteger.valueOf(97)).intValue();
        int checkDigits = 98 - remainder;
        
        return String.format("%02d", checkDigits);
    }

    private String convertLettersToDigits(String letters) {
        StringBuilder result = new StringBuilder();
        for (char c : letters.toCharArray()) {
            if (Character.isLetter(c)) {
                // A=10, B=11, ..., Z=35
                result.append(Character.toUpperCase(c) - 'A' + 10);
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * Validates an IBAN using mod 97 algorithm
     */
    public boolean validateIban(String iban) {
        if (iban == null || iban.length() < 15) {
            return false;
        }
        
        // Remove spaces and convert to uppercase
        String cleanIban = iban.replaceAll("\\s", "").toUpperCase();
        
        // Move first 4 characters to end
        String rearranged = cleanIban.substring(4) + cleanIban.substring(0, 4);
        
        // Convert letters to digits
        String numericString = convertLettersToDigits(rearranged);
        
        // Check mod 97 = 1
        BigInteger numericIban = new BigInteger(numericString);
        return numericIban.mod(BigInteger.valueOf(97)).intValue() == 1;
    }
}
