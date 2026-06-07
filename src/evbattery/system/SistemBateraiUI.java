package evbattery.system;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Dashboard Utama EVBattery - Migrasi JavaFX
 * Tema: Cyberpunk / Sci-Fi Dark Mode (Dengan Sidebar)
 */
public class SistemBateraiUI extends Application {

    // --- State & Data ---
    private User currentUser;
    private ObservableList<User> userList = FXCollections.observableArrayList();
    private ObservableList<Baterai> bateraiList = FXCollections.observableArrayList();
    private ObservableList<ElektronikRumah> elektronikList = FXCollections.observableArrayList();

    private User userTerpilih = null;
    private Baterai bateraiTerpilih = null;
    private ElektronikRumah elektronikTerpilih = null;

    // --- Komponen UI Utama ---
    private TableView<User> tblUser;
    private TableView<Baterai> tblBaterai;
    private TableView<ElektronikRumah> tblElektronik;
    private TextArea logArea;
    
    // --- Layout Kontainer ---
    private BorderPane mainContent;
    private VBox dashboardView;
    private VBox sertifikasiView;

    // =========================================================================
    //  KONSTAN GAYA VISUAL (Sesuai Gambar Baru)
    // =========================================================================
    private final String COLOR_BG          = "#060b12"; // Super Dark Blue / Black
    private final String COLOR_CARD        = "#0b1421"; // Sidebar & Card BG
    private final String COLOR_ACCENT      = "#00d2ff"; // Cyan Terang
    private final String COLOR_TEXT_DIM    = "#6e91b9"; 
    private final String COLOR_SEPARATOR   = "#162842"; // Garis Border Kartu

    // Tombol gaya baru (Radius 4-6px, bukan pill)
    private final String STYLE_BTN_BASE = 
            "-fx-text-fill: white; -fx-font-size: 11px; " +
            "-fx-padding: 5 12 5 12; -fx-cursor: hand; -fx-background-radius: 4px;"; 
            
    private final String STYLE_BTN_ACCENT  = STYLE_BTN_BASE + "-fx-background-color: " + COLOR_ACCENT + "; -fx-text-fill: #060b12; -fx-font-weight: bold;";
    private final String STYLE_BTN_EDIT    = STYLE_BTN_BASE + "-fx-background-color: #0b498f; -fx-border-color: #1e70d4; -fx-border-radius: 4px;";
    private final String STYLE_BTN_DANGER  = STYLE_BTN_BASE + "-fx-background-color: #a82431; -fx-border-color: #d13a49; -fx-border-radius: 4px;";
    private final String STYLE_BTN_WARNING = STYLE_BTN_BASE + "-fx-background-color: #a87900; -fx-border-color: #d99f00; -fx-border-radius: 4px;";
    private final String STYLE_BTN_PURPLE  = STYLE_BTN_BASE + "-fx-background-color: #6330b3; -fx-border-color: #8c50e6; -fx-border-radius: 4px;";
    private final String STYLE_BTN_SUCCESS = STYLE_BTN_BASE + "-fx-background-color: #1b8a43; -fx-border-color: #28b85d; -fx-border-radius: 4px;";

    private final String STYLE_CARD = 
            "-fx-background-color: " + COLOR_CARD + "; -fx-background-radius: 8px; " +
            "-fx-border-color: " + COLOR_SEPARATOR + "; -fx-border-radius: 8px; -fx-border-width: 1.5px;";

