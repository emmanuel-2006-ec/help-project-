package com.police.ops.ui;

import com.police.ops.MainApp;
import com.police.ops.model.Models.*;
import com.police.ops.service.PoliceService;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

public class Views {

    // =================== SHARED HELPERS ===================
    private static <T> TableColumn<T, String> col(String title, Function<T, String> fn) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cell -> {
            String v = fn.apply(cell.getValue());
            return new SimpleStringProperty(v == null ? "" : v);
        });
        return c;
    }

    private static Button btn(String text, String styleClass,
                              EventHandler<ActionEvent> handler) {
        Button b = new Button(text);
        b.getStyleClass().add(styleClass);
        b.setOnAction(handler);
        return b;
    }

    private static VBox statCard(String title, int count, String icon) {
        Label i = new Label(icon);
        i.setStyle("-fx-font-size: 22px;");
        Label v = new Label(String.valueOf(count));
        v.getStyleClass().add("stat-value");
        Label t = new Label(title);
        t.getStyleClass().add("stat-title");
        VBox card = new VBox(2, i, v, t);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER_LEFT);
        return card;
    }

    // =================== 1. DASHBOARD ===================
    public static void showDashboard() {
        MainApp app = MainApp.instance;
        PoliceService svc = app.svc;

        Label heading = new Label("Dashboard — Daily Operations Overview");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        GridPane stats = new GridPane();
        stats.setHgap(10);
        stats.setVgap(10);
        stats.add(statCard("OB ENTRIES", svc.repo.obEntries.size(), "📝"), 0, 0);
        stats.add(statCard("CASES", svc.repo.cases.size(), "📁"), 1, 0);
        stats.add(statCard("SUSPECTS", svc.repo.suspects.size(), "👤"), 2, 0);
        stats.add(statCard("EVIDENCE", svc.repo.evidence.size(), "🔍"), 3, 0);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            stats.getColumnConstraints().add(cc);
        }

        HBox actions = new HBox(8,
                btn("➕ New OB Entry", "btn-primary", e -> showObEntry()),
                btn("📁 Case Management", "btn-primary", e -> showCases()),
                btn("🔍 Global Search", "btn-secondary", e -> showSearch()),
                btn("📄 Generate Report", "btn-secondary", e -> showReports()));
        actions.setAlignment(Pos.CENTER_LEFT);

        TableView<ObEntry> recent = new TableView<>();
        recent.getColumns().addAll(
                col("OB Number", o -> o.obNumber),
                col("Date", o -> o.incidentDate),
                col("Reporter", o -> o.reporterName),
                col("Category", o -> o.category),
                col("Officer", o -> o.officerAssigned),
                col("Status", o -> o.status));
        recent.getItems().addAll(svc.repo.obEntries);
        recent.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Label recentLbl = new Label("Recent OB Entries");
        recentLbl.setStyle("-fx-font-weight: bold;");

        VBox root = new VBox(10, heading, stats, actions, recentLbl, recent);
        root.setPadding(new Insets(6));
        VBox.setVgrow(recent, Priority.ALWAYS);
        app.setContent(new ScrollPane(root));
    }

    // =================== 2. NEW OB ENTRY ===================
    public static void showObEntry() {
        MainApp app = MainApp.instance;
        PoliceService svc = app.svc;

        Label heading = new Label("New OB Entry");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField rn = new TextField(); rn.setPromptText("Reporter full name");
        TextField rp = new TextField(); rp.setPromptText("Phone number");
        TextField loc = new TextField(); loc.setPromptText("Location of incident");
        ComboBox<String> cat = new ComboBox<>();
        cat.getItems().addAll("Theft", "Assault", "Fraud", "Robbery",
                "Burglary", "Vandalism", "Missing Person", "Other");
        cat.setValue("Theft");
        TextArea desc = new TextArea();
        desc.setPromptText("Describe the incident...");
        desc.setPrefRowCount(4);
        ComboBox<String> officer = new ComboBox<>();
        for (User u : svc.repo.users) officer.getItems().add(u.fullName);
        officer.setValue(svc.currentUser != null ? svc.currentUser.fullName : "Unassigned");
        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll("Open", "Under Review", "Converted to Case", "Closed");
        status.setValue("Open");

        Label msg = new Label();
        msg.setWrapText(true);

        Button save = btn("💾 Save OB Entry", "btn-primary", e -> {
            if (rn.getText().isBlank() || loc.getText().isBlank() || desc.getText().isBlank()) {
                msg.setStyle("-fx-text-fill: #dc2626;");
                msg.setText("Please fill in reporter name, location and description.");
                return;
            }
            String now = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            ObEntry added = svc.addOb(now, rn.getText().trim(), rp.getText().trim(),
                    loc.getText().trim(), cat.getValue(), desc.getText().trim(),
                    officer.getValue(), status.getValue());
            msg.setStyle("-fx-text-fill: #16a34a;");
            msg.setText("✅ Saved " + added.obNumber);
            rn.clear(); rp.clear(); loc.clear(); desc.clear();
        });

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(8);
        int r = 0;
        form.addRow(r++, new Label("Reporter Name:"), rn);
        form.addRow(r++, new Label("Phone:"), rp);
        form.addRow(r++, new Label("Location:"), loc);
        form.addRow(r++, new Label("Category:"), cat);
        form.addRow(r++, new Label("Description:"), desc);
        form.addRow(r++, new Label("Officer Assigned:"), officer);
        form.addRow(r++, new Label("Initial Status:"), status);
        form.add(msg, 1, r);

        ColumnConstraints c1 = new ColumnConstraints(150);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c1, c2);

        VBox card = new VBox(12, heading, form, save);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));
        card.setMaxWidth(760);

        app.setContent(new ScrollPane(card));
    }

    // =================== 3. OB LIST ===================
    public static void showObList() {
        MainApp app = MainApp.instance;
        PoliceService svc = app.svc;

        Label heading = new Label("OB Entries Register");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TableView<ObEntry> table = new TableView<>();
        table.getColumns().addAll(
                col("OB Number", o -> o.obNumber),
                col("Date", o -> o.incidentDate),
                col("Reporter", o -> o.reporterName),
                col("Phone", o -> o.reporterPhone),
                col("Location", o -> o.location),
                col("Category", o -> o.category),
                col("Officer", o -> o.officerAssigned),
                col("Status", o -> o.status));
        table.getItems().addAll(svc.repo.obEntries);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Button add = btn("➕ New OB Entry", "btn-primary", e -> showObEntry());

        VBox root = new VBox(10, heading, add, table);
        root.setPadding(new Insets(6));
        VBox.setVgrow(table, Priority.ALWAYS);
        app.setContent(root);
    }

    // =================== 4. CASE MANAGEMENT ===================
    public static void showCases() {
        MainApp app = MainApp.instance;
        PoliceService svc = app.svc;

        Label heading = new Label("Case Management");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TableView<CaseRecord> table = new TableView<>();
        table.getColumns().addAll(
                col("Case Number", c -> c.caseNumber),
                col("Title", c -> c.title),
                col("Type", c -> c.crimeType),
                col("Priority", c -> c.priority),
                col("Status", c -> c.status),
                col("Lead", c -> c.leadInvestigator),
                col("Updated", c -> c.updatedDate));
        table.getItems().addAll(svc.repo.cases);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Open", "Under Investigation",
                "Pending Court", "Closed");
        statusCombo.setValue("Under Investigation");

        Label msg = new Label();
        msg.setWrapText(true);

        Button apply = btn("Update Selected Status", "btn-primary", e -> {
            CaseRecord sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                msg.setStyle("-fx-text-fill: #dc2626;");
                msg.setText("Select a case in the table first.");
                return;
            }
            svc.updateCaseStatus(sel.id, statusCombo.getValue());
            table.refresh();
            msg.setStyle("-fx-text-fill: #16a34a;");
            msg.setText("✅ " + sel.caseNumber + " → " + statusCombo.getValue());
        });

        HBox statusRow = new HBox(8, new Label("Status:"), statusCombo, apply, msg);
        statusRow.setAlignment(Pos.CENTER_LEFT);

        TextField title = new TextField(); title.setPromptText("New case title");
        HBox.setHgrow(title, Priority.ALWAYS);
        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Theft", "Assault", "Fraud", "Robbery",
                "Burglary", "Other");
        type.setValue("Theft");
        ComboBox<String> priority = new ComboBox<>();
        priority.getItems().addAll("Low", "Medium", "High");
        priority.setValue("Medium");
        ComboBox<String> lead = new ComboBox<>();
        for (User u : svc.repo.users) lead.getItems().add(u.fullName);
        lead.setValue(svc.currentUser != null ? svc.currentUser.fullName : "Unassigned");

        Button create = btn("➕ Create Case", "btn-secondary", e -> {
            if (title.getText().isBlank()) {
                msg.setStyle("-fx-text-fill: #dc2626;");
                msg.setText("Enter a case title.");
                return;
            }
            CaseRecord c = svc.addCase("", title.getText().trim(), type.getValue(),
                    priority.getValue(), "Open", lead.getValue());
            table.getItems().setAll(svc.repo.cases);
            msg.setStyle("-fx-text-fill: #16a34a;");
            msg.setText("✅ Created " + c.caseNumber);
            title.clear();
        });

        HBox createRow = new HBox(8, title, type, priority, lead, create);
        createRow.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(10, heading, table, statusRow,
                new Separator(), new Label("Create New Case:"), createRow);
        root.setPadding(new Insets(6));
        VBox.setVgrow(table, Priority.ALWAYS);
        app.setContent(root);
    }

    // =================== 5. SUSPECTS ===================
    public static void showSuspects() {
        MainApp app = MainApp.instance;
        PoliceService svc = app.svc;

        Label heading = new Label("Suspects Register");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TableView<Suspect> table = new TableView<>();
        table.getColumns().addAll(
                col("Full Name", s -> s.fullName),
                col("Alias", s -> s.alias),
                col("Age", s -> String.valueOf(s.age)),
                col("Gender", s -> s.gender),
                col("Phone", s -> s.phone),
                col("Case", s -> s.caseNumber),
                col("Custody", s -> s.custodyStatus));
        table.getItems().addAll(svc.repo.suspects);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TextField name = new TextField(); name.setPromptText("Full name");
        TextField alias = new TextField(); alias.setPromptText("Alias");
        TextField age = new TextField(); age.setPromptText("Age");
        TextField phone = new TextField(); phone.setPromptText("Phone");
        TextField caseNo = new TextField(); caseNo.setPromptText("Case number");
        ComboBox<String> custody = new ComboBox<>();
        custody.getItems().addAll("In Custody", "Released on Bail", "At Large", "Cleared");
        custody.setValue("In Custody");

        Label msg = new Label();
        msg.setWrapText(true);

        Button add = btn("➕ Add Suspect", "btn-primary", e -> {
            if (name.getText().isBlank()) {
                msg.setStyle("-fx-text-fill: #dc2626;");
                msg.setText("Enter a name.");
                return;
            }
            int a = 0;
            try { a = Integer.parseInt(age.getText().trim()); } catch (Exception ignored) {}
            svc.addSuspect(name.getText().trim(), alias.getText().trim(), a, "Male",
                    "", phone.getText().trim(), caseNo.getText().trim(),
                    custody.getValue());
            table.getItems().setAll(svc.repo.suspects);
            name.clear(); alias.clear(); age.clear(); phone.clear(); caseNo.clear();
            msg.setStyle("-fx-text-fill: #16a34a;");
            msg.setText("✅ Suspect added.");
        });

        FlowPane form = new FlowPane(8, 8, name, alias, age, phone, caseNo, custody, add);

        VBox root = new VBox(10, heading, table, new Separator(),
                new Label("Add Suspect:"), form, msg);
        root.setPadding(new Insets(6));
        VBox.setVgrow(table, Priority.ALWAYS);
        app.setContent(root);
    }

    // =================== 6. EVIDENCE ===================
    public static void showEvidence() {
        MainApp app = MainApp.instance;
        PoliceService svc = app.svc;

        Label heading = new Label("Evidence Register");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TableView<Evidence> table = new TableView<>();
        table.getColumns().addAll(
                col("Code", e -> e.evidenceCode),
                col("Type", e -> e.evidenceType),
                col("Case", e -> e.caseNumber),
                col("Description", e -> e.description),
                col("Collected By", e -> e.collectedBy),
                col("Date", e -> e.collectedDate),
                col("Storage", e -> e.storageLocation));
        table.getItems().addAll(svc.repo.evidence);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Physical", "Digital", "Documentary", "Forensic");
        type.setValue("Physical");
        TextField caseNo = new TextField(); caseNo.setPromptText("Case number");
        TextField desc = new TextField(); desc.setPromptText("Description");
        TextField location = new TextField(); location.setPromptText("Storage location");

        Label msg = new Label();
        msg.setWrapText(true);

        Button add = btn("➕ Log Evidence", "btn-primary", e -> {
            if (desc.getText().isBlank() || caseNo.getText().isBlank()) {
                msg.setStyle("-fx-text-fill: #dc2626;");
                msg.setText("Enter description and case number.");
                return;
            }
            String today = LocalDateTime.now().toString().substring(0, 10);
            svc.addEvidence(type.getValue(), caseNo.getText().trim(),
                    desc.getText().trim(),
                    svc.currentUser != null ? svc.currentUser.fullName : "System",
                    today, location.getText().trim());
            table.getItems().setAll(svc.repo.evidence);
            caseNo.clear(); desc.clear(); location.clear();
            msg.setStyle("-fx-text-fill: #16a34a;");
            msg.setText("✅ Evidence logged.");
        });

        FlowPane form = new FlowPane(8, 8, type, caseNo, desc, location, add);

        VBox root = new VBox(10, heading, table, new Separator(),
                new Label("Log New Evidence:"), form, msg);
        root.setPadding(new Insets(6));
        VBox.setVgrow(table, Priority.ALWAYS);
        app.setContent(root);
    }

    // =================== 7. GLOBAL SEARCH ===================
    public static void showSearch() {
        MainApp app = MainApp.instance;
        PoliceService svc = app.svc;

        Label heading = new Label("Global Search");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField q = new TextField();
        q.setPromptText("Search OB entries, cases, suspects, evidence...");
        HBox.setHgrow(q, Priority.ALWAYS);

        TableView<SearchItem> table = new TableView<>();
        table.getColumns().addAll(
                col("Type", i -> i.type),
                col("Reference", i -> i.reference),
                col("Summary", i -> i.summary),
                col("Status", i -> i.status));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Button go = btn("🔍 Search", "btn-primary", e ->
                table.getItems().setAll(svc.search(q.getText())));
        q.setOnAction(e -> go.fire());

        HBox bar = new HBox(8, q, go);
        bar.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(10, heading, bar, table);
        root.setPadding(new Insets(6));
        VBox.setVgrow(table, Priority.ALWAYS);
        app.setContent(root);
    }

    // =================== 8. REPORTS ===================
    public static void showReports() {
        MainApp app = MainApp.instance;
        PoliceService svc = app.svc;

        Label heading = new Label("Report Generator");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Daily Operations Report",
                "Case Status Report", "Suspects & Evidence Report");
        type.setValue("Daily Operations Report");

        TextArea report = new TextArea();
        report.setEditable(false);
        report.setPrefRowCount(20);
        report.setStyle("-fx-font-family: 'Consolas','Courier New',monospace;");

        Label msg = new Label();
        msg.setWrapText(true);

        Button gen = btn("📄 Generate", "btn-primary", e -> {
            String txt = svc.generateReport(type.getValue(), app.theme.stationName);
            report.setText(txt);
            msg.setStyle("-fx-text-fill: #16a34a;");
            msg.setText("✅ Report generated.");
        });

        Button copy = btn("📋 Copy to Clipboard", "btn-secondary", e -> {
            ClipboardContent cc = new ClipboardContent();
            cc.putString(report.getText());
            Clipboard.getSystemClipboard().setContent(cc);
            msg.setStyle("-fx-text-fill: #16a34a;");
            msg.setText("✅ Copied to clipboard.");
        });

        HBox bar = new HBox(8, type, gen, copy, msg);
        bar.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(10, heading, bar, report);
        root.setPadding(new Insets(6));
        VBox.setVgrow(report, Priority.ALWAYS);
        app.setContent(root);
    }

    // =================== 9. CUSTOMIZATION ===================
    public static void showCustomization() {
        MainApp app = MainApp.instance;
        ThemeManager th = app.theme;

        Label heading = new Label("Appearance & Branding");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<String> themeBox = new ComboBox<>();
        themeBox.getItems().addAll("Police Blue", "Dark Tactical", "High Contrast");
        themeBox.setValue(th.theme);

        Spinner<Integer> fontSpinner = new Spinner<>(10, 20, th.fontSize);

        TextField stationField = new TextField(th.stationName);
        TextField mottoField = new TextField(th.motto);

        Label msg = new Label();
        msg.setWrapText(true);

        Button apply = btn("Apply Changes", "btn-primary", e -> {
            th.theme = themeBox.getValue();
            th.fontSize = fontSpinner.getValue();
            String sn = stationField.getText().trim();
            th.stationName = sn.isEmpty() ? "Central Police Station" : sn;
            String mo = mottoField.getText().trim();
            th.motto = mo.isEmpty() ? "Service • Integrity • Justice" : mo;
            app.applyThemeAndRefresh();
            msg.setStyle("-fx-text-fill: #16a34a;");
            msg.setText("✅ Applied. Theme: " + th.theme
                    + " | Font: " + th.fontSize + "px");
        });

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);
        int r = 0;
        form.addRow(r++, new Label("Theme:"), themeBox);
        form.addRow(r++, new Label("Font Size (10–20):"), fontSpinner);
        form.addRow(r++, new Label("Station Name:"), stationField);
        form.addRow(r++, new Label("Motto:"), mottoField);

        ColumnConstraints c1 = new ColumnConstraints(150);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c1, c2);

        VBox card = new VBox(12, heading, form, apply, msg);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));
        card.setMaxWidth(620);

        app.setContent(new ScrollPane(card));
    }

    // =================== 10. DEVELOPERS ===================
    public static void showDevelopers() {
        MainApp app = MainApp.instance;

        Label heading = new Label("Project Team");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label sub = new Label(
                "Police Station Daily Operations & Case Management System — Final List");
        sub.setStyle("-fx-opacity: 0.75;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        grid.add(devCard("Chikondi", "Project Leader & Frontend Developer",
                "• Design all screens in JavaFX: Login screen, Dashboard, OB Entry form\n"
                + "• Connect screens to backend\n"
                + "• Menu architecture, customization, themes"), 0, 0);
        grid.add(devCard("Jose", "Backend Developer",
                "• Write Java logic, user login and roles\n"
                + "• Case status updates, search function\n"
                + "• Report generation"), 1, 0);
        grid.add(devCard("Wanangwa", "Database Developer",
                "• Design database in MySQL\n"
                + "• Create tables: Users, OB Entries, Cases, Suspects, Evidence\n"
                + "• Test all queries"), 0, 1);
        grid.add(devCard("Emmie", "Documentation & Testing",
                "• Write SRS, Use Case & ERD diagrams\n"
                + "• Test the whole system, fix bugs with the team\n"
                + "• Prepare final report & presentation"), 1, 1);

        for (int i = 0; i < 2; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(50);
            grid.getColumnConstraints().add(cc);
        }

        VBox root = new VBox(12, heading, sub, grid);
        root.setPadding(new Insets(10));
        app.setContent(new ScrollPane(root));
    }

    private static VBox devCard(String name, String role, String bullets) {
        Label n = new Label(name);
        n.getStyleClass().add("dev-title");
        Label r = new Label(role);
        r.getStyleClass().add("dev-role");
        Label b = new Label(bullets);
        b.setWrapText(true);
        VBox card = new VBox(6, n, r, b);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(14));
        return card;
    }

    // =================== 11. HELP ===================
    public static void showHelp() {
        MainApp app = MainApp.instance;

        Label heading = new Label("About / User Guide");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        String text = "Police Station Daily Operations & Case Management System\n\n"
                + "VERSION\n  1.0.0\n\n"
                + "PURPOSE\n  Record Occurrence Book (OB) entries, manage cases, "
                + "track suspects and evidence, search across records, and generate "
                + "daily reports for station operations.\n\n"
                + "MENUS\n"
                + "  • System           — Logout, reset demo data\n"
                + "  • Operations       — Dashboard, New OB Entry, Case Management\n"
                + "  • Records          — OB Register, Suspects, Evidence\n"
                + "  • Search & Reports — Global Search, Report Generator\n"
                + "  • Customization    — Theme, font size, station name, motto\n"
                + "  • Developers       — Team credits\n\n"
                + "DEMO ACCOUNTS\n"
                + "  chikondi  / admin123\n"
                + "  jose      / jose123\n"
                + "  wanangwa  / wanangwa123\n"
                + "  emmie     / emmie123\n\n"
                + "DATA\n  In-memory demo store. SQL schema at "
                + "database/schema_mysql.sql.\n\n"
                + "DEVELOPED BY\n"
                + "  Chikondi Banda — Project Leader & Frontend\n"
                + "  Jose Phiri — Backend Developer\n"
                + "  Wanangwa Tembo — Database Developer\n"
                + "  Emmie Mwale — Documentation & Testing";

        Label body = new Label(text);
        body.setWrapText(true);

        VBox card = new VBox(10, heading, body);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(16));
        card.setMaxWidth(720);

        app.setContent(new ScrollPane(card));
    }
}
