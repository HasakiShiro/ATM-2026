package app.unitTesting;

import org.junit.Test;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit.ApplicationTest;


import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.stage.Stage;

import static org.junit.Assert.*;

import java.io.IOException;
import java.math.BigDecimal;

import org.junit.After;

public class unitTestingDeposit extends ApplicationTest {
    
    FxRobot robot = new FxRobot();
    private double amountDouble;
    private TextField amountTest;

    final String UUID_ID = "#tfUuid";
    final String PW_ID = "#pwPin";

    final String LOGIN_ID = "#btnLogin";
    final String HOME_DEPOSIT_ID = "#btnHomeDeposit";
    final String DEPOSIT_ACCOUNT_CB = "#cbDepositAccount";
    final String DEPOSIT_AMOUNT_ID = "#tfDepositAmount";
    final String BACK_BTN = "#btnDepositBack";
    final String EMPTY_STRING = "";

    final String VALID_UUID = "020264"; // This has to be changed to an existing UUID in the local database
    final String VALID_PW = "123456"; // This has to be changed to the correct password for VALID_UUID
    final String AMOUNT_TWO_DP = "34.12";
    final String AMOUNT_THREE_DP = "34.123";
    final String AMOUNT_LETTERS = "abcd";
    final String AMOUNT_SPEC_CHAR = "!@#$%";

    @Override
    public void start (Stage stage) throws Exception, IOException {
        Parent root = FXMLLoader.load(getClass().getClassLoader().getResource("FXML/CreateAndLogin.fxml"));
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm());
        stage.setScene(scene);
        stage.toFront();
        stage.show();
        stage.setOnCloseRequest(e -> Platform.exit());
    }

    @Test
    public void testAmountInput() throws IOException
    {

        robot.clickOn(UUID_ID).write(VALID_UUID);
        robot.clickOn(PW_ID).write(VALID_PW);
        robot.clickOn(LOGIN_ID); // Login
        robot.clickOn(HOME_DEPOSIT_ID); // Enter deposit scene
        robot.clickOn(DEPOSIT_ACCOUNT_CB).clickOn(EMPTY_STRING); // Select first account in drop down box
        // Test if two digit works
        robot.clickOn(DEPOSIT_AMOUNT_ID).write(AMOUNT_TWO_DP); 
        amountTest = robot.lookup(DEPOSIT_AMOUNT_ID).query();
        amountDouble = Double.parseDouble(amountTest.getText());
        assertTrue(BigDecimal.valueOf(amountDouble).scale() >= 2);
        robot.clickOn(DEPOSIT_AMOUNT_ID).eraseText(10);
        // Test if three digit works
        robot.clickOn(DEPOSIT_AMOUNT_ID).write(AMOUNT_THREE_DP);
        amountTest = robot.lookup(DEPOSIT_AMOUNT_ID).query();
        amountDouble = Double.parseDouble(amountTest.getText());
        assertTrue(BigDecimal.valueOf(amountDouble).scale() >= 2);
        robot.clickOn(DEPOSIT_AMOUNT_ID).eraseText(10);
        // Test if letters works
        robot.clickOn(DEPOSIT_AMOUNT_ID).write(AMOUNT_LETTERS);
        amountTest = robot.lookup(DEPOSIT_AMOUNT_ID).query();
        assertTrue(amountTest.getText().length() < 1);
        // Test if special character works
        robot.clickOn(DEPOSIT_AMOUNT_ID).write(AMOUNT_SPEC_CHAR);
        amountTest = robot.lookup(DEPOSIT_AMOUNT_ID).query();
        assertTrue(amountTest.getText().length() < 1);
        
        robot.clickOn(BACK_BTN); // Return

    }

    @After
    public void destroy() throws Exception
    {
        FxToolkit.hideStage();
        release(new KeyCode[]{});
        release(new MouseButton[]{});
        
    }

}
