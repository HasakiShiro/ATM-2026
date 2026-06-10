package app;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.media.AudioClip;
import javafx.fxml.FXML;

public class TransactionController implements Initializable {
    private Stage stage;
    private Scene scene;
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // Transaction page attributes
    @FXML
    private TextArea taBox;

    @FXML
    private ComboBox<String> cbTransactionAccount;
    private String[] account;

    @FXML
    private Button btnTransactionBack;

    private User currUser;

    private int comboChoice = 0;

    // Initialize combobox to display options for all account numbers
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // declaring an instance of the callClass object
        callClass holder = callClass.getInstance();
        // retrieve user object from callClass
        currUser = holder.getUser();
        // initalize number of accounts
        account = new String[currUser.numAccounts()];

        for (int i = 0; i < currUser.numAccounts(); i++) {
            account[i] = currUser.getAcctUUID(i); // set the account number to the retrieved acc UUID
        }

        // adds the account UUIDs to the items list
        cbTransactionAccount.getItems().addAll(account);
        // sets event handler to display transaction
        cbTransactionAccount.setOnAction(this::displayTransaction);
    }

    // Display the transaction history for selected account
    public void displayTransaction(ActionEvent event) {
        taBox.setVisible(true);
        for (int i = 0; i < currUser.numAccounts(); i++) {
            if (cbTransactionAccount.getValue() == account[i]) {
                comboChoice = i; // setting the index of the selected account
            }
        }
        // bal is to store the string returned by "printAcctTransHistory"
        String bal = String.valueOf(currUser.printAcctTransHistory(comboChoice));
        // check if transaction history is empty
        if (bal.equals("")) {
            bal = "No transaction history";
        }
        taBox.setText(bal); // set the transaction history records
    }

    // Navigation
    public void switchToHome(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Home.fxml")); // get the resource Home.fxml
        // Call another controller's (HomeController) method .displayName(), and pass in
        // the data from here
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/FXML/Home.fxml")); // loading resource Home.fxml
        root = loader.load();
        HomeController homeController = loader.getController();
        homeController.displayName(); // display name
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play sound effect
    }

}
