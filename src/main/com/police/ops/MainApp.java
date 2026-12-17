package com.police.ops;

import com.police.ops.model.Models.User;
import com.police.ops.service.PoliceService;
import com.police.ops.ui.ThemeManager;
import com.police.ops.ui.Views;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    public static MainApp instance;
    public final PoliceService svc = new PoliceService();
    public final ThemeManager theme = new ThemeManager();

    private Stage stage;
    private Scene scene;
    private BorderPane shell;
    private StackPane content;
    private Label headerTitle, headerSub;

    @Override
    public void start(Stage primaryStage) {
        instance = this;
        this.stage = primaryStage;
        primaryStage.setTitle("Police Station Daily Operations & Case Management");
        showLogin();
    }

    // =================== LOGIN SCREEN ===================
    public void showLogin() {
        VBox root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0b4f9c, #1976d2);");

        Label shield = new Label("🛡");
        shield.setStyle("-fx-font-size: 64px;");

        Label title = new Label("POLICE STATION");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Daily Operations & Case Management System");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #e0f2fe;");

        VBox card = new VBox(10);
        card.setMaxWidth(340);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Label loginLbl = new Label("Sign In");
        loginLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0b4f9c;");

        TextField userField = new TextField();
        userField.setPromptText("Username (e.g. chikondi)");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        Label msg = new Label();
        msg.setStyle("-fx-text-fill: #dc2626;");
        msg.setWrapText(true);

        Button loginBtn = new Button("LOGIN");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle("-fx-background-color: #0b4f9c; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 10; -fx-background-radius: 6;");
        loginBtn.setOnAction(e -> {
            User u = svc.login(userField.getText(), passField.getText());
            if (u == null) {
                msg.setText("Invalid credentials. Try chikondi / admin123");
            } else {
                showMainShell();
            }
        });
        passField.setOnAction(e -> loginBtn.fire());

        Label hint = new Label(
                "Demo accounts:\n"
                + "chikondi / admin123  |  jose / jose123\n"
                + "wanangwa / wanangwa123  |  emmie / emmie123");
        hint.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        hint.setWrapText(true);
        hint.setAlignment(Pos.CENTER);

        card.getChildren().addAll(loginLbl, userField, passField, msg, loginBtn, hint);

        Label credit = new Label("Developed by: Chikondi • Jose • Wanangwa • Emmie");
        credit.setStyle("-fx-font-size: 11px; -fx-text-fill: #e0f2fe;");

        root.getChildren().addAll(shield, title, subtitle, card, credit);

        scene = new Scene(root, 420, 660);
        stage.setScene(scene);
        stage.show();
    }

    // =================== MAIN SHELL ===================
    public void showMainShell() {
        shell = new BorderPane();

        headerTitle = new Label();
        headerTitle.getStyleClass().add("header-title");
        headerSub = new Label();
        headerSub.getStyleClass().add("header-sub");

        VBox titleBox = new VBox(2, headerTitle, headerSub);
        HBox headerBar = new HBox(titleBox);
        headerBar.setAlignment(Pos.CENTER_LEFT);
        headerBar.setPadding(new Insets(12));
        headerBar.getStyleClass().add("header-bar");

        MenuBar menuBar = buildMenuBar();
        VBox topBox = new VBox(headerBar, menuBar);

        content = new StackPane();
        content.setPadding(new Insets(10));
        content.setStyle("-fx-background-color: transparent;");

        shell.setTop(topBox);
        shell.setCenter(content);

        scene = new Scene(shell, 900, 640);
        theme.apply(scene);
        stage.setScene(scene);

        refreshHeader();
        Views.showDashboard();
    }

    public MenuBar buildMenuBar() {
        Menu systemMenu = new Menu("System");
        MenuItem miLogout = new MenuItem("Logout");
        miLogout.setOnAction(e -> { svc.logout(); showLogin(); });
        MenuItem miReset = new MenuItem("Reset Demo Data");
        miReset.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION,
                    "Demo data resets on next app launch.", ButtonType.OK);
            a.showAndWait();
        });
        systemMenu.getItems().addAll(miLogout, new SeparatorMenuItem(), miReset);

        Menu opsMenu = new Menu("Operations");
        MenuItem miDash = new MenuItem("Dashboard");
        miDash.setOnAction(e -> Views.showDashboard());
        MenuItem miOb = new MenuItem("New OB Entry");
        miOb.setOnAction(e -> Views.showObEntry());
        MenuItem miCases = new MenuItem("Case Management");
        miCases.setOnAction(e -> Views.showCases());
        opsMenu.getItems().addAll(miDash, miOb, miCases);

        Menu recMenu = new Menu("Records");
        MenuItem r1 = new MenuItem("OB Entries Register");
        r1.setOnAction(e -> Views.showObList());
        MenuItem r2 = new MenuItem("Suspects");
        r2.setOnAction(e -> Views.showSuspects());
        MenuItem r3 = new MenuItem("Evidence");
        r3.setOnAction(e -> Views.showEvidence());
        recMenu.getItems().addAll(r1, r2, r3);

        Menu srMenu = new Menu("Search & Reports");
        MenuItem s1 = new MenuItem("Global Search");
        s1.setOnAction(e -> Views.showSearch());
        MenuItem s2 = new MenuItem("Generate Report");
        s2.setOnAction(e -> Views.showReports());
        srMenu.getItems().addAll(s1, s2);

        Menu custMenu = new Menu("Customization");
        MenuItem c1 = new MenuItem("Appearance & Branding");
        c1.setOnAction(e -> Views.showCustomization());
        custMenu.getItems().add(c1);

        Menu devMenu = new Menu("Developers");
        MenuItem d1 = new MenuItem("Project Team");
        d1.setOnAction(e -> Views.showDevelopers());
        devMenu.getItems().add(d1);

        Menu helpMenu = new Menu("Help");
        MenuItem h1 = new MenuItem("About / User Guide");
        h1.setOnAction(e -> Views.showHelp());
        helpMenu.getItems().add(h1);

        return new MenuBar(systemMenu, opsMenu, recMenu, srMenu,
                custMenu, devMenu, helpMenu);
    }

    public void setContent(javafx.scene.Node node) {
        if (content != null) content.getChildren().setAll(node);
    }

    public void refreshHeader() {
        if (headerTitle == null) return;
        headerTitle.setText("🛡  " + theme.stationName.toUpperCase());
        String userPart = svc.currentUser != null
                ? "   |   👤 " + svc.currentUser.fullName
                        + "  —  " + svc.currentUser.role
                : "";
        headerSub.setText(theme.motto + userPart);
    }

    public void applyThemeAndRefresh() {
        if (scene != null) theme.apply(scene);
        refreshHeader();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
