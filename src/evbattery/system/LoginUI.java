package evbattery.system;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginUI extends Application {

    private TextField txtUsername;
    private PasswordField txtPassword;
    private Label lblStatus;

    @Override
    public void start(Stage primaryStage) {
        // --- Root & Background ---
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0d1421, #0a1932);");

        // --- Card Panel ---
        VBox card = new VBox(10);
        card.setMaxSize(400, 480);
        card.setPadding(new Insets(40));
        card.setStyle("-fx-background-color: #162134; -fx-background-radius: 24; -fx-border-color: #283c5f; -fx-border-radius: 24; -fx-border-width: 1.5;");
        card.setAlignment(Pos.TOP_CENTER);

        // --- Icon & Titles ---
        Label ico = new Label("⚡");
        ico.setStyle("-fx-text-fill: #00c8dc; -fx-font-size: 52px;");
        
        Label title = new Label("EVBattery Management");
        title.setStyle("-fx-text-fill: #dcebff; -fx-font-size: 22px; -fx-font-weight: bold;");
        
        Label subtitle = new Label("Eissentam Advanced System");
        subtitle.setStyle("-fx-text-fill: #7896be; -fx-font-size: 12px;");

        Separator sep = new Separator();
        sep.setStyle("-fx-opacity: 0.3; -fx-padding: 10 0 10 0;");

        // --- Form Fields ---
        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER_LEFT);

        txtUsername = new TextField("admin");
        styleField(txtUsername);
        
        txtPassword = new PasswordField();
        txtPassword.setText("admin123");
        styleField(txtPassword);

        formBox.getChildren().addAll(
            fieldLabel("USERNAME"), txtUsername,
            fieldLabel("PASSWORD"), txtPassword
        );

        lblStatus = new Label(" ");
        lblStatus.setStyle("-fx-text-fill: #ff5a5a; -fx-font-size: 12px;");

        // --- Login Button ---
        Button btnLogin = new Button("MASUK  →");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setPrefHeight(46);
        btnLogin.setStyle("-fx-background-color: linear-gradient(to right, #0078c8, #00aac8); -fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand;");
        btnLogin.setOnAction(e -> prosesLogin(primaryStage));

        Label hint = new Label("Default: admin / admin123");
        hint.setStyle("-fx-text-fill: #46648c; -fx-font-size: 11px; -fx-padding: 10 0 0 0;");

        card.getChildren().addAll(ico, title, subtitle, sep, formBox, lblStatus, btnLogin, hint);
        root.getChildren().add(card);

        // --- Scene & Stage ---
        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setTitle("EVBattery System – Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // Database Init (Pindahkan dari main)
        Task<Void> dbInit = new Task<>() {
            @Override protected Void call() { DatabaseSetup.initializeDatabase(); return null; }
        };
        new Thread(dbInit).start();
    }

    private void styleField(TextField field) {
        field.setPrefHeight(44);
        field.setStyle("-fx-background-color: #0f1828; -fx-text-fill: #dcebff; -fx-border-color: #325078; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10;");
        // Hover/Focus effect via CSS
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) field.setStyle("-fx-background-color: #0f1828; -fx-text-fill: #dcebff; -fx-border-color: #00b4d2; -fx-border-radius: 6; -fx-background-radius: 6; -fx-border-width: 2; -fx-padding: 9;");
            else field.setStyle("-fx-background-color: #0f1828; -fx-text-fill: #dcebff; -fx-border-color: #325078; -fx-border-radius: 6; -fx-background-radius: 6; -fx-border-width: 1; -fx-padding: 10;");
        });
    }

    private Label fieldLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #7896be; -fx-font-size: 10px; -fx-font-weight: bold;");
        return l;
    }

    private void prosesLogin(Stage stage) {
        String nama = txtUsername.getText().trim();
        String pass = txtPassword.getText();

        if (nama.isEmpty() || pass.isEmpty()) {
            lblStatus.setStyle("-fx-text-fill: #ff5a5a;");
            lblStatus.setText("Username dan password wajib diisi.");
            return;
        }

        lblStatus.setStyle("-fx-text-fill: #00c8dc;");
        lblStatus.setText("⟳ Menghubungi database...");

        Task<User> loginTask = new Task<>() {
            @Override
            protected User call() throws Exception {
                User u = DatabaseManager.login(nama, pass);
                if (u != null) u.setDaftarBaterai(DatabaseManager.getBateraiByUserId(u.getId()));
                return u;
            }
        };

        loginTask.setOnSucceeded(e -> {
            User user = loginTask.getValue();
            if (user != null) {
                lblStatus.setStyle("-fx-text-fill: #32dc82;");
                lblStatus.setText("✓ Login berhasil! Membuka dashboard...");
                
                // Open Dashboard
                Platform.runLater(() -> {
                    try { Thread.sleep(500); } catch (Exception ignored){}
                    new SistemBateraiUI(user).start(new Stage());
                    stage.close();
                });
            } else {
                lblStatus.setStyle("-fx-text-fill: #ff5a5a;");
                lblStatus.setText("✗ Username atau password salah!");
                txtPassword.clear();
                txtPassword.requestFocus();
            }
        });

        loginTask.setOnFailed(e -> {
            lblStatus.setStyle("-fx-text-fill: #ff5a5a;");
            lblStatus.setText("Error: " + loginTask.getException().getMessage());
        });

        new Thread(loginTask).start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}