    public SistemBateraiUI(User loggedInUser) {
        this.currentUser = loggedInUser;
    }

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + COLOR_BG + ";");

        // Inisialisasi Tampilan
        dashboardView = buildDashboardView();
        sertifikasiView = buildSertifikasiView();
        
        mainContent = new BorderPane();
        mainContent.setCenter(dashboardView); // Default view
        mainContent.setPadding(new Insets(15));

        root.setTop(buildHeader(stage));
        root.setLeft(buildSidebar());
        root.setCenter(mainContent);
        root.setBottom(buildFooter());

        Scene scene = new Scene(root, 1366, 768);
        applySafeCss(scene);

        stage.setTitle("⚡ EVBattery Management System");
        stage.setScene(scene);
        stage.show();

        refreshAllData();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  UI BUILDERS : HEADER & SIDEBAR
    // ─────────────────────────────────────────────────────────────────────────

    private HBox buildHeader(Stage stage) {
        HBox header = new HBox();
        header.setStyle("-fx-background-color: " + COLOR_CARD + "; -fx-border-color: transparent transparent " + COLOR_SEPARATOR + " transparent;");
        header.setPadding(new Insets(10, 20, 10, 20));
        header.setAlignment(Pos.CENTER_LEFT);

        Label logoIcon = new Label("⚡ "); logoIcon.setStyle("-fx-text-fill: " + COLOR_ACCENT + "; -fx-font-size: 18px;");
        Label logoBold = new Label("EVBattery "); logoBold.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label logoLight = new Label("Management System"); logoLight.setStyle("-fx-text-fill: " + COLOR_ACCENT + "; -fx-font-size: 11px;");

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox right = new HBox(15);
        right.setAlignment(Pos.CENTER_RIGHT);
        
        Label userChip = new Label("👤 " + currentUser.getNama() + " • " + (currentUser.isAdmin() ? "Admin" : currentUser.getPeran()));
        userChip.setStyle("-fx-text-fill: #d2e6ff; -fx-background-color: #122136; -fx-border-color: #1c3556; -fx-border-radius: 20; -fx-padding: 5 15 5 15; -fx-background-radius: 20; -fx-font-size: 11px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle(STYLE_BTN_DANGER);
        btnLogout.setOnAction(e -> {
            new LoginUI().start(new Stage());
            stage.close();
        });

        right.getChildren().addAll(userChip, btnLogout);
        header.getChildren().addAll(logoIcon, logoBold, logoLight, spacer, right);
        return header;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setStyle("-fx-background-color: " + COLOR_CARD + "; -fx-border-color: transparent " + COLOR_SEPARATOR + " transparent transparent; -fx-border-width: 1.5;");
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(20, 0, 20, 0));

        // Menu Dashboard
        HBox menuDash = new HBox(10);
        menuDash.setAlignment(Pos.CENTER_LEFT);
        menuDash.setPadding(new Insets(12, 20, 12, 20));
        menuDash.setStyle("-fx-background-color: #0d2a3d; -fx-border-color: transparent transparent transparent " + COLOR_ACCENT + "; -fx-border-width: 3;");
        Label lblDash = new Label("⊞  Dashboard");
        lblDash.setStyle("-fx-text-fill: " + COLOR_ACCENT + "; -fx-font-weight: bold; -fx-font-size: 13px;");
        menuDash.getChildren().add(lblDash);

        // Menu Sertifikasi
        HBox menuSert = new HBox(10);
        menuSert.setAlignment(Pos.CENTER_LEFT);
        menuSert.setPadding(new Insets(12, 20, 12, 20));
        menuSert.setStyle("-fx-cursor: hand;");
        Label lblSert = new Label("🏅  Sertifikasi");
        lblSert.setStyle("-fx-text-fill: " + COLOR_TEXT_DIM + "; -fx-font-size: 13px;");
        menuSert.getChildren().add(lblSert);
        
        // Dekorasi (Kotak Petir Sci-Fi)
        VBox decoBox = new VBox();
        decoBox.setAlignment(Pos.CENTER);
        decoBox.setPadding(new Insets(30, 20, 30, 20));
        Label decoIcon = new Label("⚡");
        decoIcon.setStyle("-fx-text-fill: #1e4d73; -fx-font-size: 40px;");
        VBox decoBorder = new VBox(decoIcon);
        decoBorder.setAlignment(Pos.CENTER);
        decoBorder.setStyle("-fx-border-color: #122136; -fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-color: #080f1a; -fx-background-radius: 12;");
        decoBorder.setPrefHeight(100);
        decoBox.getChildren().add(decoBorder);
        
        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);

        // System Status
        VBox statusBox = new VBox(5);
        statusBox.setPadding(new Insets(15));
        statusBox.setStyle("-fx-border-color: #162842; -fx-border-radius: 8; -fx-background-radius: 8; -fx-background-color: #080f1a;");
        VBox.setMargin(statusBox, new Insets(0, 15, 0, 15));
        Label statTitle = new Label("SYSTEM STATUS"); statTitle.setStyle("-fx-text-fill: #5a7596; -fx-font-size: 10px; -fx-font-weight: bold;");
        Label statValue = new Label("● Online"); statValue.setStyle("-fx-text-fill: #00e6aa; -fx-font-size: 12px; -fx-font-weight: bold;");
        statusBox.getChildren().addAll(statTitle, statValue);

        // Aksi Navigasi Sederhana
        menuDash.setOnMouseClicked(e -> mainContent.setCenter(dashboardView));
        menuSert.setOnMouseClicked(e -> mainContent.setCenter(sertifikasiView));

        sidebar.getChildren().addAll(menuDash, menuSert, decoBox, spacer, statusBox);
        return sidebar;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  UI BUILDERS : DASHBOARD & SERTIFIKASI VIEW
    // ─────────────────────────────────────────────────────────────────────────

    private VBox buildDashboardView() {
        // Tiga Kartu di Atas Sejajar
        HBox topCards = new HBox(15);
        
        VBox cardUser = buildCard("👤 Daftar Pengguna", buildPanelUser());
        VBox cardBaterai = buildCard("🔋 Daftar Baterai", buildPanelBaterai());
        VBox cardElektronik = buildCard("🔌 Elektronik", buildPanelElektronik());

        // --- MENGATUR PROPORSI LEBAR KARTU ---
        // Memberi nilai awal yang lebih besar pada tabel Baterai agar tampil lebih luas
        cardUser.setPrefWidth(300);
        cardBaterai.setPrefWidth(450); // <-- Tabel baterai kita perlebar di sini
        cardElektronik.setPrefWidth(350);

        HBox.setHgrow(cardUser, Priority.ALWAYS);
        HBox.setHgrow(cardBaterai, Priority.ALWAYS);
        HBox.setHgrow(cardElektronik, Priority.ALWAYS);
        
        // Memastikan lebar tetap seimbang jika aplikasi di-maximize
        cardUser.setMaxWidth(Double.MAX_VALUE);
        cardBaterai.setMaxWidth(Double.MAX_VALUE);
        cardElektronik.setMaxWidth(Double.MAX_VALUE);

        topCards.getChildren().addAll(cardUser, cardBaterai, cardElektronik);

        // Log di Bawah
        VBox logPanel = buildLogPanel();
        VBox.setVgrow(logPanel, Priority.ALWAYS);

        VBox dashboard = new VBox(15, topCards, logPanel);
        return dashboard;
    }

    private VBox buildSertifikasiView() {
        VBox view = new VBox(20);
        view.setPadding(new Insets(20));
        
        // Judul Halaman
        Label lblTitle = new Label("📑 Pengelola Dokumen Sertifikasi");
        lblTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        // Tombol Muat Ulang
        Button btnRefresh = new Button("↻ Muat Ulang Dokumen");
        btnRefresh.setStyle("-fx-background-color: " + COLOR_ACCENT + "; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 8 15; -fx-background-radius: 5;");
        
        HBox header = new HBox(15, lblTitle, btnRefresh);
        header.setAlignment(Pos.CENTER_LEFT);

        // Membuat Tabel Dokumen
        TableView<java.io.File> tableDocs = new TableView<>();
        tableDocs.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Kolom 1: Nama File
        TableColumn<java.io.File, String> colName = new TableColumn<>("Nama Dokumen PDF");
        colName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));

        // Kolom 2: Ukuran File
        TableColumn<java.io.File, String> colSize = new TableColumn<>("Ukuran");
        colSize.setPrefWidth(100);
        colSize.setMaxWidth(100);
        colSize.setCellValueFactory(data -> {
            long kb = data.getValue().length() / 1024;
            return new javafx.beans.property.SimpleStringProperty(kb + " KB");
        });

        // Kolom 3: Tombol Aksi (Buka Dokumen)
        TableColumn<java.io.File, Void> colAction = new TableColumn<>("Aksi");
        colAction.setPrefWidth(120);
        colAction.setMaxWidth(120);
        colAction.setCellFactory(param -> new javafx.scene.control.TableCell<>() {
            private final Button btnBuka = new Button("Buka PDF");
            {
            	btnBuka.setStyle("-fx-background-color: " + COLOR_ACCENT + "; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 4;");
                btnBuka.setOnAction(e -> {
                    java.io.File file = getTableView().getItems().get(getIndex());
                    try {
                        // Menggunakan Desktop API bawaan Java untuk membuka file dengan aplikasi PDF OS
                        if (java.awt.Desktop.isDesktopSupported()) {
                            java.awt.Desktop.getDesktop().open(file);
                            log("Membuka dokumen: " + file.getName());
                        } else {
                            err("Sistem operasi tidak mendukung fitur buka file otomatis.");
                        }
                    } catch (Exception ex) {
                        err("Gagal membuka file! Pastikan file tidak terhapus.");
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btnBuka);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        tableDocs.getColumns().addAll(colName, colSize, colAction);

        // Fungsi untuk membaca isi folder dan memasukkannya ke tabel
        Runnable loadFiles = () -> {
            java.io.File dir = new java.io.File("."); // Folder root proyek (pbo-s4-jdbc)
            // Hanya ambil file yang berakhiran .pdf dan depannya "Sertifikat"
            java.io.File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".pdf") && name.startsWith("Sertifikat"));
            
            tableDocs.getItems().clear();
            if (files != null && files.length > 0) {
                tableDocs.getItems().addAll(files);
            }
        };

        // Pasang aksi tombol refresh dan jalankan pemuatan pertama kali
        btnRefresh.setOnAction(e -> {
            loadFiles.run();
            log("Daftar dokumen berhasil diperbarui.");
        });
        loadFiles.run(); 

        VBox.setVgrow(tableDocs, Priority.ALWAYS);
        view.getChildren().addAll(header, tableDocs);

        return view;
    }

    private VBox buildCard(String title, Region content) {
        VBox card = new VBox(0);
        card.setStyle(STYLE_CARD);
        card.setPadding(new Insets(15));
        
        HBox header = new HBox();
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-text-fill: " + COLOR_ACCENT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label lblDots = new Label("•••");
        lblDots.setStyle("-fx-text-fill: " + COLOR_TEXT_DIM + ";");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        header.getChildren().addAll(lblTitle, sp, lblDots);
        
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: transparent; -fx-border-color: transparent transparent " + COLOR_SEPARATOR + " transparent;");
        sep.setPadding(new Insets(10, 0, 10, 0));

        card.getChildren().addAll(header, sep, content);
        return card;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  PANELS (PENGGUNA, BATERAI, ELEKTRONIK)
    // ─────────────────────────────────────────────────────────────────────────

    private VBox buildPanelUser() {
        tblUser = new TableView<>(userList);
        setupUserColumns();

        tblUser.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                userTerpilih = newVal;
                refreshBateraiTable(userTerpilih);
                log("User dipilih: " + userTerpilih.getNama());
            }
        });

        HBox tools = new HBox(8);
        tools.setPadding(new Insets(0, 0, 15, 0));
        Button btnAdd = new Button("+ Tambah"); btnAdd.setStyle(STYLE_BTN_ACCENT);
        Button btnEdit = new Button("⟎ Edit");   btnEdit.setStyle(STYLE_BTN_EDIT);
        Button btnDel = new Button("+ Hapus"); btnDel.setStyle(STYLE_BTN_DANGER); // Gambar aslinya aneh tulis "+ Hapus", kita ikuti
        
        btnAdd.setOnAction(e -> dialogTambahUser());
        btnEdit.setOnAction(e -> dialogEditUser());
        btnDel.setOnAction(e -> hapusUser());

        if (!currentUser.isAdmin()) { tools.setVisible(false); }
        tools.getChildren().addAll(btnAdd, btnEdit, btnDel);

        VBox layout = new VBox(0, tools, tblUser, buildTableFooter(userList));
        VBox.setVgrow(tblUser, Priority.ALWAYS);
        return layout;
    }

    private VBox buildPanelBaterai() {
        tblBaterai = new TableView<>(bateraiList);
        setupBateraiColumns();

        tblBaterai.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                bateraiTerpilih = newVal;
                refreshElektronikTable(bateraiTerpilih);
                log("Baterai dipilih: " + bateraiTerpilih.getIdBaterai());
            }
        });

     // Empty State
        VBox emptyState = new VBox(8);
        emptyState.setAlignment(Pos.CENTER);
        Label icon = new Label("🔋"); icon.setStyle("-fx-font-size: 30px; -fx-opacity: 0.3;");
        Label lblEmpty = new Label("Belum ada data baterai"); lblEmpty.setStyle("-fx-text-fill: #94b0d1; -fx-font-size: 12px;");
        Label lblSub = new Label("Klik \"+ Tambah\" untuk menambahkan baterai baru"); lblSub.setStyle("-fx-text-fill: " + COLOR_TEXT_DIM + "; -fx-font-size: 10px;");
        emptyState.getChildren().addAll(icon, lblEmpty, lblSub);
        
        StackPane tableStack = new StackPane();
        emptyState.visibleProperty().bind(Bindings.isEmpty(bateraiList));
        tblBaterai.visibleProperty().bind(Bindings.isNotEmpty(bateraiList));
        tableStack.getChildren().addAll(tblBaterai, emptyState);

        HBox tools = new HBox(8);
        tools.setPadding(new Insets(0, 0, 15, 0));
        Button btnAdd = new Button("+ Tambah"); btnAdd.setStyle(STYLE_BTN_ACCENT);
        Button btnEdit = new Button("⟎ Edit");   btnEdit.setStyle(STYLE_BTN_EDIT);
        Button btnDel = new Button("+ Hapus"); btnDel.setStyle(STYLE_BTN_DANGER);
        Button btnSert = new Button("↻ Sertifi."); btnSert.setStyle(STYLE_BTN_PURPLE);
        
        // Tombol Charge
        Button btnCharge = new Button("\u26A1 Charge"); 
        btnCharge.setStyle(STYLE_BTN_SUCCESS);

        // --- INI BAGIAN YANG SEBELUMNYA HILANG ---
        btnAdd.setOnAction(e -> dialogTambahBaterai());
        btnEdit.setOnAction(e -> dialogEditBaterai());
        btnDel.setOnAction(e -> hapusBaterai());
        btnSert.setOnAction(e -> ujiSertifikasi());
        // -----------------------------------------
        
        btnCharge.setOnAction(e -> chargeBaterai());

        // Memasukkan tombol ke layout berdasarkan peran
        if (currentUser.isAdmin()) { 
            tools.getChildren().addAll(btnAdd, btnEdit, btnDel, btnSert, btnCharge); 
        } else { 
            tools.getChildren().addAll(btnAdd, btnEdit, btnDel, btnCharge); 
        }

        VBox layout = new VBox(0, tools, tableStack, buildTableFooter(bateraiList));
        VBox.setVgrow(tableStack, Priority.ALWAYS);
        return layout;
    }

    private VBox buildPanelElektronik() {
        tblElektronik = new TableView<>(elektronikList);
        setupElektronikColumns();

        tblElektronik.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) { elektronikTerpilih = newVal; }
        });

        // Empty State
        VBox emptyState = new VBox(8);
        emptyState.setAlignment(Pos.CENTER);
        Label icon = new Label("🔌"); icon.setStyle("-fx-font-size: 30px; -fx-opacity: 0.3;");
        Label lblEmpty = new Label("Belum ada data perangkat"); lblEmpty.setStyle("-fx-text-fill: #94b0d1; -fx-font-size: 12px;");
        Label lblSub = new Label("Klik \"+ Tambah\" untuk menambahkan perangkat baru"); lblSub.setStyle("-fx-text-fill: " + COLOR_TEXT_DIM + "; -fx-font-size: 10px;");
        emptyState.getChildren().addAll(icon, lblEmpty, lblSub);
        
        StackPane tableStack = new StackPane();
        emptyState.visibleProperty().bind(Bindings.isEmpty(elektronikList));
        tblElektronik.visibleProperty().bind(Bindings.isNotEmpty(elektronikList));
        tableStack.getChildren().addAll(tblElektronik, emptyState);

        HBox tools = new HBox(8);
        tools.setPadding(new Insets(0, 0, 15, 0));
        Button btnAdd = new Button("+ Tambah");  btnAdd.setStyle(STYLE_BTN_ACCENT);
        Button btnEdit = new Button("⟎ Edit");    btnEdit.setStyle(STYLE_BTN_EDIT);
        
        // --- TAMBAHAN BARU: Tombol Hapus ---
        Button btnDel = new Button("+ Hapus");   btnDel.setStyle(STYLE_BTN_DANGER);
        
        Button btnSim = new Button("+ Simulasi"); btnSim.setStyle(STYLE_BTN_WARNING);

        // Pengaturan Aksi Tombol
        btnAdd.setOnAction(e -> dialogTambahElektronik());
        btnEdit.setOnAction(e -> dialogEditElektronik());
        btnDel.setOnAction(e -> hapusElektronik()); // Memanggil fungsi hapus baru
        btnSim.setOnAction(e -> jalankanSimulasi());

        // Menyusun tombol ke Layout
        tools.getChildren().addAll(btnAdd, btnEdit, btnDel, btnSim);

        VBox layout = new VBox(0, tools, tableStack, buildTableFooter(elektronikList));
        VBox.setVgrow(tableStack, Priority.ALWAYS);
        return layout;
    }
    
    // Komponen Paginasi di Bawah Tabel
 // Komponen Footer di Bawah Tabel (Tanpa Paginasi)
    private HBox buildTableFooter(ObservableList<?> listData) {
        HBox footer = new HBox();
        footer.setPadding(new Insets(10, 0, 0, 0));
        footer.setAlignment(Pos.CENTER_LEFT);
        
        Label lblInfo = new Label();
        lblInfo.setStyle("-fx-text-fill: " + COLOR_TEXT_DIM + "; -fx-font-size: 10px;");
        
        // Bind text to list size
        lblInfo.textProperty().bind(Bindings.createStringBinding(() -> {
            int size = listData.size();
            return size == 0 ? "Menampilkan 0 data" : "Menampilkan total " + size + " data";
        }, listData));

        footer.getChildren().add(lblInfo);
        return footer;
    }

    private VBox buildLogPanel() {
        VBox card = new VBox(10);
        card.setStyle(STYLE_CARD);
        card.setPadding(new Insets(15));
        
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label lblTitle = new Label("📉 EVBattery System Log"); // Icon line chart
        lblTitle.setStyle("-fx-text-fill: " + COLOR_ACCENT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button btnClear = new Button("🗑 Clear Log");
        btnClear.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-border-color: #263e5e; -fx-border-radius: 4; -fx-cursor: hand;");
        btnClear.setOnAction(e -> logArea.clear());
        
        header.getChildren().addAll(lblTitle, sp, btnClear);

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setStyle(
            "-fx-control-inner-background: #040810; " + // Super gelap
            "-fx-text-fill: #00e6aa; -fx-font-family: 'Consolas', 'Courier New', monospace; " +
            "-fx-font-size: 11px; -fx-background-radius: 6px; " +
            "-fx-border-color: " + COLOR_SEPARATOR + "; -fx-border-radius: 6px;");
        
        VBox.setVgrow(logArea, Priority.ALWAYS);
        card.getChildren().addAll(header, logArea);
        card.setMinHeight(200); // Tinggi minimal panel log
        return card;
    }

    private HBox buildFooter() {
        HBox footer = new HBox();
        footer.setStyle("-fx-background-color: " + COLOR_CARD + "; -fx-padding: 10 20 10 20; -fx-border-color: " + COLOR_SEPARATOR + " transparent transparent transparent;");
        footer.setAlignment(Pos.CENTER_LEFT);

        Label info = new Label("© 2025 EVBattery Management System  |  v3.0 (JavaFX Engine)");
        info.setStyle("-fx-text-fill: " + COLOR_TEXT_DIM + "; -fx-font-size: 11px;");

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        
        Button btnRefresh = new Button("↻ Refresh"); 
        btnRefresh.setStyle(STYLE_BTN_ACCENT);
        btnRefresh.setOnAction(e -> refreshAllData());

        footer.getChildren().addAll(info, sp, btnRefresh);
        return footer;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TABLE COLUMNS SETUP
    // ─────────────────────────────────────────────────────────────────────────

    private void setupUserColumns() {
        TableColumn<User, String> cNama = new TableColumn<>("Nama");
        cNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        TableColumn<User, String> cPeran = new TableColumn<>("Peran");
        cPeran.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPeran()));
        tblUser.getColumns().addAll(cNama, cPeran);
        tblUser.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void setupBateraiColumns() {
        TableColumn<Baterai, String> cId = new TableColumn<>("ID Baterai");
        cId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdBaterai()));
        
        // --- TAMBAHAN BARU: Kolom Daya ---
        TableColumn<Baterai, String> cDaya = new TableColumn<>("Daya");
        cDaya.setCellValueFactory(d -> new SimpleStringProperty(
            String.format("%.2f kWh", d.getValue().getKapasitasSekarang())
        ));
        
        TableColumn<Baterai, String> cHealth = new TableColumn<>("Health");
        cHealth.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.0f%%", d.getValue().getHealth())));
        
        TableColumn<Baterai, String> cStatus = new TableColumn<>("Status");
        cStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatusSertifikasi()));

        // Jangan lupa masukkan cDaya ke dalam urutan penambahan kolom
        tblBaterai.getColumns().addAll(cId, cDaya, cHealth, cStatus);
        tblBaterai.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }
    
    private void setupElektronikColumns() {
        // --- TAMBAHAN BARU: Kolom Checkbox ---
        TableColumn<ElektronikRumah, Void> cCheck = new TableColumn<>("Pilih");
        cCheck.setCellFactory(param -> new TableCell<>() {
            private final CheckBox checkBox = new CheckBox();
            {
                checkBox.setOnAction(event -> {
                    ElektronikRumah e = getTableView().getItems().get(getIndex());
                    if (e != null) e.setDipilih(checkBox.isSelected());
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    ElektronikRumah e = getTableView().getItems().get(getIndex());
                    if (e != null) {
                        checkBox.setSelected(e.isDipilih());
                        setGraphic(checkBox);
                        setAlignment(Pos.CENTER);
                    }
                }
            }
        });
        cCheck.setPrefWidth(55); // Ukuran kolom pas untuk Checkbox

        TableColumn<ElektronikRumah, String> cNama = new TableColumn<>("Perangkat");
        cNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        TableColumn<ElektronikRumah, String> cWatt = new TableColumn<>("Konsumsi (W)");
        cWatt.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getKonsumsiWatt())));
        
        // Masukkan cCheck ke urutan pertama kolom tabel
        tblElektronik.getColumns().addAll(cCheck, cNama, cWatt);
        tblElektronik.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  CRUD LOGIC
    // ─────────────────────────────────────────────────────────────────────────

    private void dialogTambahUser() {
        TextField fNama = new TextField();
        PasswordField fPass = new PasswordField();
        TextField fAlamat = new TextField();
        TextField fPeran = new TextField();
        CheckBox cbAdmin = new CheckBox("Jadikan Admin");
        cbAdmin.setStyle("-fx-text-fill: white;");

        String[] labels = {"Nama", "Password", "Alamat", "Peran", "Role"};
        Control[] fields = {fNama, fPass, fAlamat, fPeran, cbAdmin};

        if (showStyledForm("Tambah User Baru", labels, fields)) {
            User u = new User(fNama.getText(), fPass.getText(), fAlamat.getText(), fPeran.getText(), cbAdmin.isSelected());
            if (DatabaseManager.insertUser(u) > 0) { refreshAllData(); log("User ditambahkan."); }
            else err("Gagal tambah user.");
        }
    }

    private void dialogEditUser() {
        if (userTerpilih == null) { err("Pilih user yang akan diedit!"); return; }
        TextField fNama = new TextField(userTerpilih.getNama());
        PasswordField fPass = new PasswordField(); fPass.setPromptText("Biarkan kosong jika tidak diubah");
        TextField fAlamat = new TextField(userTerpilih.getAlamat());
        TextField fPeran = new TextField(userTerpilih.getPeran());
        CheckBox cbAdmin = new CheckBox("Jadikan Admin");
        cbAdmin.setSelected(userTerpilih.isAdmin());
        cbAdmin.setStyle("-fx-text-fill: white;");

        String[] labels = {"Nama", "Password Baru", "Alamat", "Peran", "Role"};
        Control[] fields = {fNama, fPass, fAlamat, fPeran, cbAdmin};

        if (showStyledForm("Edit User", labels, fields)) {
            userTerpilih.setNama(fNama.getText());
            if (!fPass.getText().isEmpty()) { userTerpilih.setPassword(fPass.getText()); }
            userTerpilih.setAlamat(fAlamat.getText());
            userTerpilih.setPeran(fPeran.getText());
            userTerpilih.setAdmin(cbAdmin.isSelected());
            
            DatabaseManager.updateUser(userTerpilih); 
            refreshAllData(); 
            log("Data user diperbarui.");
        }
    }

    private void hapusUser() {
        if (userTerpilih == null) { err("Pilih user di tabel!"); return; }
        if (confirm("Hapus user '" + userTerpilih.getNama() + "'?")) {
            if (DatabaseManager.deleteUser(userTerpilih.getId())) {
                refreshAllData(); log("User dihapus.");
            }
        }
    }

    private void dialogTambahBaterai() {
        if (userTerpilih == null) { err("Pilih user terlebih dahulu!"); return; }
        
        int urutanBaru = bateraiList.size() + 1;
        String namaUser = userTerpilih.getNama();
        
        TextField fId = new TextField();
        
        // Nama otomatis secara default langsung menggunakan "EVBattery"
        fId.setText(String.format("EVBattery %02d %s", urutanBaru, namaUser));
        
        TextField fKap = new TextField();
        fKap.setId("inputKap");
        TextField fHealth = new TextField(); 
        fKap.setId("inputSoH");

        // Opsi "Jenis" sudah dihapus dari label dan array fields
        String[] labels = {"ID Baterai", "Kapasitas (kWh)", "Kesehatan / SoH (%)"};
        Control[] fields = {fId, fKap, fHealth};

        if (showStyledForm("Tambah Baterai", labels, fields)) {
            try {
                double kap = Double.parseDouble(fKap.getText());
                double soh = Double.parseDouble(fHealth.getText());
                
                // Paksa sistem untuk selalu membuat EVBattery baru
                Baterai b = new EVBattery(fId.getText(), kap, "Lithium", soh);
                b.setHealth(soh);
                
                if (DatabaseManager.insertBaterai(b, userTerpilih.getId()) > 0) {
                    refreshBateraiTable(userTerpilih); 
                    log("Baterai EV baru berhasil ditambahkan.");
                }
            } catch (NumberFormatException ex) {
                err("Kapasitas dan Kesehatan harus berupa angka!");
            }
        }
    }

    private void dialogEditBaterai() {
        if (bateraiTerpilih == null) { err("Pilih baterai yang akan diedit!"); return; }
        TextField fId = new TextField(bateraiTerpilih.getIdBaterai());
        TextField fKap = new TextField(String.valueOf(bateraiTerpilih.getKapasitasDesain()));
        TextField fHealth = new TextField(String.valueOf(bateraiTerpilih.getHealth()));

        String[] labels = {"ID Baterai", "Kapasitas (kWh)", "Kesehatan / SoH (%)"};
        Control[] fields = {fId, fKap, fHealth};

        if (showStyledForm("Edit Baterai", labels, fields)) {
            try {
                bateraiTerpilih.setIdBaterai(fId.getText());
                bateraiTerpilih.setKapasitasDesain(Double.parseDouble(fKap.getText()));
                bateraiTerpilih.setHealth(Double.parseDouble(fHealth.getText()));
                
                DatabaseManager.updateBaterai(bateraiTerpilih);
                refreshBateraiTable(userTerpilih); 
                log("Baterai diperbarui.");
            } catch (NumberFormatException ex) {
                err("Kapasitas dan Kesehatan harus berupa angka!");
            }
        }
    }

    private void hapusBaterai() {
        if (bateraiTerpilih == null) { err("Pilih baterai!"); return; }
        if (confirm("Hapus baterai " + bateraiTerpilih.getIdBaterai() + "?")) {
            if (DatabaseManager.deleteBaterai(bateraiTerpilih.getDbId())) {
                refreshBateraiTable(userTerpilih); log("Baterai dihapus.");
            }
        }
    }

    private void ujiSertifikasi() {
        if (bateraiTerpilih == null) { err("Pilih baterai!"); return; }
        
        double health = bateraiTerpilih.getHealth();
        String statusBaru = "";
        
        // Tema warna khusus untuk pop-up
        String alertStyle = "-fx-background-color: " + COLOR_CARD + ";";
        String textStyle = "-fx-text-fill: white; -fx-font-size: 13px;";
        
        if (health >= 80.0) {
            statusBaru = "Layak \u2705"; // ✅
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Sertifikasi Baterai");
            alert.setHeaderText(null);
            
            // Trik Jitu: Paksa teks jadi putih menggunakan Label kustom
            Label lblContent = new Label("EV Battery masih layak digunakan!");
            lblContent.setStyle(textStyle);
            alert.getDialogPane().setContent(lblContent);
            alert.getDialogPane().setStyle(alertStyle);
            
            alert.showAndWait();
            
        } else if (health >= 40.0) {
            statusBaru = "Terverifikasi \u267B\uFE0F"; // ♻️
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Sertifikasi Baterai");
            alert.setHeaderText(null);
            
            Label lblContent = new Label("Baterai masih dapat direkondisi menjadi Baterai Second Life!");
            lblContent.setStyle(textStyle);
            alert.getDialogPane().setContent(lblContent);
            alert.getDialogPane().setStyle(alertStyle);
            
            // Membuat tombol kustom
            ButtonType btnBuatDokumen = new ButtonType("Buat dokumen", ButtonBar.ButtonData.OK_DONE);
            ButtonType btnBatal = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
            
            alert.getButtonTypes().setAll(btnBuatDokumen, btnBatal);
            
            java.util.Optional<ButtonType> result = alert.showAndWait();
            
            if (result.isPresent() && result.get() == btnBuatDokumen) {
                bateraiTerpilih.setStatusSertifikasi(statusBaru); 
                log("Memproses pembuatan dokumen sertifikasi...");
                
                boolean sukses = DocumentGenerator.buatSertifikat(userTerpilih, bateraiTerpilih);
                
                if (sukses) {
                    log("Dokumen berhasil dibuat: Sertifikat_" + userTerpilih.getNama() + "_" + bateraiTerpilih.getIdBaterai() + ".pdf");
                    
                    Alert alertSukses = new Alert(Alert.AlertType.INFORMATION);
                    alertSukses.setTitle("Sertifikat Berhasil Dibuat");
                    alertSukses.setHeaderText(null);
                    
                    Label lblSukses = new Label("Dokumen sertifikasi telah berhasil di-generate sebagai PDF dan tersimpan di dalam folder proyek Anda.");
                    lblSukses.setStyle(textStyle);
                    lblSukses.setWrapText(true); // Agar teks panjang otomatis turun ke baris baru
                    
                    alertSukses.getDialogPane().setContent(lblSukses);
                    alertSukses.getDialogPane().setStyle(alertStyle);
                    alertSukses.showAndWait();
                } else {
                    err("Gagal membuat dokumen! Pastikan file template.docx ada di folder proyek.");
                }
            }
            
        } else {
            statusBaru = "Tidak Layak \u274C"; // ❌
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Sertifikasi Baterai");
            alert.setHeaderText(null);
            
            Label lblContent = new Label("Maaf baterai ini tidak layak untuk direkondisi!");
            lblContent.setStyle(textStyle);
            alert.getDialogPane().setContent(lblContent);
            alert.getDialogPane().setStyle(alertStyle);
            
            alert.showAndWait();
        }
        
        // Simpan status baru ke objek dan update MySQL
        bateraiTerpilih.setStatusSertifikasi(statusBaru);
        DatabaseManager.updateBaterai(bateraiTerpilih);
        refreshBateraiTable(userTerpilih);
        log("Sertifikasi " + bateraiTerpilih.getIdBaterai() + " diselesaikan dengan status: " + statusBaru);
    }
    
    private void chargeBaterai() {
        if (bateraiTerpilih == null) { err("Pilih baterai di tabel terlebih dahulu!"); return; }
        
        // Simpan kapasitas desain awal (default baterai)
        double kapasitasDefault = bateraiTerpilih.getKapasitasDesain();
        
        // Set kapasitas sekarang kembali penuh sesuai kapasitas desain
        bateraiTerpilih.setKapasitasSekarang(kapasitasDefault);
        
        // Update data ke MySQL lewat DatabaseManager
        if (DatabaseManager.updateBaterai(bateraiTerpilih)) {
            // Refresh tabel agar kolom "Daya" yang baru langsung ter-update angkanya
            refreshBateraiTable(userTerpilih); 
            log("Baterai " + bateraiTerpilih.getIdBaterai() + " berhasil di-charge penuh kembali ke " + kapasitasDefault + " kWh.");
        } else {
            err("Gagal melakukan pengisian daya di database!");
        }
    }

    private void dialogTambahElektronik() {
        if (bateraiTerpilih == null) { err("Pilih baterai!"); return; }
        TextField fNama = new TextField();
        TextField fWatt = new TextField("100");
        if (showStyledForm("Tambah Perangkat", new String[]{"Nama", "Watt"}, new Control[]{fNama, fWatt})) {
            try {
                ElektronikRumah e = new ElektronikRumah(fNama.getText(), Double.parseDouble(fWatt.getText()));
                if (DatabaseManager.insertElektronik(e, bateraiTerpilih.getDbId()) > 0) {
                    refreshElektronikTable(bateraiTerpilih); log("Perangkat ditambahkan.");
                }
            } catch (NumberFormatException ex) {
                err("Watt harus berupa angka!");
            }
        }
    }

    private void dialogEditElektronik() {
        if (elektronikTerpilih == null) { err("Pilih perangkat yang akan diedit!"); return; }
        TextField fNama = new TextField(elektronikTerpilih.getNama());
        TextField fWatt = new TextField(String.valueOf(elektronikTerpilih.getKonsumsiWatt()));

        String[] labels = {"Nama Perangkat", "Konsumsi (Watt)"};
        Control[] fields = {fNama, fWatt};

        if (showStyledForm("Edit Perangkat", labels, fields)) {
            try {
                elektronikTerpilih.setNama(fNama.getText());
                elektronikTerpilih.setKonsumsiWatt(Double.parseDouble(fWatt.getText()));
                
                DatabaseManager.updateElektronik(elektronikTerpilih);
                refreshElektronikTable(bateraiTerpilih); 
                log("Perangkat diperbarui.");
            } catch (NumberFormatException ex) {
                err("Watt harus berupa angka!");
            }
        }
    }
    
    private void hapusElektronik() {
        if (elektronikTerpilih == null) { err("Pilih perangkat elektronik di tabel terlebih dahulu!"); return; }
        if (confirm("Hapus perangkat '" + elektronikTerpilih.getNama() + "'?")) {
            if (DatabaseManager.deleteElektronik(elektronikTerpilih.getId())) {
                refreshElektronikTable(bateraiTerpilih); 
                log("Perangkat elektronik '" + elektronikTerpilih.getNama() + "' berhasil dihapus.");
                elektronikTerpilih = null; // Reset seleksi
            } else {
                err("Gagal menghapus perangkat elektronik dari database.");
            }
        }
    }
    
    private void jalankanSimulasi() {
        if (bateraiTerpilih == null) { err("Pilih baterai!"); return; }
        TextInputDialog d = new TextInputDialog("1");
        d.setTitle("Simulasi"); d.setHeaderText("Masukkan durasi (jam):");
        d.showAndWait().ifPresent(s -> {
            try {
                int jam = Integer.parseInt(s);
                
                StringBuilder sb = new StringBuilder();
                double totalKwh = 0;
                sb.append("> Analisis Baterai: ").append(bateraiTerpilih.getIdBaterai()).append("\n");
                
                // --- PROSES PENYARINGAN FILTER CHECKBOX ---
                java.util.List<ElektronikRumah> aktif = new java.util.ArrayList<>();
                for (ElektronikRumah e : elektronikList) {
                    if (e.isDipilih()) {
                        aktif.add(e);
                    }
                }
                
                // Interupsi simulasi jika tidak ada satu pun yang dicentang
                if (aktif.isEmpty()) {
                    sb.append("  (Tidak ada perangkat elektronik yang dicentang untuk disimulasikan)\n");
                    logArea.appendText("\n[ " + getTime() + " ] --- SIMULASI " + jam + " JAM ---\n" + sb.toString() + "\n");
                    return;
                }
                
                // Menghitung hanya perangkat yang dicentang saja
                for (ElektronikRumah e : aktif) {
                    double kwh = e.konsumsiKwh(jam);
                    totalKwh += kwh;
                    sb.append("  - ").append(e.getNama())
                      .append(": ").append(String.format("%.2f", kwh)).append(" kWh\n");
                }
                
                double kapasitasSekarang = bateraiTerpilih.getKapasitasSekarang();
                if (kapasitasSekarang >= totalKwh) {
                    bateraiTerpilih.dayaBaterai(totalKwh);
                    sb.append("  Status: BERHASIL. Sisa: ")
                      .append(String.format("%.2f", bateraiTerpilih.getKapasitasSekarang())).append(" kWh\n");
                } else {
                    sb.append("  Status: GAGAL! Kurang daya (Butuh: ")
                      .append(String.format("%.2f", totalKwh)).append(" kWh)\n");
                }
                
                // Sinkronisasi pembaruan daya ke MySQL
                DatabaseManager.updateBaterai(bateraiTerpilih);
                refreshBateraiTable(userTerpilih);
                
                logArea.appendText("\n[ " + getTime() + " ] --- SIMULASI " + jam + " JAM ---\n");
                logArea.appendText(sb.toString() + "\n");
                
            } catch (NumberFormatException ex) {
                err("Input harus berupa angka murni tanpa spasi/huruf!");
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  DATA REFRESHERS
    // ─────────────────────────────────────────────────────────────────────────

    private void refreshAllData() {
        userList.clear();
        bateraiList.clear();
        elektronikList.clear();
        if (currentUser.isAdmin()) userList.addAll(DatabaseManager.getAllUsers());
        else userList.add(currentUser);
        log("Database di-refresh.");
    }

    private void refreshBateraiTable(User u) {
        bateraiList.clear();
        elektronikList.clear();
        bateraiList.addAll(DatabaseManager.getBateraiByUserId(u.getId()));
    }

    private void refreshElektronikTable(Baterai b) {
        elektronikList.clear();
        elektronikList.addAll(DatabaseManager.getElektronikByBateraiId(b.getDbId()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  HELPERS (DIALOGS & LOGS)
    // ─────────────────────────────────────────────────────────────────────────

    private boolean showStyledForm(String title, String[] labels, Control[] fields) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle(title);
        d.getDialogPane().setStyle("-fx-background-color: " + COLOR_CARD + "; -fx-border-color: " + COLOR_SEPARATOR + "; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        VBox v = new VBox(10);
        v.setPadding(new Insets(20));
        for (int i = 0; i < labels.length; i++) {
            Label l = new Label(labels[i]); l.setStyle("-fx-text-fill: #6e91b9; -fx-font-size: 11px;");
            fields[i].setStyle("-fx-background-color: #040810; -fx-text-fill: white; -fx-border-color: #1e3556; -fx-border-radius: 4px;");
            fields[i].setMaxWidth(Double.MAX_VALUE);
            v.getChildren().addAll(l, fields[i]);
        }
        d.getDialogPane().setContent(v);
        Optional<ButtonType> res = d.showAndWait();
        return res.isPresent() && res.get() == ButtonType.OK;
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        a.showAndWait();
        return a.getResult() == ButtonType.YES;
    }

    private void err(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg); a.showAndWait();
    }

    private String getTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    private void log(String msg) {
        // Format log sesuai gambar dengan timestamp
        logArea.appendText("[ " + getTime() + " ] ✔ " + msg + "\n");
    }

    // =========================================================================
    //  SAFE CSS LOADER
    // =========================================================================
    private void applySafeCss(Scene scene) {
        try {
            java.io.File tempCss = java.io.File.createTempFile("evbattery_style", ".css");
            tempCss.deleteOnExit(); 
            
            String css = 
               ".root { -fx-font-family: 'Segoe UI', Helvetica, Arial, sans-serif; -fx-font-size: 12px; }\n" +
               ".label { -fx-text-fill: white; }\n" +
               
               // --- PERBAIKAN: Memaksa warna teks Pop-Up/Dialog menjadi putih cerah ---
               ".dialog-pane { -fx-background-color: " + COLOR_CARD + "; }\n" +
               ".dialog-pane .label { -fx-text-fill: white; }\n" +
               ".dialog-pane > .content.label { -fx-text-fill: white; -fx-font-size: 13px; }\n" +
               ".dialog-pane:header .header-panel { -fx-background-color: " + COLOR_CARD + "; }\n" +
               ".dialog-pane:header .header-panel .label { -fx-text-fill: white; }\n" +
               ".dialog-pane .text { -fx-fill: white; }\n" +
               // ------------------------------------------------------------------------
               
               // Style TableView Modern
               ".table-view {\n" +
               "  -fx-background-color: transparent;\n" +
               "  -fx-base: " + COLOR_CARD + ";\n" +
               "  -fx-control-inner-background: " + COLOR_CARD + ";\n" +
               "  -fx-table-cell-border-color: transparent;\n" + 
               "  -fx-table-header-border-color: transparent;\n" +
               "  -fx-border-color: #112036;\n" + 
               "  -fx-border-radius: 6px;\n" +
               "}\n" +
               ".table-view .column-header-background { -fx-background-color: transparent; -fx-padding: 0 0 5 0; }\n" +
               ".table-view .column-header {\n" +
               "  -fx-background-color: " + COLOR_CARD + ";\n" + 
               "  -fx-border-color: transparent transparent #162842 transparent;\n" + 
               "  -fx-border-width: 1px;\n" +
               "  -fx-padding: 8 5 8 5;\n" +
               "}\n" +
               ".table-view .column-header .label {\n" +
               "  -fx-text-fill: " + COLOR_ACCENT + ";\n" + 
               "  -fx-font-weight: bold;\n" +
               "  -fx-font-size: 11px;\n" +
               "  -fx-alignment: CENTER_LEFT;\n" +
               "}\n" +
               ".table-view .table-row-cell {\n" +
               "  -fx-background-color: " + COLOR_CARD + ";\n" +
               "  -fx-text-fill: white;\n" +
               "  -fx-border-color: transparent transparent #0d1a2b transparent;\n" +
               "}\n" +
               ".table-view .table-row-cell:filled:selected {\n" +
               "  -fx-background-color: #0c2b4d;\n" + 
               "}\n" +
               ".table-view .table-row-cell:filled:hover {\n" +
               "  -fx-background-color: #101e30;\n" + 
               "}\n" +
               ".table-view .table-cell { -fx-text-fill: white; -fx-padding: 8 5 8 5; }\n" +
               ".table-view .filler { -fx-background-color: transparent; }\n" +
               ".table-column { -fx-border-color: transparent; }\n" +
               
               ".table-view:focused { -fx-background-color: transparent, transparent, transparent, transparent; }\n" +
               ".text-area:focused { -fx-background-color: transparent, transparent, transparent, transparent; }\n";
            
            java.nio.file.Files.write(tempCss.toPath(), css.getBytes());
            scene.getStylesheets().add(tempCss.toURI().toString());
            
        } catch (Exception e) {
            System.err.println("Gagal memuat CSS Kustom: " + e.getMessage());
        }
    }
}