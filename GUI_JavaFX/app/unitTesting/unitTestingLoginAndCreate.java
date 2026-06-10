package app.unitTesting;

    import org.junit.Test;
    import static org.junit.Assert.*;

import java.io.IOException;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit.ApplicationTest;

import app.Client;
import app.CreateAndLoginController;
import app.EmailOTP;
import app.callClass;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class unitTestingLoginAndCreate extends ApplicationTest { // this is not working yett

    FxRobot robot = new FxRobot();

    // Register
    final String REGISTER_BUTTON = "#btnCreateRegister";
    final String FN_FIELD_ID = "#tfCreateFn";
    final String LN_FIELD_ID = "#tfCreateLn";
    final String R_PASSWORD_FIELD_ID = "#pwCreatePin";
    final String OTP_FIELD_ID = "#tfCreateOtp";
    final String OK_BUTTON_ID = "#tfOkButton";
    final String DIALOG_PANE_ID = "#tfDialogPane";
    final String OK_OTP_BUTTON_ID = "tfOkOtpButton";
    final String OK_PIN_BUTTON_ID = "#tfOkPinButton";
    final String OK_EMPTY_BUTTON_ID = "#tfOkEmptyButton";
    final String OTP_BUTTON = "#btnCreateOtp";
    final String FIRST_NAME = "Ro";
    final String LAST_NAME = "bot";
    final String EMAIL_FIELD_ID = "#tfCreateEmail";
    final String VALID_EMAIL = "qkjinghui@gmail.com";
    final String INVALID_EMAIL = "asdasf";
    final String RANDOM_OTP = "111111";

    // Login
    final String LOGIN_REGISTER_BUTTON = "#sliderToCreate3";
    final String UUID_FIELD_ID = "#tfUuid";
    final String PASSWORD_FIELD_ID = "#pwPin";
    final String LOGIN_TEXT = "#labelLogin";
    final String LOGIN_BUTTON = "#btnLogin";
    final String VALID_UUID = "020264"; // This has to be changed to an existing UUID in the local database
    final String INVALID_UUID_7CHAR = "1234567";
    final String INVALID_UUID = "999999";
    final String INVALID_UUID_LETTERS = "abcdef";
    final String VALID_PASSWORD = "123456"; // This has to be changed to the correct password for VALID_UUID
    final String WRONG_PASSWORD = "964262";
    final String INVALID_PASSWORD_5CHAR = "12345";
    final String INVALID_PASSWORD_7CHAR = "1234567";
    final String INVALID_PASSWORD_20CHAR = "01234567890123456789";
    final String INVALID_PASSWORD_NOT_DIGIT = "abcdef";

    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getClassLoader().getResource("FXML/CreateAndLogin.fxml"));
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
        stage.setScene(scene);
        stage.toFront();
        stage.show();
        stage.setOnCloseRequest(e -> Platform.exit());
    }

    @BeforeClass
    public static void initialize() throws IOException {
        CreateAndLoginController.setOtpBypass(true); // Make it so that any OTP works, for unit testing 
    }

    @AfterClass
    public static void clear() {
        CreateAndLoginController.setOtpBypass(false); // Cleanup, reset variable to default
    }

    @Test
    public void testSendCreateOtp() {
        robot.clickOn(LOGIN_REGISTER_BUTTON); // Change to register scene
        sleep(100);
        robot.clickOn(EMAIL_FIELD_ID).write(INVALID_EMAIL); // Testing an invalid email type
        robot.clickOn(OTP_BUTTON);
        callClass holder = callClass.getInstance();
        EmailOTP email = new EmailOTP(EMAIL_FIELD_ID);
        holder.setEmailOTP(email);
        email.sendOTPemail();
        assertEquals(false, email.sendOTPemail());
    }

    @Test
    public void testRegisterCorrect() {
        robot.clickOn(LOGIN_REGISTER_BUTTON); // Change to register scene
        sleep(100);
        //Quick test for successful inputs
        robot.clickOn(FN_FIELD_ID).write(FIRST_NAME);
        robot.clickOn(LN_FIELD_ID).write(LAST_NAME);
        robot.clickOn(EMAIL_FIELD_ID).write(VALID_EMAIL);
        robot.clickOn(R_PASSWORD_FIELD_ID).write(VALID_PASSWORD);
        robot.clickOn(OTP_BUTTON);
        robot.clickOn(OK_BUTTON_ID);
        robot.clickOn(OTP_FIELD_ID).write(RANDOM_OTP);
        robot.clickOn(REGISTER_BUTTON);
        DialogPane d = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d.getHeaderText().matches("Account creation success"));
        robot.clickOn(OK_BUTTON_ID);
    }

    @Test
    public void testRegister() {
        robot.clickOn(LOGIN_REGISTER_BUTTON); // Change to register scene
        sleep(100);
        // Test empty field "First Name"
        robot.clickOn(LN_FIELD_ID).write(LAST_NAME);
        robot.clickOn(EMAIL_FIELD_ID).write(VALID_EMAIL);
        robot.clickOn(R_PASSWORD_FIELD_ID).write(VALID_PASSWORD);
        robot.clickOn(OTP_BUTTON);
        robot.clickOn(OK_BUTTON_ID);
        robot.clickOn(OTP_FIELD_ID).write(RANDOM_OTP);
        robot.clickOn(REGISTER_BUTTON);
        sleep(100);
        DialogPane d = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d.getHeaderText().matches("Please fill in all the fields"));
        sleep(100);
        robot.clickOn(OK_BUTTON_ID);
        // Test empty field "Last Name"
        robot.clickOn(FN_FIELD_ID).write(FIRST_NAME);
        clearInputFields(LAST_NAME);
        robot.clickOn(REGISTER_BUTTON);
        DialogPane d1 = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d1.getHeaderText().matches("Please fill in all the fields"));
        sleep(100);
        robot.clickOn(OK_BUTTON_ID);
        // Test pin too short (Boundaries)
        robot.clickOn(LN_FIELD_ID).write(LAST_NAME);
        clearInputFields(R_PASSWORD_FIELD_ID);
        robot.clickOn(R_PASSWORD_FIELD_ID).write(INVALID_PASSWORD_5CHAR);
        robot.clickOn(REGISTER_BUTTON);
        DialogPane d2 = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d2.getHeaderText().matches("PIN must be 6 digits long"));
        sleep(100);
        robot.clickOn(OK_BUTTON_ID);
        // Test pin too long (Boundaries)
        clearInputFields(R_PASSWORD_FIELD_ID);
        robot.clickOn(R_PASSWORD_FIELD_ID).write(INVALID_PASSWORD_7CHAR);
        robot.clickOn(REGISTER_BUTTON);
        DialogPane d3 = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d3.getHeaderText().matches("PIN must be 6 digits long"));
        sleep(100);
        robot.clickOn(OK_BUTTON_ID);
        // Test pin too long (Limits)
        clearInputFields(R_PASSWORD_FIELD_ID);
        robot.clickOn(R_PASSWORD_FIELD_ID).write(INVALID_PASSWORD_20CHAR);
        robot.clickOn(REGISTER_BUTTON);
        DialogPane d4 = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d4.getHeaderText().matches("PIN must be 6 digits long"));
        sleep(100);
        robot.clickOn(OK_BUTTON_ID);
        //Test success
        clearInputFields(R_PASSWORD_FIELD_ID);
        robot.clickOn(R_PASSWORD_FIELD_ID).write(VALID_PASSWORD);
        robot.clickOn(REGISTER_BUTTON);
        DialogPane d5 = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d5.getHeaderText().matches("Account creation success"));
        sleep(100);
    }

    @Test
    public void testCheckLoginUuidInput() {

        // Test if textbox is all digits
        robot.clickOn(UUID_FIELD_ID).write(VALID_UUID);
        TextField t = robot.lookup(UUID_FIELD_ID).query();
        assertEquals(true, t.getText().matches("[0-9]+"));
        clearInputFields(UUID_FIELD_ID);

        // Test if textbox cannot have letters
        robot.clickOn(UUID_FIELD_ID).write(INVALID_UUID_LETTERS);
        TextField t1 = robot.lookup(UUID_FIELD_ID).query();
        assertEquals(false, t1.getText().matches("[0-9]+"));
        assertEquals(true, t1.getText().matches("")); // Textbox should be empty, invalid input
        clearInputFields(UUID_FIELD_ID);
    }

    @Test
    public void loginToHome() throws IOException {
        // Existing UUID, wrong password
        robot.clickOn(UUID_FIELD_ID).write(VALID_UUID);
        robot.clickOn(PASSWORD_FIELD_ID).write(INVALID_PASSWORD_5CHAR);
        robot.clickOn(LOGIN_BUTTON);
        TextArea l = robot.lookup(LOGIN_TEXT).query();
        assertEquals(true, l.getText().matches("UUID and PIN has to be 6 digits long"));
        clearInputFields(UUID_FIELD_ID);
        clearInputFields(PASSWORD_FIELD_ID);

        // UUID not 6 letter, password exist for a different UUID
        robot.clickOn(UUID_FIELD_ID).write(INVALID_UUID_7CHAR);
        robot.clickOn(PASSWORD_FIELD_ID).write(VALID_PASSWORD);
        robot.clickOn(LOGIN_BUTTON);
        TextArea l1 = robot.lookup(LOGIN_TEXT).query();
        assertEquals(true, l1.getText().matches("UUID and PIN has to be 6 digits long"));
        clearInputFields(UUID_FIELD_ID);
        clearInputFields(PASSWORD_FIELD_ID);

        // UUID does not exist, all letters, password exist for a different UUID
        robot.clickOn(UUID_FIELD_ID).write(INVALID_UUID);
        robot.clickOn(PASSWORD_FIELD_ID).write(VALID_PASSWORD);
        robot.clickOn(LOGIN_BUTTON);
        TextArea l2 = robot.lookup(LOGIN_TEXT).query();
        assertEquals(true, l2.getText().matches("Incorrect credentials"));
        clearInputFields(UUID_FIELD_ID);
        clearInputFields(PASSWORD_FIELD_ID);

        // Successful Login
        robot.clickOn(UUID_FIELD_ID).write(VALID_UUID);
        robot.clickOn(PASSWORD_FIELD_ID).write(VALID_PASSWORD);
        robot.clickOn(LOGIN_BUTTON);
        sleep(5000);
    }

    @Test
    public void testCheckLoginPinInput() {
        testCheckPinInput(PASSWORD_FIELD_ID); // Test pin input types
    }

    @Test
    public void testCheckRegisterPinInput() {
        robot.clickOn(LOGIN_REGISTER_BUTTON);
        sleep(100);
        testCheckPinInput(R_PASSWORD_FIELD_ID); // Test pin input types
    }

    public void testCheckPinInput(String field) {
        // Test if 6 character pin works, should work
        robot.clickOn(field).write(VALID_PASSWORD);
        PasswordField p = robot.lookup(field).query();
        assertEquals(true, p.getText().matches("[0-9]+"));
        assertEquals(true, p.getText().length() == 6);
        clearInputFields(field);

        // Test if non digits work
        robot.clickOn(field).write(INVALID_PASSWORD_NOT_DIGIT);
        PasswordField p3 = robot.lookup(field).query();
        assertEquals(false, p3.getText().matches("[0-9]+"));
        clearInputFields(field);
    }

    private void clearInputFields(String field) {
        final int NUM_CHARS_TO_ERASE = 10;
        clickOn(field).eraseText(NUM_CHARS_TO_ERASE); // Delete 10 characters from input box
    }
}