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
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.AudioClip;
import javafx.fxml.FXML;

public class AuthenticatePinController {
    private Stage stage; // create stage
    private Scene scene; // create scene
    // set buzzer sfx to following file
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // all attributes of the AuthenticatePin page
    @FXML
    private PasswordField pwAuthenticate;

    @FXML
    private Button btnAuthen;

    @FXML
    private Button btnAuthenGetOtp;

    @FXML
    private Button btnAuthenBack;

    private User currUser; // create variable for User.java

    private boolean exist; // create a boolean

    private static boolean otpBypass = false; // create a static boolean and set value to false

    // Generate otp
    public void getAuthenOtp() {
        callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
        currUser = holder.getUser();
        // Sends the email
        EmailOTP email = new EmailOTP(currUser.getEmail()); // get email of current user
        holder.setEmailOTP(email); // set email to the following
        email.sendOTPemail(); // send the email
        btnAuthen.setDisable(false); // enable the disabled buttons
        // set their CSS back to normal
        btnAuthen.setStyle("-fx-opacity: 0.75;" + "-fx-background-radius: 5cm;" + "-fx-font-size: 36;");
        pwAuthenticate.setDisable(false); // enable the disabled buttons
        // Alert box
        Alert alert = new Alert(AlertType.INFORMATION); // create alert
        // Set the font style of Alert
        DialogPane dialogPane = alert.getDialogPane(); // get dialog pane of alert box
        dialogPane.setId("tfDialogPane"); // set id of dialogane to the following
        // apply css to DialogPane
        dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
        alert.setTitle(""); // set alert title to the following
        alert.setHeaderText("OTP"); // set alert header to the following
        alert.setContentText("OTP has been sent to your email"); // set alert content to the following
        alert.show(); // display alert
        // create variable for OK button in alert
        Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setId("tfOkButton"); // set its id to the following
    }

    // Only accepts numeric and . input
    public void checkAuthenInput(KeyEvent event) { // upon key typed
        PasswordField input = ((PasswordField) event.getSource()); // set event to PasswordField
        if (!(event.getCharacter()).matches("[0-9]")) { // if the typed character don't match numbers 0-9
            input.setText(""); // clear the whole text
            input.setStyle("-jfx-focus-color: firebrick"); // highlight firebrick color
        } else {
            input.setStyle("-fx-border-color: transparent"); // clear the highlight
        }
    }

    public void setExist(Boolean e) {
        this.exist = e; // set exist to boolean input e
    }

    public boolean getExist() {
        return this.exist; // get exist
    }

    public boolean isOtpBypass() {
        return this.otpBypass; // get otpBypass
    }

    public static void setOtpBypass(boolean otpBypass) {
        AuthenticatePinController.otpBypass = otpBypass; // set .otpBypass to boolean input otpBypass
    }

    // Authenticates pin
    public void authenticatePin(ActionEvent event) throws IOException { // on button click
        callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
        currUser = holder.getUser();
        EmailOTP email = new EmailOTP(currUser.getEmail()); // get email of current user
        holder.setEmailOTP(email); // set email to the following
        // set exist to the text of PasswordField: pwAuthenticate after passing into
        // authenticateOTP() method in EmailOTP.java
        setExist(email.authenticateOTP(pwAuthenticate.getText()));

        System.out.println("otpbypass is" + otpBypass); // print out otpBypass
        if (otpBypass) { // if true
            setExist(true); // set exist to true
        } else {
            System.out.println("bypass failed");
        }

        // If OTP matches
        if (getExist()) { // if true
            Parent root = FXMLLoader.load(getClass().getResource("/FXML/Settings.fxml")); // load the resource
                                                                                          // Settings.fxml
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set the stage
            scene = new Scene(root); // create the scene
            stage.setScene(scene); // set the scene
            stage.show(); // display the scene
            // CSS file
            scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
        }
        // If pin doesn't match
        else {
            Alert alert = new Alert(AlertType.WARNING); // create alert
            // Set the font style of Alert
            DialogPane dialogPane = alert.getDialogPane(); // get DialogPane
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // css
                                                                                                              // DialogPane
            alert.setHeaderText("Please try again"); // set header text
            alert.setContentText("Incorrect OTP"); // set content text
            alert.show(); // display alert
        }
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to Home page
    public void switchToHome(ActionEvent event) throws IOException { // on button click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Home.fxml")); // load resource Home.fxml
        // Call another controller's (HomeController) method .displayName(), and pass in
        // the data from here
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/FXML/Home.fxml"));
        root = loader.load(); // load Home.fxml
        HomeController homeController = loader.getController(); // get controller from HomeController.java
        homeController.displayName(); // call method displayName() from Home.java
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display stage
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // load css
        buzzer.play(); // play buzzer sfx
    }
}
