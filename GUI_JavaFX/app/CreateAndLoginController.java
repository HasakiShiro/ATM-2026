package app;

import java.io.IOException;
import java.util.Scanner;

import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.media.AudioClip;
import javafx.fxml.FXML;

public class CreateAndLoginController {
    private Stage stage; // create stage
    private Scene scene; // create scene
    // set buzzer sfx file
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());
    // set welcomeSound sfx file
    AudioClip welcomeSound = new AudioClip(getClass().getResource("/sfx/welcome.mp3").toExternalForm());

    Scanner sc = new Scanner(System.in); // create new object for Scanner class
    Bank theBank = new Bank("DBS Bank"); // create new object for Bank class
    ATM currAtm = new ATM(); // create new object for ATM class
    sqlquery sql = new sqlquery(); // create new object for sqlquery class
    sha256 hashing = new sha256(); // create new object for sha256 class

    String tfUuidval; // create new string
    private static boolean otpBypass = true; // create new static boolean, set to true
    private boolean canRegister = false; // create boolean, set to false
    private boolean hideAlert; // create boolean

    // Login Attributes
    @FXML
    private AnchorPane loginLayer;

    @FXML
    private TextField tfUuid;

    @FXML
    private PasswordField pwPin;

    @FXML
    private TextArea labelLogin;

    @FXML
    private Button btnLogin;

    @FXML
    private Hyperlink hlForgot;
    // End of Login Attributes

    // Slider Attributes
    @FXML
    private AnchorPane sliderLayer;

    @FXML
    private Label sliderToCreate1;

    @FXML
    private Label sliderToCreate2;

    @FXML
    private Button sliderToCreate3;

    @FXML
    private Label sliderToLogin1;

    @FXML
    private Label sliderToLogin2;

    @FXML
    private Button sliderToLogin3;
    // End of Slider Attributes

    // Create Attributes
    @FXML
    private AnchorPane createLayer;

    @FXML
    private TextField tfCreateEmail;

    @FXML
    private TextField tfCreateFn;

    @FXML
    private TextField tfCreateLn;

    @FXML
    private PasswordField pwCreatePin;

    @FXML
    private TextField tfCreateOtp;

    @FXML
    private Button btnCreateRegister;

    @FXML
    private Button btnCreateOtp;
    // End of Create Attributes

    private Client client; // create variable for Client.java

    public CreateAndLoginController() throws IOException { // constructor
        this.client = new Client(); // create new client
    }

    // ------------------------------------------------------------
    // Slider Methods
    // ------------------------------------------------------------

    // Slides the Anchor Pane to Create page
    public void slideToCreate(ActionEvent event) { // on button click
        TranslateTransition slide = new TranslateTransition(); // create new translate transition
        slide.setDuration(Duration.seconds(0.7)); // set duration of animation
        slide.setNode(sliderLayer); // set node to AnchorPane: sliderLayer
        slide.setToX(350); // set X position value
        slide.play(); // play animation
        // Toggle Create/Login slider visibility
        sliderToCreate1.setVisible(false); // set invisible
        sliderToCreate2.setVisible(false);
        sliderToCreate3.setVisible(false);
        sliderToLogin1.setVisible(true); // set visible
        sliderToLogin2.setVisible(true);
        sliderToLogin3.setVisible(true);
        // Make the Login page invisible
        loginLayer.setVisible(false);
        // Clear all the text input in Login page
        tfUuid.setText("");
        pwPin.setText("");
        labelLogin.setText("");
        // Make the Create page visible
        createLayer.setVisible(true);
    }

    // Slides the Anchor Pane to Login page
    public void slideToLogin(ActionEvent event) { // on button click
        TranslateTransition slide = new TranslateTransition(); // create new translate transition
        slide.setDuration(Duration.seconds(0.7)); // set animation duration
        slide.setNode(sliderLayer); // set node to AnchorPane: sliderLayer
        slide.setToX(0); // set X position value
        slide.play(); // play the animation
        // Toggle Create/Login slider visibility
        sliderToCreate1.setVisible(true); // set visible
        sliderToCreate2.setVisible(true);
        sliderToCreate3.setVisible(true);
        sliderToLogin1.setVisible(false); // set invisible
        sliderToLogin2.setVisible(false);
        sliderToLogin3.setVisible(false);
        // Make the Login page visible
        loginLayer.setVisible(true);
        // Make the Create page invisible
        createLayer.setVisible(false);
        // Clear all the text input in Create page
        tfCreateFn.setText("");
        tfCreateLn.setText("");
        tfCreateEmail.setText("");
        pwCreatePin.setText("");
        tfCreateOtp.setText("");
        // Reset all the disabled button to initial state
        tfCreateOtp.setDisable(true); // disable text field
        btnCreateRegister.setDisable(true); // disable button
        // load css for disabled look
        btnCreateRegister.setStyle("-fx-opacity: 0.4;" + "-fx-font-size: 25;" + "-fx-background-radius: 5cm");
    }
    // ------------------------------------------------------------
    // End of Slider Methods
    // ------------------------------------------------------------

    // ------------------------------------------------------------
    // Login Methods
    // ------------------------------------------------------------

    // Only accepts numeric input
    public void checkLoginInput(KeyEvent event) { // on key typed
        TextField input = ((TextField) event.getSource()); // get event of TextField
        if (!(event.getCharacter()).matches("[0-9]")) { // if typed character does not match numbers 0-9
            input.setText(""); // clears the text
            input.setStyle("-jfx-focus-color: firebrick"); // highlight firebrick color
        } else {
            input.setStyle("-fx-border-color: transparent"); // clear the highlight
        }
    }

    public void setUUID(String userID) { // set UUID
        this.tfUuidval = userID;
    }

    // storing of the uuid of the whole session of the login
    public String getUUID() { // get UUID
        return this.tfUuidval;
    }

    public String getPin() { // get pin
        return pwPin.getText();
    }

    // storing of the userInfo for the whole session of the login
    public String[] getUserInfo() { // get uuid from sqlquery.java's getUUID() method
        String[] userName = sql.findUser(getUUID());
        return userName;
    }

    // Validate Login and navigate Home
    public void loginToHome(ActionEvent event) throws IOException { // on button click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Home.fxml")); // load Home.fxml
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // get stage
        // Verify credentials
        String tfUuidVal = tfUuid.getText(); // get user's input UUID
        setUUID(tfUuidVal); // set uuid to the above
        String pwPinVal = pwPin.getText(); // get user's input PIN

        // checking for empty fields
        if (tfUuidVal.equals("") || pwPinVal.equals("")) {
            labelLogin.setText("Please fill in all the fields"); // display message
            buzzer.play(); // play buzzer sfx
        }
        // check if UUID or PIN is not 6 digits long
        else if (tfUuidVal.length() != 6 || pwPinVal.length() != 6) {
            labelLogin.setText("UUID and PIN has to be 6 digits long"); // display message
            buzzer.play(); // play buzzer sfx
        }
        // verify credentials
        else {
            // consolidate details to be sent to server
            String concatString = "login" + "," + tfUuidVal + "," + pwPinVal;
            // send login details to server for authentication
            client.sendRequest(concatString, client.getSocket());

            boolean exist; // create boolean
            try {
                // check with server side to see whether it exists in database
                exist = Boolean.parseBoolean(client.getReply(client.getSocket()));
            } catch (Exception e) {
                labelLogin.setText("Incorrect credentials"); // display message
                exist = false; // set exist to false
            }

            // If UUID and PIN matches the system's
            if (exist) {
                // Call another controller's (HomeController) method .displayName(), and pass in
                // the data from here
                // get resource of Home.fxml
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/FXML/Home.fxml"));
                root = loader.load(); // load resource
                callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
                holder.setSql(sql); // call setSql() method from callClass.java
                holder.setATM(currAtm);
                holder.setBank(theBank);
                holder.setHashing(hashing);
                // call findUser() method from sqlquery.java, create as new user, and set
                // currUser variable to the following
                User currUser = new User(sql.findUser(tfUuidVal));
                holder.setUser(currUser); // call setUser() method from callClass.java

                Account currAccount = new Account(currUser.getFirstName(), theBank); // create new account
                holder.setAccount(currAccount); // call setAccount() method from callClass.java

                Limit limit = new Limit(); // create new limit
                holder.setLimit(limit); // call setLimit() method from callClass.java
                // call method initUserInfo from ATM.java, passing in the following inputs
                currAtm.initUserInfo(sql, tfUuidVal, theBank, hashing, currUser, currAccount, limit);

                // Calling HomeController's method displayName()
                HomeController homeController = loader.getController();
                homeController.displayName();

                // Then continue changing scene as per normal
                scene = new Scene(root); // create scene
                stage.setScene(scene); // set scene
                stage.show(); // display stage
                // CSS file
                scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // load css
                welcomeSound.play(); // play welcomeSound sfx
            }
            // If UUID or PIN does not match the system's
            else {
                labelLogin.setText("Incorrect credentials"); // display message
                buzzer.play(); // play buzzer sfx
            }
        }
    }

    // Navigation to ResetPin
    public void switchToResetPin(ActionEvent event) throws IOException { // on button click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/ResetPin.fxml")); // load resource ResetPin.fxml
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }
    // ------------------------------------------------------------
    // End of Login Methods
    // ------------------------------------------------------------

    // ------------------------------------------------------------
    // Create Methods
    // ------------------------------------------------------------

    // Send OTP
    public void sendCreateOtp(ActionEvent event) { // on button click
        // Retrieve email from TextField and do something
        String tfCreateEmailVal = tfCreateEmail.getText(); // this is the string
        // Sends the email
        callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
        EmailOTP email = new EmailOTP(tfCreateEmailVal); // create new email with the email input by user
        holder.setEmailOTP(email); // set email to the above
        // If email is valid
        if (email.sendOTPemail()) { // if true
            // Enable the disabled buttons, and set their CSS back to normal
            tfCreateOtp.setDisable(false);
            btnCreateRegister.setDisable(false);
            // reset css for enabled look
            btnCreateRegister.setStyle("-fx-opacity: 0.75;" + "-fx-background-radius: 5cm;" + "-fx-font-size: 25;");
            // Alert box
            Alert alert = new Alert(AlertType.INFORMATION); // create alert
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK); // lookup OK button of alert
            okButton.setId("tfOkButton"); // set its id
            // Set the font style of Alert
            DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
            // set css of dialogPane
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
            alert.setTitle(""); // set alert title text
            alert.setHeaderText("OTP"); // set alert header text
            alert.setContentText("OTP has been sent to your email"); // set alert content text
            alert.show(); // show alert
        }
        // If email is invalid
        else {
            Alert alert = new Alert(AlertType.WARNING); // create warning alert
            // Set the font style of Alert
            DialogPane dialogPane = alert.getDialogPane(); // get dialogpane
            dialogPane.setId("tfDialogPane"); // set its id
            // apply css
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
            alert.setHeaderText("Invalid email"); // set header text
            alert.setContentText("Please enter a valid email"); // set content text
            alert.show(); // show alert
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK); // lookup OK button of alert
            okButton.setId("tfOkButton"); // set its id
        }
        buzzer.play(); // play buzzer sfx
    }

    // Only accepts numeric input
    public void checkCreateInput(KeyEvent event) { // on key typed
        TextField input = ((TextField) event.getSource()); // set event to TextField
        if (!(event.getCharacter()).matches("[0-9]")) { // if typed character does not match numbers 0-9
            input.setText(""); // clear text
            // highlight firebrick color, set font size
            input.setStyle("-jfx-focus-color: firebrick;" + "-fx-font-size: 20;");
        } else {
            // clear highlight color, set font size
            input.setStyle("-fx-border-color: transparent;" + "-fx-font-size: 20;");
        }
    }

    public boolean isOtpBypass() { // get otpBypass
        return this.otpBypass;
    }

    public static void setOtpBypass(boolean otpBypass) { // set otpBypass
        CreateAndLoginController.otpBypass = otpBypass;
    }

    public void setHideAlert(boolean hideAlert) { // set hideAlert
        this.hideAlert = hideAlert;
    }

    public boolean isHideAlert() { // get hideAlert
        return hideAlert;
    }

    public boolean getCanRegister() { // get canRegister
        return this.canRegister;
    }

    // Register
    public void register(ActionEvent event) throws InterruptedException, IOException { // on button click
        String tfCreateFnVal = tfCreateFn.getText(); // get user input firstname
        String tfCreateLnVal = tfCreateLn.getText(); // get user input lastname
        String tfCreateEmailVal = tfCreateEmail.getText(); // get user input email
        String pwCreatePinVal = pwCreatePin.getText(); // get user input pin
        String userOTP = tfCreateOtp.getText(); // get user input otp

        callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
        EmailOTP email = new EmailOTP(tfCreateEmailVal); // create new email using user's input email
        holder.setEmailOTP(email); // set email
        boolean exist = email.authenticateOTP(userOTP); // check whether otp returns TRUE

        System.out.println("otpbypass is" + otpBypass); // prints otpBypass
        if (otpBypass) { // if true
            exist = true; // set exist to true
        } else {
            System.out.println("bypass failed");
        }

        // consolidate register info to be sent to server to update to database
        String concatString = "register" + "," + tfCreateFnVal + "," + tfCreateLnVal + "," + tfCreateEmailVal + ","
                + pwCreatePinVal;

        // If OTP matches
        if (exist && !tfCreateFnVal.equals("") && !tfCreateLnVal.equals("")
                && !tfCreateEmailVal.equals("") && pwCreatePinVal.length() == 6) {

            // send register details to server
            client.sendRequest(concatString, client.getSocket());
            // Alert box to display user's UUID
            Alert alert = new Alert(AlertType.INFORMATION);
            // Set the font style of Alert
            DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
            dialogPane.setId("tfDialogPane"); // set its id
            // set its css
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
            alert.setTitle("Success"); // set title text
            alert.setHeaderText("Account creation success"); // set header text
            alert.setContentText("Your UUID is " + client.getReply(client.getSocket())); // set content text
            alert.show(); // display alert
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK); // lookup OK button of alert
            okButton.setId("tfOkButton"); // set its id
            // disable button to prevent spam account creation
            btnCreateRegister.setDisable(true);
            // loads the disabled button css
            btnCreateRegister.setStyle("-fx-opacity: 0.4;" + "-fx-font-size: 25;" + "-fx-background-radius: 5cm");
        }
        // If OTP does not match
        else if (!exist) { // if exist is false
            canRegister = false; // set canRegister to false
            Alert alert = new Alert(AlertType.WARNING); // create warning alert
            // Set the font style of Alert
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK); // lookup ok button
            okButton.setId("tfOkButton"); // set its id
            DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
            dialogPane.setId("tfDialogPane"); // set its id
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // set its
                                                                                                              // css
            alert.setHeaderText("Invalid OTP"); // set header text
            alert.show(); // show alert
        }
        // If PIN not 6 digits long
        else if (pwCreatePinVal.length() != 6) {
            canRegister = false; // set canRegister to false
            Alert alert = new Alert(AlertType.WARNING); // create warning alert
            // Set the font style of Alert
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK); // lookup OK button
            okButton.setId("tfOkButton"); // set its id
            DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
            dialogPane.setId("tfDialogPane"); // set its id
            // set its css
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
            alert.setHeaderText("PIN must be 6 digits long"); // display message
            alert.show(); // display alert
        }
        // If any TextField (First name, Last name, Email, PIN) is left empty
        else {
            canRegister = false; // set canRegister to false
            Alert alert = new Alert(AlertType.WARNING); // create warning alert
            // Set the font style of Alert
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK); // lookup OK btn
            okButton.setId("tfOkButton"); // set its id
            DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
            dialogPane.setId("tfDialogPane"); // set its id
            // set its css
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
            alert.setHeaderText("Please fill in all the fields"); // display message
            alert.show(); // display alert
        }
        buzzer.play(); // play buzzer sfx
    }
    // ------------------------------------------------------------
    // End of Create Methods
    // ------------------------------------------------------------

}
