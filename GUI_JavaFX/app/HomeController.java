package app;

import java.io.IOException;

import org.checkerframework.checker.units.qual.Length;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.media.AudioClip;

public class HomeController {
    private Stage stage; // create stage
    private Scene scene; // create scene
    // set buzzer sfx file
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // Home page attributes
    @FXML
    private TextArea taHome;

    @FXML
    private Button btnHomeWithdraw;

    @FXML
    private Button btnHomeDeposit;

    @FXML
    private Button btnHomeTS;

    @FXML
    private Button btnHomeTO;

    @FXML
    private Button btnHomeTransaction;

    @FXML
    private Button btnHomeAuthen;

    // Displays labelSummary using data sent from CreateAndLoginController (previous
    // page)
    public void displayName() {
        callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
        User currUser = holder.getUser(); // call method getUser() from callClass.java

        String acctSummary = ""; // create new string variable
        acctSummary = currUser.printAccountSummary(); // set acctSummary to the following
        taHome.setText(acctSummary); // display account summary
    }

    // Navigation to AuthenticatePin page
    public void switchToAuthenticatePin(ActionEvent event) throws IOException { // on button click
        // load resource AuthenticatePin.fxml
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/AuthenticatePin.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // sets css
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to Deposit page
    public void switchToDeposit(ActionEvent event) throws IOException { // on button click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Deposit.fxml")); // load resource Depsoit.fxml
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        // Call another controller's (HomeController) method .displayName(), and pass in
        // the data from here
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/FXML/Deposit.fxml"));
        root = loader.load();
        // Then continue changing scene as per normal
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to Transaction page
    public void switchToTransaction(ActionEvent event) throws IOException { // on button click
        // load resource Transaction.fxml
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Transaction.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to TransferOthers page
    public void switchToTransferOthers(ActionEvent event) throws IOException { // on button cick
        // load resource TransferOthers.fxml
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/TransferOthers.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to TransferSelf page
    public void switchToTransferSelf(ActionEvent event) throws IOException { // on button click
        // load resource TransferSelf.fxml
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/TransferSelf.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to Withdraw page
    public void switchToWithdraw(ActionEvent event) throws IOException { // on button click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Withdraw.fxml")); // load resource Withdraw.fxml
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }

}
