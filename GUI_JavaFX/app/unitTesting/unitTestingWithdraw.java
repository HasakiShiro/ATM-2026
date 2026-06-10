package app.unitTesting;


import org.junit.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit.ApplicationTest;

import app.WithdrawController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import static org.junit.Assert.*;

import java.math.BigDecimal;



public class unitTestingWithdraw extends ApplicationTest{

    FxRobot robot = new FxRobot();
    WithdrawController withdraw = new WithdrawController();
    

    private double amountDouble;
    private double balanceDouble;
    private TextField amountTest;
    private TextField balanceTest;

    final String UUID_ID = "#tfUuid";
    final String PW_ID = "#pwPin";

    final String LOGIN_ID = "#btnLogin";
    final String HOME_WITHDRAW_ID = "btnHomeWithdraw";
    final String WITHDRAW_ACCOUNT_ID = "#cbWithdrawAccount";
    final String WITHDRAW_AMOUNT_ID = "#tfWithdrawAmount";
    final String WITHDRAW_BALANCE_ID = "#tfWithdrawBalance";
    final String WITHDRAW_ID = "#btnWithdraw";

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
        // CSS file
        stage.setOnCloseRequest(e -> Platform.exit());

    }

    @Test
    public void testAmountInput()
    {
        robot.clickOn(UUID_ID).write(VALID_UUID);
        robot.clickOn(PW_ID).write(VALID_PW);
        robot.clickOn(LOGIN_ID); // Login
        robot.clickOn(HOME_WITHDRAW_ID); // Change scene to withdraw page
        //Test whole number
        robot.clickOn(WITHDRAW_ACCOUNT_ID).clickOn("");
        robot.clickOn(WITHDRAW_AMOUNT_ID).write(AMOUNT);

        amountTest = robot.lookup(WITHDRAW_AMOUNT_ID).query();
        balanceTest = robot.lookup(WITHDRAW_BALANCE_ID).query();

        amountDouble = Double.parseDouble(amountTest.getText());
        balanceDouble = Double.parseDouble(balanceTest.getText());
        robot.clickOn(WITHDRAW_ID);

        //Check if balance is more than amount & withdraw limit
        assertTrue(balanceDouble >= amountDouble);
        assertFalse(BigDecimal.valueOf(amountDouble).scale() >= 2);
        assertTrue(balanceDouble >= withdraw.getWithdrawLimit());
        
        //Test number with 3 decimal places
        robot.clickOn(WITHDRAW_AMOUNT_ID).eraseText(10);
        robot.clickOn(WITHDRAW_AMOUNT_ID).write(AMOUNT_THREE_DP);
        amountTest = robot.lookup(WITHDRAW_AMOUNT_ID).query();        
        amountDouble = Double.parseDouble(amountTest.getText());
        assertTrue(BigDecimal.valueOf(amountDouble).scale() >= 2);

        //Test letters
        robot.clickOn(WITHDRAW_AMOUNT_ID).eraseText(10);
        robot.clickOn(WITHDRAW_AMOUNT_ID).write(AMOUNT_LETTERS);
        amountTest = robot.lookup(WITHDRAW_AMOUNT_ID).query();
        assertTrue(amountTest.getText().length() < 1);

        //Test special characers
        robot.clickOn(WITHDRAW_AMOUNT_ID).eraseText(10);
        robot.clickOn(WITHDRAW_AMOUNT_ID).write(AMOUNT_SPEC_CHAR);
        amountTest = robot.lookup(WITHDRAW_AMOUNT_ID).query();
        assertTrue(amountTest.getText().length() < 1);






    
    }
    
}
