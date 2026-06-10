package app.unitTesting;

import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.BeforeClass;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit.ApplicationTest;

import app.ResetPinController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class unitTestingResetPin extends ApplicationTest{

    FxRobot robot = new FxRobot();
    //private static CreateAndLoginController createLogin;

    final String FORGOT_BUTTON_ID = "#hlForgot";
    final String RESET_UUID_ID = "#tfResetUuid";
    final String RESET_EMAIL_ID = "#tfResetEmail";
    final String OTP_ID = "#tfOtp";
    final String RESET_TEXT_ID = "#taReset";
    final String GET_OTP_ID = "#btnGetOtp";
    final String RESET_ID = "#btnReset";
    final String RESET_CONFIRM_ID = "#btnResetConfirm";
    
    
    final String NEW_PIN_ID = "#pwResetNewPin";
    final String CFM_PIN_ID = "#pwResetCfmPin";
    final String DIALOG_PANE_ID = "#tfDialogPane";
    final String VALID_UUID = "020264";
    final String INVALID_UUID = "999999";
    final String RANDOM_OTP = "111111";
    final String VALID_EMAIL = "qkjinghui@gmail.com";
    final String INVALID_EMAIL = "qkjinghui";
    final String VALID_PASSWORD = "123456";
    final String NEW_VALID_PASSWORD = "123456";
    final String NEW_WRONG_PASSWORD = "123455";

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
        ResetPinController.otpBypass = true; // Make it so that any OTP works, for unit testing 
    }

    @Test
    public void checkResetInput() {
        //Test invalid email
        robot.clickOn(FORGOT_BUTTON_ID); // Change scene to forget password
        robot.clickOn(RESET_UUID_ID).write(VALID_UUID);
        robot.clickOn(RESET_EMAIL_ID).write(INVALID_EMAIL);
        robot.clickOn(GET_OTP_ID);
        TextArea t = robot.lookup(RESET_TEXT_ID).query();
        assertEquals(true, t.getText().matches("Invalid email"));
        sleep(2000);
        //Test invalid UUID
        clearInputFields(RESET_EMAIL_ID);
        clearInputFields(RESET_UUID_ID);
        robot.clickOn(RESET_UUID_ID).write(INVALID_UUID);
        robot.clickOn(RESET_EMAIL_ID).write(VALID_EMAIL);
        robot.clickOn(GET_OTP_ID);
        robot.clickOn(OTP_ID).write(RANDOM_OTP);
        robot.clickOn(RESET_ID);
        TextArea t1 = robot.lookup(RESET_TEXT_ID).query();
        assertEquals(true, t1.getText().matches("Incorrect credentials"));
        sleep(2000);
        //Test valid UUID and email
        clearInputFields(RESET_UUID_ID);
        robot.clickOn(RESET_UUID_ID).write(VALID_UUID);
        robot.clickOn(RESET_ID); // Change scene to reset password
        sleep(2000);
        //Test not matching password
        robot.clickOn(NEW_PIN_ID).write(NEW_VALID_PASSWORD);
        robot.clickOn(CFM_PIN_ID).write(NEW_WRONG_PASSWORD);
        robot.clickOn(RESET_CONFIRM_ID);
        assertEquals(true, t.getText().matches("PINs do not match"));
        sleep(2000);
        //Test matching password
        clearInputFields(CFM_PIN_ID);
        robot.clickOn(CFM_PIN_ID).write(NEW_VALID_PASSWORD);
        robot.clickOn(RESET_CONFIRM_ID);
        sleep(2000);
        DialogPane d = robot.lookup(DIALOG_PANE_ID).query();
        assertEquals(true, d.getHeaderText().matches("PIN reset successful"));
    }

    //Test invalid OTP

    private void clearInputFields(String field) {
        final int NUM_CHARS_TO_ERASE = 20;
        clickOn(field).eraseText(NUM_CHARS_TO_ERASE); // Delete 20 characters from text input
    }

        
    
}
