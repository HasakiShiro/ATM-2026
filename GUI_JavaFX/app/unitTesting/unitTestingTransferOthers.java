package app.unitTesting;

import org.junit.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit.ApplicationTest;

import app.TransferOthersController;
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


public class unitTestingTransferOthers extends ApplicationTest{
    FxRobot robot = new FxRobot();

    ComboBox fromAcct;
    String fromAcctString;

    TextField toAcct;
    String toAcctString;

    TextField tfTOAmount;
    double tfAmountDouble;
    TextField tfTOBalance;
    double tfBalanceDouble;

    double limit;

    TransferOthersController transfer = new TransferOthersController();

    final String UUID_ID = "#tfUuid";
    final String PW_ID = "#pwPin";

    final String LOGIN_ID = "#btnLogin";
    final String HOME_TO_ID = "#btnHomeTO";
    final String TO_TO_AMOUNT_ID = "#tfTOtoAmount";
    final String TO_FROM_ACCOUNT_ID = "#cbTOFromAccount";
    final String TO_AMOUNT_ID = "#tfTOAmount";
    final String TO_BACK_ID = "#btnTOBack";
    final String TO_BALANCE_ID = "#tfTOBalance";
    final String TO_ID = "#btnTO";
    final String TO_OVERSEAS_ID = "rbTOOverseas";
    final String TO_ACCOUNT_ID = "#tfTOToAccount";

    final String VALID_UUID = "020264"; // This has to be changed to an existing UUID in the local database
    final String VALID_PW = "123456"; // This has to be changed to the correct password for VALID_UUID
    final String ACCOUNT_NUM = "2566619646";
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
    public void testTransferInput()
    {
        robot.clickOn(UUID_ID).write(VALID_UUID);
        robot.clickOn(PW_ID).write(VALID_PW);
        robot.clickOn(LOGIN_ID); // Login
        robot.clickOn(HOME_TO_ID); // Change scene to transfer others
        robot.clickOn(TO_FROM_ACCOUNT_ID).type(KeyCode.DOWN).type(KeyCode.ENTER);
        robot.clickOn(TO_ACCOUNT_ID).write(ACCOUNT_NUM);
        fromAcct = robot.lookup(TO_FROM_ACCOUNT_ID).queryComboBox();
        toAcct = robot.lookup(TO_AMOUNT_ID).query();

        fromAcctString = fromAcct.getValue().toString();
        toAcctString = toAcct.getText();

        assertTrue(fromAcctString != toAcctString);

        robot.clickOn(TO_BACK_ID);
        robot.clickOn(HOME_TO_ID);
        robot.clickOn(TO_FROM_ACCOUNT_ID).type(KeyCode.DOWN).type(KeyCode.ENTER);
        robot.clickOn(TO_ACCOUNT_ID).write(ACCOUNT_NUM);
        fromAcct = robot.lookup(TO_FROM_ACCOUNT_ID).queryComboBox();
        toAcct = robot.lookup(TO_AMOUNT_ID).query();

        fromAcctString = fromAcct.getValue().toString();
        toAcctString = toAcct.getText();

        assertTrue(fromAcctString != toAcctString);

        
        robot.clickOn(TO_AMOUNT_ID).write(AMOUNT);
        tfTOAmount = robot.lookup(TO_AMOUNT_ID).query();
        tfAmountDouble = Double.parseDouble(tfTOAmount.getText());

        tfTOBalance = robot.lookup(TO_BALANCE_ID).query();
        tfBalanceDouble = Double.parseDouble(tfTOBalance.getText());

        assertTrue(tfBalanceDouble >= tfAmountDouble);
        assertFalse(BigDecimal.valueOf(tfBalanceDouble).scale() >= 2);
        
        robot.clickOn(TO_AMOUNT_ID).eraseText(10);

        // Test number with 3 decimal places
        robot.clickOn(TO_AMOUNT_ID).write(AMOUNT_THREE_DP);
        tfTOAmount = robot.lookup(TO_AMOUNT_ID).query();
        tfAmountDouble = Double.parseDouble(tfTOAmount.getText());
        assertTrue(BigDecimal.valueOf(tfAmountDouble).scale() >= 2);

        // Test letters
        robot.clickOn(TO_AMOUNT_ID).eraseText(10);
        robot.clickOn(TO_AMOUNT_ID).write(AMOUNT_LETTERS);
        tfTOAmount = robot.lookup(TO_AMOUNT_ID).query();
        assertTrue(tfTOAmount.getText().length() < 1);

        // Test special characters
        robot.clickOn(TO_AMOUNT_ID).eraseText(10);
        robot.clickOn(TO_AMOUNT_ID).write(AMOUNT_SPEC_CHAR);
        tfTOAmount = robot.lookup(TO_AMOUNT_ID).query();
        assertTrue(tfTOAmount.getText().length() < 1);

        
        robot.clickOn(TO_AMOUNT_ID).eraseText(10);
        robot.clickOn(TO_AMOUNT_ID).write(AMOUNT);
        tfTOAmount = robot.lookup(TO_AMOUNT_ID).query();
        tfAmountDouble = Double.parseDouble(tfTOAmount.getText());

        robot.clickOn(TO_ID);

        limit = transfer.getLocalTransferLimit();
        assertFalse(limit >= tfAmountDouble);

        
        robot.clickOn(TO_BACK_ID);
        robot.clickOn(HOME_TO_ID);
        
        robot.clickOn(TO_FROM_ACCOUNT_ID).type(KeyCode.DOWN).type(KeyCode.ENTER);
        robot.clickOn(TO_ACCOUNT_ID).write(ACCOUNT_NUM);
        
        robot.clickOn(TO_AMOUNT_ID).write(AMOUNT);
        tfTOAmount = robot.lookup(TO_AMOUNT_ID).query();
        tfAmountDouble = Double.parseDouble(tfTOAmount.getText());
        robot.clickOn(TO_OVERSEAS_ID);

        robot.clickOn(TO_ID);
        limit = transfer.getOverseasTransferLimit();
        assertFalse(limit >= tfAmountDouble);


    }
}
