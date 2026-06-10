package app;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EmailOTP {

    private static String to;
    private static String from;
    private static String password;
    private static String host;
    private static String port;
    private static String stringOTP;
    private static String stringExpiration;  
    static Session session;
    
    public EmailOTP (String email) {
        to = email;
    }

    private static String generateOTP() {
        int otp = (int)(Math.random() * 900000) + 100000; // Generate a 6-digit OTP
        String otpString = Integer.toString(otp);
        return otpString;
    }
    private static String getExpiration(int value) {
        // Add an expiration time of 5 minutes to the OTP
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expirationTime = now.plusMinutes(value);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String expirationTimeString = expirationTime.format(formatter);
        return expirationTimeString;
    }

    public boolean sendOTPemail()
    {
        login();

        stringOTP = generateOTP();
        stringExpiration = getExpiration(3); //Change expiration time of OTP, in minutes
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        // Email message settings
        String subject = "JK Bank";
        String body = "JK: DO NOT share this OTP with anyone. If unauthorised, call JK hotline." + "\nEnter " + stringOTP + " to proceed." + "\nThis code expires at " + stringExpiration.formatted(formatter);
        try {
            // Create email message 
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO,
                InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);

            // Send email message
            Transport.send(message);
            return true;
            
        } catch (MessagingException e) {
            return false;
            // throw new RuntimeException(e);
        }
    }

    public boolean authenticateOTP(String otp)
    {
        String correctOTP = stringOTP;
        DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime expirationTime = LocalDateTime.parse(stringExpiration, formatter2); // Get current time
        if (correctOTP.equals(otp) && expirationTime.isAfter(LocalDateTime.now())) //Check OTP is not expired and is correct
        {
            return true; 
        }
        else if (correctOTP.equals(otp) == false) //Check if OTP is wrong
        {
            return false;
        }
        else if (expirationTime.isBefore(LocalDateTime.now())) //Check if OTP has expired
        {
            return false;
        }
        return false;
    }


    private static void login()
    {

        // Sender email address and password
        from = "verifybankotp@gmail.com";
        password = "krbgkpozkwvxtxsx";

        // SMTP server settings
        host = "smtp.gmail.com";
        port = "587";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);// Create email session
        session = Session.getInstance(props,
        new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(from, password);
            }
        });
    
    }

    public void sendTransactionHistory(int acct, User theUser)
    {
        login();
        String subject = "Account Transaction History";
        String body = theUser.printAcctTransHistory(acct);

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);
        

        // Create email session
        Session session = Session.getInstance(props,
            new javax.mail.Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, password);
                }
            });

        try {
            // Create email message 
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO,
                InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);

            // Send email message
            Transport.send(message);

            System.out.println("transaction history has been sent"); //Remove OTP value for actual authentication later
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }

    }

}