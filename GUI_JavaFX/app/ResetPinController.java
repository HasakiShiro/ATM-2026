package app;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.AudioClip;
import javafx.fxml.FXML;

public class ResetPinController {
    private Stage stage; // create stage
    private Scene scene; // create scene
    public static boolean otpBypass = true; // For Unit Testing
    // set buzzer sfx file
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    Bank theBank = new Bank("DBS Bank"); // create new object for Bank class
    ATM currAtm = new ATM(); // create new object for ATM class
    sqlquery sql = new sqlquery(); // create new object for sququery class
    sha256 hashing = new sha256(); // create new object for sha256 class

    // ResetPin page attributes
    @FXML
    private Button btnReset;

    @FXML
    private TextField tfResetUuid;

    @FXML
    private TextField tfResetEmail;

    @FXML
    private TextField tfOtp;

    @FXML
    private TextArea taReset;

    @FXML
    private PasswordField pwResetNewPin;

    @FXML
    private PasswordField pwResetCfmPin;

    @FXML
    private Button btnResetConfirm;

    @FXML
    private Button btnGetOtp;

    @FXML
    private Button btnResetBack;

    // Only accepts numeric input
    public void checkResetInput(KeyEvent event) { // on button click
        TextField input = ((TextField) event.getSource()); // set event to TextField
        if (!(event.getCharacter()).matches("[0-9]")) { // if typed character does not match numbers 0-9
            input.setText(""); // clear text
            input.setStyle("-jfx-focus-color: firebrick"); // highlight firebrick color
        } else {
            input.setStyle("-fx-border-color: transparent"); // clear highlight
        }
    }

    // Send OTP
    public void sendOtp(ActionEvent event) { // on button click
        // Retrieve email from TextField and do something
        String tfResetEmailVal = tfResetEmail.getText();
        // Sends the email
        callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
        EmailOTP email = new EmailOTP(tfResetEmailVal); // create new email
        holder.setEmailOTP(email); // set email
        // If email is valid
        if (email.sendOTPemail()) { // if true
            // Enable the disabled buttons, and set their CSS back to normal
            tfOtp.setDisable(false); // set disabled btn back to enabled
            btnReset.setDisable(false);
            // load enabled button css
            btnReset.setStyle("-fx-opacity: 0.75;" + "-fx-background-radius: 5cm;" + "-fx-font-size: 25;");
            taReset.setText("OTP has been sent to your email"); // display message
        }
        // If email is invalid
        else {
            taReset.setText("Invalid email"); // display message
        }
        buzzer.play(); // play buzzer sfx
    }

    // Validate OTP
    public void validateResetOtp(ActionEvent event) throws IOException { // on button click
        String userOTP = tfOtp.getText(); // get user input otp
        callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
        String tfResetUuidVal = tfResetUuid.getText(); // get user inpud uuid
        String tfResetEmailVal = tfResetEmail.getText(); // get user input email
        EmailOTP email = new EmailOTP(tfResetEmailVal); // create new email
        holder.setEmailOTP(email); // set email
        boolean exist = email.authenticateOTP(userOTP); // check if otp matches
        if (otpBypass) { // if true
            exist = true; // set exist to true
        }
        // If OTP matches
        if (exist) { // if true
            // If UUID and Email incorrect
            if (theBank.validateEmail(tfResetUuidVal, tfResetEmailVal)) {
                taReset.setText(""); // clear text
                pwResetNewPin.setVisible(true); // set to visible
                pwResetCfmPin.setVisible(true);
                btnResetConfirm.setVisible(true);
                tfResetUuid.setVisible(false); // set to invisible
                tfResetEmail.setVisible(false);
                btnReset.setVisible(false);
                tfOtp.setDisable(true); // set to disabled
                // Disable button + update disable styling
                btnGetOtp.setDisable(true);
                // load css disabled btn effect
                btnGetOtp.setStyle("-fx-opacity: 0.4;" + "-fx-background-radius: 5cm;" + "-fx-font-size: 25;");
            } else {
                taReset.setText("Incorrect credentials"); // display button
            }
        }
        // If OTP does not match
        else {
            taReset.setText("Invalid OTP"); // display button
        }
        buzzer.play(); // play buzzer sfx
    }

    // Confirm the new pin and navigate to Login
    public void confirmToLogin(ActionEvent event) throws IOException { // on button click
        String tfResetUuidVal = tfResetUuid.getText(); // get uuid
        String pwResetNewPinVal = pwResetNewPin.getText(); // get new pin
        String pwResetCfmPinVal = pwResetCfmPin.getText(); // get confirm pin
        // If New PIN match with Confirm New PIN, and the PINs are 6 digits long
        if (pwResetNewPinVal.equals(pwResetCfmPinVal) && pwResetNewPinVal.length() == 6) {
            // calls the method forgetPassword() from ATM.java, passing in the following
            // parameters
            currAtm.forgetPassword(tfResetUuidVal, pwResetNewPinVal, sql, theBank, hashing);
            // load resource CreateAndLogin.fxml
            Parent root = FXMLLoader.load(getClass().getResource("/FXML/CreateAndLogin.fxml"));
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
            scene = new Scene(root); // create scene
            stage.setScene(scene); // set scene
            stage.show(); // display page
            // CSS file
            scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
            Alert alert = new Alert(AlertType.INFORMATION); // create information alert
            // Set the font style of Alert
            DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
            dialogPane.setId("tfDialogPane"); // set its id
            // set its css
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
            alert.setTitle(""); // set title text
            alert.setHeaderText("PIN reset successful"); // set header text
            alert.setContentText(""); // set content text
            alert.show(); // display alert
        }
        // If PIN not 6 digits long
        else if (pwResetNewPinVal.length() != 6) {
            taReset.setText("PIN must be 6 digits long"); // display message
        } else {
            taReset.setText("PINs do not match"); // display message
        }
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to Login page
    public void switchToLogin(ActionEvent event) throws IOException { // on button click
        // load resource CreateAndLogin.fxml
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/CreateAndLogin.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }
}
