package app;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
 
// Java program to calculate SHA hash value
 
public class sha256 {

    public byte[] getSHA(String input, byte[] salt) throws NoSuchAlgorithmException {
        // Create a MessageDigest instance for SHA-256
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        
        // Add salt to the input and hash the combination
        md.update(salt);
        byte[] hashedInput = md.digest(input.getBytes(StandardCharsets.UTF_8));

        // Hash the salt and the hashed input
        md.reset();
        md.update(salt);
        byte[] hashedSaltAndInput = md.digest(hashedInput);

        return hashedSaltAndInput;
    }
    public byte[] generateSalt(int length) {
        // Create a new instance of SecureRandom
        SecureRandom random = new SecureRandom();
        
        // Generate a byte array of specified length for the salt
        byte[] salt = new byte[length];
        
        // Fill the byte array with random values
        random.nextBytes(salt);
        
        return salt;
    }
     
    public String toHexString(byte[] hash)
    {
        // Convert byte array into signum representation
        BigInteger number = new BigInteger(1, hash);
 
        // Convert message digest into hex value
        StringBuilder hexString = new StringBuilder(number.toString(16));
 
        // Pad with leading zeros
        while (hexString.length() < 64)
        {
            hexString.insert(0, '0');
        }
 
        return hexString.toString();
    }
}

