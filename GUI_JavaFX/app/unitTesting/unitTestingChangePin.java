package app.unitTesting;

import org.junit.Test;
import static org.junit.Assert.*;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit.ApplicationTest;

import app.AuthenticatePinController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;

public class unitTestingChangePin extends ApplicationTest{

    FxRobot robot = new FxRobot();

    final String UUID_ID = "#tfUuid";
    final String PW_ID = "#pwPin";
    final String AUTHEN_OK_ID = "#tfOkButton";
    final String DIALOG_PANE_ID = "#tfDialogPane";

    final String AUTHEN_OTP_ID = "#pwAuthenticate";
    final String CURRENT_PW_ID = "#pwCurrent";
    final String NEW_PW_ID = "#pwNew";
    final String CONFIRM_NEW_PW_ID = "#pwConfirmNew";

    final String LOGIN_ID = "#btnLogin";
    final String HOME_AUTHEN_ID = "#btnHomeAuthen";
    final String AUTHEN_GET_OTP_ID = "#btnAuthenGetOtp";
    final String AUTHEN_ID = "#btnAuthen";
    final String SETTINGS_CHANGE_ID = "#btnSettingsChange";
    final String OK_ID = "#btnOk";
    final String CHANGE_PIN_ID = "#btnChangePin";

    final String VALID_UUID = "020264"; // This has to be changed to an existing UUID in the local database
    final String VALID_PW = "123456"; // This has to be changed to the correct password for VALID_UUID
    final String RANDOM_OTP = "111111";

    final String CORRECT_CUR_PW = VALID_PW;
    final String WRONG_CUR_PW= "123455"; // This has to be changed to the wrong password for VALID_UUID
    final String NEW_WRONG_PW_5CHAR = "12345";

    final String NEW_VALID_PW= "123456";
    final String NEW_WRONG_PW = "123455";

    static AuthenticatePinController pinController = new AuthenticatePinController();
    

    @Override
    public void start (Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getClassLoader().getResource("FXML/CreateAndLogin.fxml"));
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
        stage.setScene(scene);
        stage.toFront();
        stage.show();
        stage.setOnCloseRequest(e -> Platform.exit());
    }   

    @BeforeClass
    public static void initialize() {
        AuthenticatePinController.setOtpBypass(true); // Make it so that any OTP works, for unit testing 
    }

    @AfterClass
    public static void clear() {
        AuthenticatePinController.setOtpBypass(false); // Cleanup, reset variable to default
    }

    @Test
    public void testCheckChangePinInput(){
        robot.clickOn(UUID_ID).write(VALID_UUID); // Login
        robot.clickOn(PW_ID).write(VALID_PW);
        robot.clickOn(LOGIN_ID);
        robot.clickOn(HOME_AUTHEN_ID); // Enter settings page
        robot.clickOn(AUTHEN_GET_OTP_ID); // Simulate an OTP sent to email
        robot.clickOn(AUTHEN_OK_ID);
        robot.clickOn(AUTHEN_OTP_ID).write(RANDOM_OTP); // Enter an arbitary OTP
        robot.clickOn(AUTHEN_ID); 
        robot.clickOn(SETTINGS_CHANGE_ID); // Confirm OTP, go to change password scene
        
        // Test current password is wrong
        robot.clickOn(CURRENT_PW_ID).write(WRONG_CUR_PW);
        robot.clickOn(NEW_PW_ID).write(NEW_VALID_PW);
        robot.clickOn(CONFIRM_NEW_PW_ID).write(NEW_VALID_PW);
        robot.clickOn(CHANGE_PIN_ID);
        DialogPane d = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d.getContentText().matches("Incorrect PIN / PIN does not match"));
        sleep(1000);
        robot.clickOn(OK_ID);
        clearInputFields(CURRENT_PW_ID);
        // Test password do not match
        clearInputFields(NEW_PW_ID);
        robot.clickOn(CURRENT_PW_ID).write(CORRECT_CUR_PW);
        robot.clickOn(NEW_PW_ID).write(NEW_WRONG_PW);
        robot.clickOn(CHANGE_PIN_ID);
        assertEquals(true, d.getContentText().matches("Incorrect PIN / PIN does not match"));
        sleep(1000);
        robot.clickOn(OK_ID);
        clearInputFields(NEW_PW_ID);
        // Test password do not match
        clearInputFields(CONFIRM_NEW_PW_ID);
        robot.clickOn(NEW_PW_ID).write(NEW_VALID_PW);
        robot.clickOn(CONFIRM_NEW_PW_ID).write(NEW_WRONG_PW);
        robot.clickOn(CHANGE_PIN_ID);
        assertEquals(true, d.getContentText().matches("Incorrect PIN / PIN does not match"));
        sleep(1000);
        robot.clickOn(OK_ID);
        clearInputFields(CONFIRM_NEW_PW_ID);
        // Test password not 6 digit, is 5 digit
        clearInputFields(NEW_PW_ID);
        robot.clickOn(NEW_PW_ID).write(NEW_WRONG_PW_5CHAR);
        robot.clickOn(CONFIRM_NEW_PW_ID).write(NEW_WRONG_PW_5CHAR);
        robot.clickOn(CHANGE_PIN_ID);
        DialogPane d1 = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d1.getHeaderText().matches("PIN must be 6 digits long"));
        sleep(1000);
        robot.clickOn(OK_ID);
        clearInputFields(NEW_PW_ID);
        clearInputFields(CONFIRM_NEW_PW_ID);
        // Test empty password field
        robot.clickOn(CHANGE_PIN_ID);
        DialogPane d2 = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d2.getContentText().matches("Please enter new PINs"));
        sleep(1000);
        robot.clickOn(OK_ID);
        // Test successfully chcanged password
        robot.clickOn(NEW_PW_ID).write(NEW_VALID_PW);
        robot.clickOn(CONFIRM_NEW_PW_ID).write(NEW_VALID_PW);
        robot.clickOn(CHANGE_PIN_ID);
        DialogPane d3 = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d3.getContentText().matches("Your PIN has been changed successfully"));
        sleep(1000);
        robot.clickOn(OK_ID);

    }

    private void clearInputFields(String field) { // Method to delete 10 characters from input field
        final int NUM_CHARS_TO_ERASE = 10;
        clickOn(field).eraseText(NUM_CHARS_TO_ERASE);
    }
}