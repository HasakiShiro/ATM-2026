package app;

import java.util.Random;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;

public class Bank {

    sqlquery sql = new sqlquery();
    private String name;

    public Bank(String name) {
        this.name = name; // init a new bank class
    }

    public String getBankName() {
        return this.name; // get the bank name
    }

    public String getNewUserUUID() { // create a new user UUID
        String uuid; 
        Random rng = new Random();
        int len = 6;
        boolean nonUnique;
        do {
            uuid = "";
            for (int c = 0; c < len; c++) {
                uuid += ((Integer) rng.nextInt(10)).toString(); // get 6 random numbers and form it together to get the uuid
            }

            int num = sql.checkUUID(uuid); // check if uuid exist in the database

            nonUnique = false;

            if (num == 0) { // if it doesnt exist
                nonUnique = true; // change non unique to true
                break;
            }

        } while (nonUnique); // loop will continue until it is a unique uuid

        return uuid;
    }

    public boolean validateUser(String uuid, String pin, sha256 hashing) {
        byte[] userPin = sql.getUserPin(uuid); // get the userPin
        byte[] userSalt = sql.getUserSalt(uuid); // get the user salt array
        boolean check;

        try {
            byte[] hashedEnteredPassword = hashing.getSHA(pin, userSalt); // get the hashed entered password using the pin and salt
            if (MessageDigest.isEqual(userPin, hashedEnteredPassword)) { // if it equals
                check = true; // check is change to true
            } else {
                check = false; // if it is not equal change to false
            }
        } catch (NoSuchAlgorithmException e) {
            check = false;
        }
        catch (NullPointerException e) {
            check = false;
        }

        return check;
    }

    public boolean validateEmail(String uuid, String email) {
        boolean check;

        if (sql.checkUUIDandEmail(uuid, email) == 1) { // check if uuid and email exist in the database
            check = true; // if it exist return true
        } else {
            check = false; // does not exist then return false
        }

        return check;
    }

    public byte[] getSalt(sha256 hashing) {
        byte[] salt = hashing.generateSalt(16); // get the a new salt array and return it
        return salt;
    }

    public byte[] getHashedPin(sha256 hashing, String pin, byte[] saltByte) {
        byte[] salt = saltByte;
        byte[] hashedPassword;
        try {
            hashedPassword = hashing.getSHA(pin, salt); // get a new hashed Password from th userinput and salt
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            hashedPassword = null;
        }

        return hashedPassword;
    }

    public String getNewAccountUUID() {
        String uuid;
        Random rng = new Random();
        int len = 10;
        boolean nonUnique;
        do {
            uuid = "";
            for (int c = 0; c < len; c++) {
                uuid += ((Integer) rng.nextInt(10)).toString(); // get 10 random numbers and form it together to get the uuid
            }

            nonUnique = false;

            int exist = sql.checkAccountNumber(uuid); // chack if account number exist in the database
            if (exist == 0) {
                nonUnique = true;
                break;
            }

        } while (nonUnique); // if the account number is unique, loop will end

        return uuid;
    }

    public boolean checkNextDay(sqlquery sql, String acctID) {
        boolean isNextDay = false;

        String currentDate = sql.getDate(acctID); // get the current data and return it as string
        String[] words = currentDate.split("-"); // get the current date and split it into an array
        int year = Integer.parseInt(words[0]); // get the year
        int month = Integer.parseInt(words[1]); // get the month
        int day = Integer.parseInt(words[2]); // get the day

        java.util.Date utilDate = new java.util.Date(); // get a new date

        java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime()); // get a new date 

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String mysqlDate = dateFormat.format(sqlDate);

        String[] datetimeParts = mysqlDate.split(" "); 
        String datePart = datetimeParts[0]; 
        String[] words_part = datePart.split("-"); // split the data into an array
        int year_current = Integer.parseInt(words_part[0]); // get the year
        int month_current = Integer.parseInt(words_part[1]); // get the month
        int day_current = Integer.parseInt(words_part[2]);// get the day

        if (year_current > year || month_current > month || day_current > day) { // if the year increase or the month increase or day increase, it is considered a new day
            isNextDay = true;
        }

        return isNextDay; // return true if it is the next day
    }

}
