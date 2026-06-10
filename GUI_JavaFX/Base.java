import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

public class Base extends Application {

    @Override
    public void start(Stage stage) {

        try {
            // Load the resource CreateAndLogin.fxml
            Parent root = FXMLLoader.load(getClass().getResource("FXML/CreateAndLogin.fxml"));
            // Load the its Scene
            Scene scene = new Scene(root);
            // CSS file
            scene.getStylesheets().add(getClass().getResource("app/application.css").toExternalForm()); // apply css
            stage.setTitle("JK ATM"); // set window title
            stage.setScene(scene); // set scene
            stage.setResizable(false); // disable resizable window
            stage.show(); // display the scene

            // If user close window or alt-f4, trigger this event.
            stage.setOnCloseRequest(event -> { // upon clicking on the close window button
                event.consume(); // consume the window
                logout(stage); // trigger the logout() method
            });
        } catch (IOException e) { // catch IOException here is a must for it to work
            System.out.println("Startup IOException: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Startup Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Logout alertbox
    public void logout(Stage stage) {
        Alert alert = new Alert(AlertType.CONFIRMATION); // create new alert
        alert.setTitle("Logout"); // set alert title to the following
        alert.setHeaderText("You're about to logout!"); // set alert header to the following
        alert.setContentText("Confirm logout?"); // set alert content to the following
        // Set the font style of Alert
        DialogPane dialogPane = alert.getDialogPane(); // get the DialogPane of the alert
        dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // load css
                                                                                                          // into alert

        if (alert.showAndWait().get() == ButtonType.OK) { // if OK button pressed
            System.out.println("You successfully logged out!"); // print out the following
            stage.close(); // close the window
        }
    }

    public static void main(String[] args) { // runs the app
        launch(args);
    }
}
