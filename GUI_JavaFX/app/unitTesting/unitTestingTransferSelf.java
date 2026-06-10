package app.unitTesting;

import org.junit.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit.ApplicationTest;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import static org.junit.Assert.*;

import java.math.BigDecimal;



public class unitTestingTransferSelf extends ApplicationTest{
    FxRobot robot = new FxRobot();

    ComboBox fromAccountValue;
    ComboBox toAccountValue;

    TextField tfTSAmount;
    Double transferAmount;

    TextField tfTSBalance;
    Double transferBalance;

    final String UUID_ID = "#tfUuid";
    final String PW_ID = "#pwPin";

    final String LOGIN_ID = "#btnLogin";
    final String TS_BACK_ID = "btnTSBack";
    final String HOME_TS_ID = "#btnHomeTS";
    final String TS_FROM_ACCOUNT_ID = "#cbTSFromAccount";
    final String TS_TO_ACCOUNT = "#cbTSToAccount";
    final String TS_AMOUNT_ID = "#tfTSAmount";
    final String TS_BALANCE = "#tfTSBalance";

    final String VALID_UUID = "020264"; // This has to be changed to an existing UUID in the local database
    final String VALID_PW = "123456"; // This has to be changed to the correct password for VALID_UUID
    final String AMOUNT = "1";
    final String AMOUNT_THREE_DP = "1.234";
    final String AMOUNT_LETTERS = "abcd";
    final String AMOUNT_SPEC_CHAR = "!@#$%";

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

    @Test
    public void testAmountInput()
    {
        robot.clickOn(UUID_ID).write(VALID_UUID);
        robot.clickOn(PW_ID).write(VALID_PW);
        robot.clickOn(LOGIN_ID); // Login
        robot.clickOn(HOME_TS_ID);
        robot.clickOn(TS_FROM_ACCOUNT_ID).type(KeyCode.DOWN).type(KeyCode.ENTER);
        robot.clickOn(TS_TO_ACCOUNT).type(KeyCode.DOWN).type(KeyCode.ENTER);
        

        fromAccountValue = robot.lookup(TS_FROM_ACCOUNT_ID).queryComboBox();
        toAccountValue = robot.lookup(TS_TO_ACCOUNT).queryComboBox();

        assertFalse(fromAccountValue.getValue()!= toAccountValue.getValue());

        
        robot.clickOn(TS_BACK_ID);
        robot.clickOn(HOME_TS_ID);
        robot.clickOn(TS_FROM_ACCOUNT_ID).type(KeyCode.DOWN).type(KeyCode.ENTER);
        robot.clickOn(TS_TO_ACCOUNT).type(KeyCode.DOWN).type(KeyCode.DOWN).type(KeyCode.ENTER);

        fromAccountValue = robot.lookup(TS_FROM_ACCOUNT_ID).queryComboBox();
        toAccountValue = robot.lookup(TS_TO_ACCOUNT).queryComboBox();
        assertTrue(fromAccountValue.getValue()!= toAccountValue.getValue());

        //Test whole number
        robot.clickOn(TS_AMOUNT_ID).write(AMOUNT);
        tfTSAmount = robot.lookup(TS_AMOUNT_ID).query();
        transferAmount = Double.parseDouble(tfTSAmount.getText());

        tfTSBalance = robot.lookup(TS_BALANCE).query();
        transferBalance = Double.parseDouble(tfTSBalance.getText());

        assertTrue(transferBalance >= transferAmount);
        assertFalse(BigDecimal.valueOf(transferBalance).scale() >= 2);

        //Test number with 3 decimal places
        robot.clickOn(TS_AMOUNT_ID).eraseText(10);
        robot.clickOn(TS_AMOUNT_ID).write(AMOUNT_THREE_DP);
        tfTSAmount = robot.lookup(TS_AMOUNT_ID).query();        
        transferAmount = Double.parseDouble(tfTSAmount.getText());
        assertFalse(BigDecimal.valueOf(transferBalance).scale() >= 2);

        
        robot.clickOn(TS_AMOUNT_ID).eraseText(10);
        
        //Test letters
        robot.clickOn(TS_AMOUNT_ID).write(AMOUNT_LETTERS);
        tfTSBalance = robot.lookup(TS_AMOUNT_ID).query();        
        assertTrue(tfTSBalance.getText().length() < 1);

        //Test special characters
        robot.clickOn(TS_AMOUNT_ID).eraseText(10);
        robot.clickOn(TS_AMOUNT_ID).write(AMOUNT_SPEC_CHAR);
        tfTSBalance = robot.lookup(TS_AMOUNT_ID).query();        
        assertTrue(tfTSBalance.getText().length() < 1);


    }
}
