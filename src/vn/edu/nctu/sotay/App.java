package vn.edu.nctu.sotay;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.text.DecimalFormat;
import java.text.Normalizer;
import java.util.*;
import java.util.List;

/**
 * Prototype desktop application: So tay Cong thuc Nau an.
 * Java SE + Swing only. Data is stored in memory for demonstration.
 */
public class App extends JFrame {
    private static final Color GREEN = new Color(31, 105, 74);             // Nút chính: xanh đậm, chữ trắng
    private static final Color GREEN_DARK = new Color(24, 75, 55);         // Thanh điều hướng
    private static final Color GREEN_LIGHT = new Color(232, 242, 235);     // Nút phụ: nền sáng
    private static final Color GREEN_HOVER = new Color(22, 79, 56);
    private static final Color GREEN_LIGHT_HOVER = new Color(211, 229, 217);
    private static final Color BUTTON_TEXT_DARK = new Color(24, 82, 57);
    private static final Color DISABLED_BG = new Color(235, 239, 236);
    private static final Color DISABLED_TEXT = new Color(103, 114, 107);
    private static final Color BG = new Color(247, 249, 247);
    private static final Color TEXT = new Color(42, 54, 47);
    private static final Color MUTED = new Color(111, 124, 115);
    private static final Color BORDER = new Color(225, 232, 226);
    private static final String[] CATEGORIES = {
            "Món mặn", "Món canh", "Món chay", "Món tráng miệng", "Ăn vặt"
    };

    private final List<Recipe> recipes = new ArrayList<>();
    private final List<Recipe> visibleRecipes = new ArrayList<>();
    private final List<ShoppingItem> shoppingItems = new ArrayList<>();
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageHost = new JPanel(pageLayout);
    private final JLabel pageTitle = new JLabel("Tổng quan");

    // Recipe page controls
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JCheckBox favoritesOnly;
    private JTable recipeTable;
    private DefaultTableModel recipeTableModel;
    private JLabel recipeDetailTitle;
    private JLabel recipeDetailMeta;
    private JTextArea recipeDetailIngredients;
    private JTextArea recipeDetailSteps;
    private JLabel recipeImageLabel;
    private JButton editButton;
    private JButton deleteButton;
    private JButton favoriteButton;

    // Randomizer controls
    private JComboBox<String> randomCategory;
    private JPanel randomResultPanel;

    // Shopping controls
    private JTable chooseRecipeTable;
    private DefaultTableModel chooseRecipeModel;
    private JTable shoppingTable;
    private DefaultTableModel shoppingTableModel;
    private JLabel shoppingSummary;
    private JLabel totalRecipesValue;
    private JLabel favoriteRecipesValue;

    private int nextId = 1;
    private Recipe selectedRecipe;

    public App() {
        super("Sổ tay Công thức Nấu ăn");
        seedData();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1280, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);
        showPage("dashboard", "Tổng quan");
    }

    private void seedData() {
        recipes.add(new Recipe(nextId++, "Thịt kho trứng", "Món mặn", 55, "Trung bình", true,
                "", ingredients(new String[][]{{"Thịt ba chỉ", "500", "g"}, {"Trứng vịt", "4", "quả"},
                        {"Nước dừa", "300", "ml"}, {"Nước mắm", "3", "muỗng"}, {"Đường", "2", "muỗng"}}),
                "1. Luộc trứng, bóc vỏ.\n2. Thịt rửa sạch, cắt miếng vừa ăn.\n3. Ướp thịt với nước mắm, đường và gia vị.\n4. Thắng nước màu, cho thịt vào đảo săn.\n5. Thêm nước dừa và trứng, kho nhỏ lửa đến khi mềm."));
        recipes.add(new Recipe(nextId++, "Canh chua cá", "Món canh", 35, "Dễ", false,
                "", ingredients(new String[][]{{"Cá", "500", "g"}, {"Cà chua", "2", "quả"}, {"Thơm", "1/2", "trái"},
                        {"Đậu bắp", "100", "g"}, {"Me", "30", "g"}, {"Rau om", "1", "ít"}}),
                "1. Cá làm sạch, cắt khúc.\n2. Nấu nước với me, cho cà chua và thơm vào.\n3. Khi nước sôi, cho cá vào nấu chín.\n4. Thêm đậu bắp, nêm vừa ăn.\n5. Tắt bếp, thêm rau om."));
        recipes.add(new Recipe(nextId++, "Đậu hũ sốt cà", "Món chay", 25, "Dễ", true,
                "", ingredients(new String[][]{{"Đậu hũ", "3", "miếng"}, {"Cà chua", "3", "quả"}, {"Hành lá", "1", "ít"},
                        {"Dầu ăn", "2", "muỗng"}}),
                "1. Đậu hũ cắt miếng, chiên vàng nhẹ.\n2. Cà chua băm nhỏ, xào mềm.\n3. Thêm ít nước, nêm gia vị.\n4. Cho đậu hũ vào rim khoảng 5–7 phút.\n5. Thêm hành lá rồi dùng nóng."));
        recipes.add(new Recipe(nextId++, "Chè đậu xanh", "Món tráng miệng", 45, "Dễ", false,
                "", ingredients(new String[][]{{"Đậu xanh", "200", "g"}, {"Đường", "120", "g"}, {"Nước cốt dừa", "200", "ml"},
                        {"Lá dứa", "2", "lá"}}),
                "1. Ngâm đậu xanh khoảng 2 giờ, vo sạch.\n2. Nấu đậu với nước và lá dứa đến mềm.\n3. Thêm đường, khuấy tan.\n4. Nấu nước cốt dừa riêng và rưới lên khi ăn."));
        recipes.add(new Recipe(nextId++, "Gỏi cuốn tôm thịt", "Ăn vặt", 30, "Trung bình", false,
                "", ingredients(new String[][]{{"Tôm", "200", "g"}, {"Thịt heo", "200", "g"}, {"Bánh tráng", "10", "cái"},
                        {"Bún tươi", "200", "g"}, {"Xà lách", "1", "bó"}, {"Hẹ", "1", "ít"}}),
                "1. Luộc tôm và thịt, để nguội rồi thái lát.\n2. Rửa sạch rau, chuẩn bị bún.\n3. Làm mềm bánh tráng bằng nước.\n4. Xếp rau, bún, thịt và tôm lên bánh tráng.\n5. Cuốn chặt tay, dùng với nước chấm."));
    }

    private List<Ingredient> ingredients(String[][] rows) {
        List<Ingredient> result = new ArrayList<>();
        for (String[] row : rows) result.add(new Ingredient(row[0], row[1], row[2]));
        return result;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(GREEN_DARK);
        sidebar.setBorder(new EmptyBorder(22, 16, 18, 16));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("BẾP NHÀ");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel brandSub = new JLabel("SỔ TAY CÔNG THỨC");
        brandSub.setForeground(new Color(193, 218, 201));
        brandSub.setFont(new Font("SansSerif", Font.PLAIN, 10));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(3));
        sidebar.add(brandSub);
        sidebar.add(Box.createVerticalStrut(38));

        addNavButton(sidebar, "⌂", "Tổng quan", "dashboard");
        addNavButton(sidebar, "▤", "Sổ tay món ăn", "recipes");
        addNavButton(sidebar, "✦", "Hôm nay ăn gì?", "random");
        addNavButton(sidebar, "🛒", "Danh sách đi chợ", "shopping");
        sidebar.add(Box.createVerticalGlue());

        JPanel note = new JPanel();
        note.setOpaque(false);
        note.setLayout(new BoxLayout(note, BoxLayout.Y_AXIS));
        JLabel offline = new JLabel("●  BẢN PROTOTYPE");
        offline.setForeground(new Color(196, 224, 204));
        offline.setFont(new Font("SansSerif", Font.BOLD, 11));
        JLabel noteText = new JLabel("Dữ liệu mẫu trên máy");
        noteText.setForeground(new Color(160, 190, 170));
        noteText.setFont(new Font("SansSerif", Font.PLAIN, 11));
        note.add(offline);
        note.add(Box.createVerticalStrut(5));
        note.add(noteText);
        sidebar.add(note);
        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String icon, String text, String page) {
        JButton button = new JButton("  " + icon + "     " + text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setPreferredSize(new Dimension(200, 46));
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        configureButton(button, GREEN_DARK, new Color(245, 250, 246), new Color(43, 99, 73),
                new Insets(0, 12, 0, 8));
        button.addActionListener(e -> {
            String title = switch (page) {
                case "recipes" -> "Sổ tay món ăn";
                case "random" -> "Hôm nay ăn gì?";
                case "shopping" -> "Danh sách đi chợ";
                default -> "Tổng quan";
            };
            showPage(page, title);
        });
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(19, 28, 17, 28));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(18, 28, 18, 28)));
        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        pageTitle.setForeground(TEXT);
        JLabel sub = new JLabel("Quản lý công thức và chuẩn bị bữa ăn mỗi ngày");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(MUTED);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(4));
        titles.add(sub);
        JLabel date = new JLabel("BẾP NHÀ  ·  DESKTOP APP");
        date.setForeground(GREEN);
        date.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.add(titles, BorderLayout.WEST);
        header.add(date, BorderLayout.EAST);

        pageHost.setBackground(BG);
        pageHost.add(buildDashboardPage(), "dashboard");
        pageHost.add(buildRecipesPage(), "recipes");
        pageHost.add(buildRandomPage(), "random");
        pageHost.add(buildShoppingPage(), "shopping");
        main.add(header, BorderLayout.NORTH);
        main.add(pageHost, BorderLayout.CENTER);
        return main;
    }

    private void showPage(String page, String title) {
        pageTitle.setText(title);
        pageLayout.show(pageHost, page);
        if (page.equals("dashboard")) refreshDashboard();
        if (page.equals("recipes")) refreshRecipeTable();
        if (page.equals("shopping")) refreshChooseRecipeTable();
    }

    private JPanel buildDashboardPage() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(0, 18));

        JPanel intro = new JPanel(new BorderLayout());
        intro.setBackground(GREEN_LIGHT);
        intro.setBorder(new EmptyBorder(22, 24, 22, 24));
        JPanel introText = new JPanel();
        introText.setOpaque(false);
        introText.setLayout(new BoxLayout(introText, BoxLayout.Y_AXIS));
        JLabel welcome = new JLabel("Xin chào! Hôm nay nhà mình ăn gì?");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 21));
        welcome.setForeground(GREEN_DARK);
        JLabel desc = new JLabel("Lưu công thức yêu thích, chọn món nhanh và chuẩn bị nguyên liệu dễ dàng.");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        desc.setForeground(new Color(75, 105, 86));
        introText.add(welcome);
        introText.add(Box.createVerticalStrut(7));
        introText.add(desc);
        JButton randomNow = primaryButton("✦  Chọn món ngay");
        randomNow.addActionListener(e -> showPage("random", "Hôm nay ăn gì?"));
        intro.add(introText, BorderLayout.CENTER);
        intro.add(randomNow, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("Tổng số món", "0", "Công thức đã lưu", "▤"));
        stats.add(statCard("Món yêu thích", "0", "Đã đánh dấu", "♥"));
        stats.add(statCard("Danh mục", String.valueOf(CATEGORIES.length), "Nhóm món ăn", "▦"));
        // Store labels for refresh
        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);
        center.add(stats, BorderLayout.NORTH);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 14, 0));
        bottom.setOpaque(false);
        JPanel quick = whiteCard();
        quick.setLayout(new BoxLayout(quick, BoxLayout.Y_AXIS));
        quick.add(sectionTitle("Truy cập nhanh"));
        quick.add(Box.createVerticalStrut(12));
        quick.add(quickAction("＋", "Thêm công thức mới", "Lưu một món ăn vào sổ tay", () -> openRecipeDialog(null)));
        quick.add(Box.createVerticalStrut(8));
        quick.add(quickAction("✦", "Hôm nay ăn gì?", "Để hệ thống chọn món ngẫu nhiên", () -> showPage("random", "Hôm nay ăn gì?")));
        quick.add(Box.createVerticalStrut(8));
        quick.add(quickAction("🛒", "Tạo danh sách đi chợ", "Gộp nguyên liệu từ nhiều món", () -> showPage("shopping", "Danh sách đi chợ")));

        JPanel recent = whiteCard();
        recent.setLayout(new BorderLayout(0, 10));
        recent.add(sectionTitle("Món ăn trong sổ tay"), BorderLayout.NORTH);
        JPanel recentList = new JPanel();
        recentList.setOpaque(false);
        recentList.setLayout(new BoxLayout(recentList, BoxLayout.Y_AXIS));
        for (int i = 0; i < Math.min(3, recipes.size()); i++) {
            Recipe r = recipes.get(i);
            recentList.add(new JLabel("•  " + r.name + "   ·   " + r.category));
            recentList.add(Box.createVerticalStrut(11));
        }
        recent.add(recentList, BorderLayout.CENTER);
        bottom.add(quick);
        bottom.add(recent);
        center.add(bottom, BorderLayout.CENTER);
        page.add(intro, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private JPanel statCard(String title, String value, String description, String icon) {
        JPanel card = whiteCard();
        card.setLayout(new BorderLayout(8, 2));
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setForeground(MUTED);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JLabel v = new JLabel(value);
        if (title.equals("Tổng số món")) totalRecipesValue = v;
        if (title.equals("Món yêu thích")) favoriteRecipesValue = v;
        v.setForeground(TEXT);
        v.setFont(new Font("SansSerif", Font.BOLD, 27));
        JLabel d = new JLabel(description);
        d.setForeground(MUTED);
        d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        left.add(t); left.add(Box.createVerticalStrut(5)); left.add(v); left.add(d);
        JLabel ic = new JLabel(icon, SwingConstants.CENTER);
        ic.setOpaque(true);
        ic.setBackground(GREEN_LIGHT);
        ic.setForeground(GREEN);
        ic.setFont(new Font("SansSerif", Font.BOLD, 22));
        ic.setPreferredSize(new Dimension(48, 48));
        card.add(left, BorderLayout.CENTER);
        card.add(ic, BorderLayout.EAST);
        return card;
    }

    private JPanel quickAction(String icon, String title, String desc, Runnable action) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(true);
        row.setBackground(new Color(249, 251, 249));
        row.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel ico = new JLabel(icon, SwingConstants.CENTER);
        ico.setPreferredSize(new Dimension(34, 34));
        ico.setForeground(GREEN);
        ico.setFont(new Font("SansSerif", Font.BOLD, 19));
        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title); t.setFont(new Font("SansSerif", Font.BOLD, 12)); t.setForeground(TEXT);
        JLabel d = new JLabel(desc); d.setFont(new Font("SansSerif", Font.PLAIN, 10)); d.setForeground(MUTED);
        texts.add(t); texts.add(Box.createVerticalStrut(3)); texts.add(d);
        JButton go = new JButton("›");
        go.setForeground(BUTTON_TEXT_DARK);
        go.setFont(new Font("SansSerif", Font.BOLD, 20));
        go.setBorderPainted(false);
        go.setContentAreaFilled(false);
        go.setOpaque(false);
        go.setFocusPainted(false);
        go.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        go.addActionListener(e -> action.run());
        row.add(ico, BorderLayout.WEST); row.add(texts, BorderLayout.CENTER); row.add(go, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        return row;
    }

    private JPanel buildRecipesPage() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(0, 12));

        JPanel toolbar = whiteCard();
        toolbar.setLayout(new FlowLayout(FlowLayout.LEFT, 9, 9));
        searchField = new JTextField(19);
        searchField.setPreferredSize(new Dimension(230, 36));
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 12));
        searchField.setToolTipText("Nhập tên món ăn để tìm kiếm");
        categoryFilter = new JComboBox<>(withAllCategories());
        categoryFilter.setPreferredSize(new Dimension(155, 36));
        favoritesOnly = new JCheckBox("♥ Chỉ món yêu thích");
        favoritesOnly.setOpaque(false);
        favoritesOnly.setForeground(TEXT);
        JButton add = primaryButton("＋ Thêm công thức");
        add.addActionListener(e -> openRecipeDialog(null));
        toolbar.add(new JLabel("Tìm món:")); toolbar.add(searchField);
        toolbar.add(new JLabel("Danh mục:")); toolbar.add(categoryFilter);
        toolbar.add(favoritesOnly); toolbar.add(add);

        recipeTableModel = new DefaultTableModel(new Object[]{"Món ăn", "Danh mục", "Thời gian", "Độ khó", "Yêu thích"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        recipeTable = new JTable(recipeTableModel);
        styleTable(recipeTable);
        recipeTable.setRowHeight(36);
        recipeTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        recipeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelectedRecipe();
        });
        JScrollPane tableScroll = new JScrollPane(recipeTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER));
        tableScroll.getViewport().setBackground(Color.WHITE);

        JPanel listCard = whiteCard();
        listCard.setLayout(new BorderLayout(0, 8));
        listCard.add(sectionTitle("Danh sách công thức"), BorderLayout.NORTH);
        listCard.add(tableScroll, BorderLayout.CENTER);

        JPanel detail = whiteCard();
        detail.setLayout(new BorderLayout(13, 0));
        recipeImageLabel = new JLabel("ẢNH MÓN ĂN", SwingConstants.CENTER);
        recipeImageLabel.setOpaque(true);
        recipeImageLabel.setBackground(new Color(239, 244, 239));
        recipeImageLabel.setForeground(MUTED);
        recipeImageLabel.setPreferredSize(new Dimension(170, 130));
        recipeImageLabel.setBorder(new LineBorder(BORDER));

        JPanel detailText = new JPanel(new BorderLayout(0, 7));
        detailText.setOpaque(false);
        JPanel detailHeader = new JPanel(new BorderLayout());
        detailHeader.setOpaque(false);
        recipeDetailTitle = new JLabel("Chọn một món ăn để xem chi tiết");
        recipeDetailTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        recipeDetailTitle.setForeground(TEXT);
        recipeDetailMeta = new JLabel("Thông tin món ăn sẽ hiển thị tại đây");
        recipeDetailMeta.setFont(new Font("SansSerif", Font.PLAIN, 11));
        recipeDetailMeta.setForeground(MUTED);
        JPanel headText = new JPanel(); headText.setOpaque(false); headText.setLayout(new BoxLayout(headText, BoxLayout.Y_AXIS));
        headText.add(recipeDetailTitle); headText.add(Box.createVerticalStrut(5)); headText.add(recipeDetailMeta);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0)); actions.setOpaque(false);
        editButton = smallButton("Sửa"); editButton.addActionListener(e -> { if (selectedRecipe != null) openRecipeDialog(selectedRecipe); });
        deleteButton = smallButton("Xóa"); deleteButton.addActionListener(e -> deleteSelectedRecipe());
        favoriteButton = smallButton("♡ Yêu thích"); favoriteButton.addActionListener(e -> toggleFavorite());
        actions.add(favoriteButton); actions.add(editButton); actions.add(deleteButton);
        detailHeader.add(headText, BorderLayout.CENTER); detailHeader.add(actions, BorderLayout.EAST);

        JPanel detailBody = new JPanel(new GridLayout(1, 2, 12, 0)); detailBody.setOpaque(false);
        JPanel ingPanel = new JPanel(new BorderLayout(0, 4)); ingPanel.setOpaque(false);
        ingPanel.add(fieldTitle("NGUYÊN LIỆU"), BorderLayout.NORTH);
        recipeDetailIngredients = readOnlyArea(); ingPanel.add(new JScrollPane(recipeDetailIngredients), BorderLayout.CENTER);
        JPanel stepPanel = new JPanel(new BorderLayout(0, 4)); stepPanel.setOpaque(false);
        stepPanel.add(fieldTitle("CÁCH THỰC HIỆN"), BorderLayout.NORTH);
        recipeDetailSteps = readOnlyArea(); stepPanel.add(new JScrollPane(recipeDetailSteps), BorderLayout.CENTER);
        detailBody.add(ingPanel); detailBody.add(stepPanel);
        detailText.add(detailHeader, BorderLayout.NORTH); detailText.add(detailBody, BorderLayout.CENTER);
        detail.add(recipeImageLabel, BorderLayout.WEST); detail.add(detailText, BorderLayout.CENTER);
        detail.setPreferredSize(new Dimension(0, 235));

        JPanel lower = new JPanel(new BorderLayout(0, 10)); lower.setOpaque(false);
        lower.add(listCard, BorderLayout.CENTER); lower.add(detail, BorderLayout.SOUTH);
        page.add(toolbar, BorderLayout.NORTH); page.add(lower, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshRecipeTable(); }
            public void removeUpdate(DocumentEvent e) { refreshRecipeTable(); }
            public void changedUpdate(DocumentEvent e) { refreshRecipeTable(); }
        });
        categoryFilter.addActionListener(e -> refreshRecipeTable());
        favoritesOnly.addActionListener(e -> refreshRecipeTable());
        editButton.setEnabled(false); deleteButton.setEnabled(false); favoriteButton.setEnabled(false);
        return page;
    }

    private JPanel buildRandomPage() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(0, 16));
        JPanel intro = whiteCard();
        intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Để Bếp Nhà chọn món giúp bạn!");
        heading.setFont(new Font("SansSerif", Font.BOLD, 20)); heading.setForeground(TEXT);
        JLabel desc = new JLabel("Chọn danh mục hoặc để mặc định Tất cả, sau đó nhấn nút bốc thăm.");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12)); desc.setForeground(MUTED);
        intro.add(heading); intro.add(Box.createVerticalStrut(6)); intro.add(desc);

        JPanel control = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); control.setOpaque(false);
        randomCategory = new JComboBox<>(withAllCategories()); randomCategory.setPreferredSize(new Dimension(190, 38));
        JButton draw = primaryButton("✦  BỐC THĂM MÓN ĂN");
        draw.addActionListener(e -> drawRandomRecipe());
        control.add(new JLabel("Danh mục món:")); control.add(randomCategory); control.add(draw);

        randomResultPanel = whiteCard();
        randomResultPanel.setLayout(new BorderLayout());
        JLabel placeholder = new JLabel("Món ăn được chọn sẽ xuất hiện ở đây", SwingConstants.CENTER);
        placeholder.setForeground(MUTED); placeholder.setFont(new Font("SansSerif", Font.ITALIC, 14));
        randomResultPanel.add(placeholder, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout(0, 15)); top.setOpaque(false);
        top.add(intro, BorderLayout.NORTH); top.add(control, BorderLayout.SOUTH);
        page.add(top, BorderLayout.NORTH); page.add(randomResultPanel, BorderLayout.CENTER);
        return page;
    }

    private void drawRandomRecipe() {
        String category = Objects.toString(randomCategory.getSelectedItem(), "Tất cả");
        List<Recipe> candidates = new ArrayList<>();
        for (Recipe r : recipes) if (category.equals("Tất cả") || r.category.equals(category)) candidates.add(r);
        if (candidates.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa có món ăn trong danh mục này.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Recipe chosen = candidates.get(new Random().nextInt(candidates.size()));
        randomResultPanel.removeAll();
        JPanel result = new JPanel(); result.setOpaque(false); result.setBorder(new EmptyBorder(35, 35, 35, 35));
        result.setLayout(new BoxLayout(result, BoxLayout.Y_AXIS));
        JLabel ribbon = new JLabel(" ✦  MÓN ĂN HÔM NAY  ✦ "); ribbon.setForeground(GREEN); ribbon.setFont(new Font("SansSerif", Font.BOLD, 12));
        ribbon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel name = new JLabel(chosen.name); name.setForeground(GREEN_DARK); name.setFont(new Font("SansSerif", Font.BOLD, 30));
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel meta = new JLabel(chosen.category + "     •     " + chosen.minutes + " phút     •     " + chosen.difficulty);
        meta.setForeground(MUTED); meta.setFont(new Font("SansSerif", Font.PLAIN, 13)); meta.setAlignmentX(Component.CENTER_ALIGNMENT);
        JTextArea ingredients = readOnlyArea(); ingredients.setText(formatIngredients(chosen.ingredients));
        ingredients.setRows(5); ingredients.setBorder(new EmptyBorder(10, 10, 10, 10));
        JPanel ingWrap = new JPanel(new BorderLayout()); ingWrap.setOpaque(false); ingWrap.setBorder(new EmptyBorder(18, 60, 10, 60));
        ingWrap.add(fieldTitle("NGUYÊN LIỆU GỢI Ý"), BorderLayout.NORTH); ingWrap.add(new JScrollPane(ingredients), BorderLayout.CENTER);
        JButton goToBook = primaryButton("Mở công thức trong sổ tay");
        goToBook.setAlignmentX(Component.CENTER_ALIGNMENT);
        goToBook.addActionListener(e -> { showPage("recipes", "Sổ tay món ăn"); selectRecipeInTable(chosen); });
        result.add(ribbon); result.add(Box.createVerticalStrut(12)); result.add(name); result.add(Box.createVerticalStrut(8)); result.add(meta);
        randomResultPanel.setLayout(new BorderLayout());
        randomResultPanel.add(result, BorderLayout.NORTH); randomResultPanel.add(ingWrap, BorderLayout.CENTER);
        JPanel buttonArea = new JPanel(); buttonArea.setOpaque(false); buttonArea.add(goToBook);
        randomResultPanel.add(buttonArea, BorderLayout.SOUTH);
        randomResultPanel.revalidate(); randomResultPanel.repaint();
    }

    private JPanel buildShoppingPage() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(0, 12));
        JPanel choosePanel = whiteCard(); choosePanel.setLayout(new BorderLayout(0, 8));
        JLabel chooseTitle = sectionTitle("1. Chọn các món muốn nấu");
        chooseRecipeModel = new DefaultTableModel(new Object[]{"Chọn", "Món ăn", "Danh mục", "Thời gian"}, 0) {
            @Override public Class<?> getColumnClass(int columnIndex) { return columnIndex == 0 ? Boolean.class : String.class; }
            @Override public boolean isCellEditable(int row, int column) { return column == 0; }
        };
        chooseRecipeTable = new JTable(chooseRecipeModel); styleTable(chooseRecipeTable); chooseRecipeTable.setRowHeight(32);
        chooseRecipeTable.getColumnModel().getColumn(0).setMaxWidth(60);
        choosePanel.add(chooseTitle, BorderLayout.NORTH); choosePanel.add(new JScrollPane(chooseRecipeTable), BorderLayout.CENTER);
        JButton generate = primaryButton("Tổng hợp nguyên liệu  →");
        generate.addActionListener(e -> generateShoppingList());
        JPanel chooseFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT)); chooseFooter.setOpaque(false); chooseFooter.add(generate);
        choosePanel.add(chooseFooter, BorderLayout.SOUTH);

        JPanel resultPanel = whiteCard(); resultPanel.setLayout(new BorderLayout(0, 8));
        JPanel resultHeading = new JPanel(new BorderLayout()); resultHeading.setOpaque(false);
        resultHeading.add(sectionTitle("2. Danh sách nguyên liệu cần mua"), BorderLayout.WEST);
        shoppingSummary = new JLabel("Chưa tạo danh sách"); shoppingSummary.setForeground(MUTED); shoppingSummary.setFont(new Font("SansSerif", Font.PLAIN, 11));
        resultHeading.add(shoppingSummary, BorderLayout.EAST);
        shoppingTableModel = new DefaultTableModel(new Object[]{"Nguyên liệu", "Số lượng", "Đơn vị"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        shoppingTable = new JTable(shoppingTableModel); styleTable(shoppingTable); shoppingTable.setRowHeight(32);
        shoppingTable.getColumnModel().getColumn(2).setMaxWidth(110);
        resultPanel.add(resultHeading, BorderLayout.NORTH); resultPanel.add(new JScrollPane(shoppingTable), BorderLayout.CENTER);

        JButton clear = secondaryButton("Xóa danh sách");
        clear.addActionListener(e -> {
            shoppingItems.clear();
            refreshShoppingTable();
        });
        JButton export = secondaryButton("Xuất file TXT");
        export.addActionListener(e -> exportShoppingListTxt());
        JButton copy = primaryButton("Sao chép danh sách");
        copy.addActionListener(e -> copyShoppingListToClipboard());

        JPanel resultFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        resultFooter.setOpaque(false);
        resultFooter.add(clear);
        resultFooter.add(export);
        resultFooter.add(copy);
        resultPanel.add(resultFooter, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, choosePanel, resultPanel);
        split.setResizeWeight(0.48); split.setDividerSize(8); split.setBorder(null); split.setOpaque(false);
        page.add(split, BorderLayout.CENTER);
        return page;
    }

    private void refreshDashboard() {
        // Dashboard cards are intentionally simple in this first prototype.
        // Update the window title with useful live counts.
        setTitle("Sổ tay Công thức Nấu ăn  |  " + recipes.size() + " món ăn");
        if (totalRecipesValue != null) totalRecipesValue.setText(String.valueOf(recipes.size()));
        if (favoriteRecipesValue != null) favoriteRecipesValue.setText(String.valueOf(recipes.stream().filter(r -> r.favorite).count()));
    }

    private void refreshRecipeTable() {
        if (recipeTableModel == null) return;
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String category = categoryFilter == null ? "Tất cả" : Objects.toString(categoryFilter.getSelectedItem(), "Tất cả");
        boolean onlyFav = favoritesOnly != null && favoritesOnly.isSelected();
        visibleRecipes.clear(); recipeTableModel.setRowCount(0);
        for (Recipe r : recipes) {
            if (!r.name.toLowerCase(Locale.ROOT).contains(query)) continue;
            if (!category.equals("Tất cả") && !r.category.equals(category)) continue;
            if (onlyFav && !r.favorite) continue;
            visibleRecipes.add(r);
            recipeTableModel.addRow(new Object[]{r.name, r.category, r.minutes + " phút", r.difficulty, r.favorite ? "♥ Có" : "♡ Không"});
        }
        selectedRecipe = null;
        if (recipeDetailTitle != null) {
            recipeDetailTitle.setText("Chọn một món ăn để xem chi tiết");
            recipeDetailMeta.setText("Có " + visibleRecipes.size() + " công thức phù hợp");
            recipeDetailIngredients.setText(""); recipeDetailSteps.setText("");
            recipeImageLabel.setIcon(null); recipeImageLabel.setText("ẢNH MÓN ĂN");
            editButton.setEnabled(false); deleteButton.setEnabled(false); favoriteButton.setEnabled(false);
        }
    }

    private void showSelectedRecipe() {
        int row = recipeTable.getSelectedRow();
        if (row < 0 || row >= visibleRecipes.size()) return;
        selectedRecipe = visibleRecipes.get(row);
        recipeDetailTitle.setText(selectedRecipe.name);
        recipeDetailMeta.setText(selectedRecipe.category + "   •   " + selectedRecipe.minutes + " phút   •   Độ khó: " + selectedRecipe.difficulty);
        recipeDetailIngredients.setText(formatIngredients(selectedRecipe.ingredients));
        recipeDetailSteps.setText(selectedRecipe.steps);
        showRecipeImage(selectedRecipe.imagePath);
        favoriteButton.setText(selectedRecipe.favorite ? "♥ Đã thích" : "♡ Yêu thích");
        editButton.setEnabled(true); deleteButton.setEnabled(true); favoriteButton.setEnabled(true);
    }

    private void showRecipeImage(String path) {
        recipeImageLabel.setIcon(null);
        if (path != null && !path.isBlank()) {
            File file = new File(path);
            if (file.isFile()) {
                ImageIcon icon = new ImageIcon(path);
                Image scaled = icon.getImage().getScaledInstance(165, 125, Image.SCALE_SMOOTH);
                recipeImageLabel.setText(""); recipeImageLabel.setIcon(new ImageIcon(scaled)); return;
            }
            recipeImageLabel.setText("Đã lưu đường dẫn ảnh");
        } else recipeImageLabel.setText("ẢNH MÓN ĂN");
    }

    private void toggleFavorite() {
        if (selectedRecipe == null) return;
        selectedRecipe.favorite = !selectedRecipe.favorite;
        refreshRecipeTable();
    }

    private void deleteSelectedRecipe() {
        if (selectedRecipe == null) return;
        int choice = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa món \"" + selectedRecipe.name + "\"?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            recipes.remove(selectedRecipe); selectedRecipe = null; refreshRecipeTable(); refreshChooseRecipeTable(); refreshDashboard();
        }
    }

    private void selectRecipeInTable(Recipe target) {
        for (int i = 0; i < visibleRecipes.size(); i++) {
            if (visibleRecipes.get(i).id == target.id) {
                recipeTable.setRowSelectionInterval(i, i);
                recipeTable.scrollRectToVisible(recipeTable.getCellRect(i, 0, true));
                break;
            }
        }
    }

    private void openRecipeDialog(Recipe existing) {
        boolean editing = existing != null;
        JDialog dialog = new JDialog(this, editing ? "Chỉnh sửa công thức" : "Thêm công thức mới", true);
        dialog.setSize(700, 650); dialog.setLocationRelativeTo(this);
        JPanel root = new JPanel(new BorderLayout(0, 12)); root.setBorder(new EmptyBorder(18, 20, 18, 20)); root.setBackground(BG);
        JLabel title = new JLabel(editing ? "CẬP NHẬT MÓN ĂN" : "TẠO CÔNG THỨC MỚI");
        title.setFont(new Font("SansSerif", Font.BOLD, 17)); title.setForeground(GREEN_DARK);
        JPanel form = new JPanel(new GridBagLayout()); form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints(); gc.insets = new Insets(5, 5, 5, 5); gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1;
        JTextField name = new JTextField(editing ? existing.name : "", 24);
        JComboBox<String> category = new JComboBox<>(CATEGORIES); if (editing) category.setSelectedItem(existing.category);
        JTextField minutes = new JTextField(editing ? String.valueOf(existing.minutes) : "30", 8);
        JComboBox<String> difficulty = new JComboBox<>(new String[]{"Dễ", "Trung bình", "Khó"}); if (editing) difficulty.setSelectedItem(existing.difficulty);
        JTextField imagePath = new JTextField(editing ? existing.imagePath : "", 25);
        JButton browse = secondaryButton("Chọn ảnh...");
        browse.addActionListener(e -> { JFileChooser chooser = new JFileChooser(); if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) imagePath.setText(chooser.getSelectedFile().getAbsolutePath()); });
        addFormRow(form, gc, 0, "Tên món ăn *", name);
        addFormRow(form, gc, 1, "Danh mục", category);
        JPanel metaRow = new JPanel(new GridLayout(1, 2, 10, 0)); metaRow.setOpaque(false);
        JPanel timeWrap = new JPanel(new BorderLayout(5, 0)); timeWrap.setOpaque(false); timeWrap.add(minutes, BorderLayout.CENTER); timeWrap.add(new JLabel("phút"), BorderLayout.EAST);
        metaRow.add(labeled("Thời gian nấu", timeWrap)); metaRow.add(labeled("Mức độ khó", difficulty));
        addFormRow(form, gc, 2, "Thông tin", metaRow);
        JPanel imageRow = new JPanel(new BorderLayout(6, 0)); imageRow.setOpaque(false); imageRow.add(imagePath, BorderLayout.CENTER); imageRow.add(browse, BorderLayout.EAST);
        addFormRow(form, gc, 3, "Đường dẫn hình ảnh", imageRow);

        JTextArea ingredientArea = new JTextArea(7, 30); ingredientArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        ingredientArea.setText(editing ? formatIngredientInput(existing.ingredients) : "Thịt ba chỉ | 500 | g\nNước mắm | 2 | muỗng");
        JTextArea stepsArea = new JTextArea(7, 30); stepsArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        stepsArea.setText(editing ? existing.steps : "1. Sơ chế nguyên liệu.\n2. Tiến hành chế biến.\n3. Nêm nếm và trình bày món ăn.");
        JPanel textAreas = new JPanel(new GridLayout(1, 2, 10, 0)); textAreas.setOpaque(false);
        textAreas.add(labeledScroll("Nguyên liệu (Tên | Số lượng | Đơn vị)", ingredientArea));
        textAreas.add(labeledScroll("Các bước thực hiện", stepsArea));

        JPanel content = new JPanel(new BorderLayout(0, 8)); content.setOpaque(false);
        content.add(form, BorderLayout.NORTH); content.add(textAreas, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT)); buttons.setOpaque(false);
        JButton cancel = secondaryButton("Hủy"); cancel.addActionListener(e -> dialog.dispose());
        JButton save = primaryButton("Lưu công thức");
        save.addActionListener(e -> {
            String recipeName = name.getText().trim();
            if (recipeName.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Vui lòng nhập tên món ăn."); return; }
            int mins;
            try { mins = Integer.parseInt(minutes.getText().trim()); if (mins <= 0) throw new NumberFormatException(); }
            catch (NumberFormatException ex) { JOptionPane.showMessageDialog(dialog, "Thời gian nấu phải là số nguyên lớn hơn 0."); return; }
            List<Ingredient> parsed = parseIngredients(ingredientArea.getText());
            if (parsed.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Vui lòng nhập ít nhất một nguyên liệu đúng định dạng."); return; }
            if (editing) {
                existing.name = recipeName; existing.category = Objects.toString(category.getSelectedItem());
                existing.minutes = mins; existing.difficulty = Objects.toString(difficulty.getSelectedItem());
                existing.imagePath = imagePath.getText().trim(); existing.ingredients = parsed; existing.steps = stepsArea.getText().trim();
            } else {
                recipes.add(new Recipe(nextId++, recipeName, Objects.toString(category.getSelectedItem()), mins,
                        Objects.toString(difficulty.getSelectedItem()), false, imagePath.getText().trim(), parsed, stepsArea.getText().trim()));
            }
            dialog.dispose(); refreshRecipeTable(); refreshChooseRecipeTable(); refreshDashboard();
        });
        buttons.add(cancel); buttons.add(save);
        root.add(title, BorderLayout.NORTH); root.add(content, BorderLayout.CENTER); root.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(root); dialog.setVisible(true);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gc, int y, String label, JComponent component) {
        gc.gridy = y; gc.gridx = 0; gc.weightx = 0; gc.gridwidth = 1;
        JLabel l = new JLabel(label); l.setForeground(TEXT); l.setFont(new Font("SansSerif", Font.BOLD, 11));
        panel.add(l, gc);
        gc.gridx = 1; gc.weightx = 1; panel.add(component, gc);
    }

    private JPanel labeled(String label, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 4)); panel.setOpaque(false);
        JLabel l = new JLabel(label); l.setForeground(MUTED); l.setFont(new Font("SansSerif", Font.PLAIN, 10));
        panel.add(l, BorderLayout.NORTH); panel.add(component, BorderLayout.CENTER); return panel;
    }

    private JPanel labeledScroll(String label, JTextArea area) {
        JPanel p = new JPanel(new BorderLayout(0, 5)); p.setOpaque(false);
        JLabel l = new JLabel(label); l.setFont(new Font("SansSerif", Font.BOLD, 11)); l.setForeground(TEXT);
        area.setLineWrap(true); area.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(area); scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        p.add(l, BorderLayout.NORTH); p.add(scroll, BorderLayout.CENTER); return p;
    }

    private List<Ingredient> parseIngredients(String text) {
        List<Ingredient> result = new ArrayList<>();
        for (String line : text.split("\\R")) {
            if (line.isBlank()) continue;
            String[] parts = line.split("\\|", -1);
            if (parts.length < 3) continue;
            String name = parts[0].trim(), amount = parts[1].trim(), unit = parts[2].trim();
            if (!name.isEmpty() && !amount.isEmpty()) result.add(new Ingredient(name, amount, unit));
        }
        return result;
    }

    private String formatIngredientInput(List<Ingredient> list) {
        StringBuilder sb = new StringBuilder();
        for (Ingredient i : list) sb.append(i.name).append(" | ").append(i.amount).append(" | ").append(i.unit).append("\n");
        return sb.toString();
    }

    private String formatIngredients(List<Ingredient> list) {
        StringBuilder sb = new StringBuilder();
        for (Ingredient i : list) sb.append("•  ").append(i.name).append(" — ").append(i.amount).append(" ").append(i.unit).append("\n");
        return sb.toString();
    }

    private void refreshChooseRecipeTable() {
        if (chooseRecipeModel == null) return;
        chooseRecipeModel.setRowCount(0);
        for (Recipe r : recipes) chooseRecipeModel.addRow(new Object[]{false, r.name, r.category, r.minutes + " phút"});
    }

    private void generateShoppingList() {
        Map<String, ShoppingItem> grouped = new LinkedHashMap<>();
        int selectedCount = 0;
        for (int row = 0; row < chooseRecipeModel.getRowCount(); row++) {
            Boolean checked = (Boolean) chooseRecipeModel.getValueAt(row, 0);
            if (Boolean.TRUE.equals(checked)) {
                selectedCount++;
                Recipe recipe = recipes.get(row);
                for (Ingredient ingredient : recipe.ingredients) {
                    String key = normalize(ingredient.name) + "|" + normalize(ingredient.unit);
                    ShoppingItem item = grouped.get(key);
                    if (item == null) {
                        item = new ShoppingItem(ingredient.name, 0, ingredient.unit);
                        grouped.put(key, item);
                    }
                    Double numeric = parseNumber(ingredient.amount);
                    if (numeric != null) item.amount += numeric;
                    else item.nonNumericAmounts.add(ingredient.amount);
                }
            }
        }
        if (selectedCount == 0) {
            JOptionPane.showMessageDialog(this, "Bạn hãy đánh dấu ít nhất một món ăn trước khi tổng hợp.", "Chưa chọn món", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        shoppingItems.clear(); shoppingItems.addAll(grouped.values());
        refreshShoppingTable();
        shoppingSummary.setText(selectedCount + " món ăn  ·  " + shoppingItems.size() + " nguyên liệu sau khi gộp");
    }

    private Double parseNumber(String raw) {
        try { return Double.parseDouble(raw.replace(',', '.').trim()); }
        catch (Exception e) { return null; }
    }

    private String normalize(String value) {
        return Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replaceAll("\\s+", " ");
    }

    private void refreshShoppingTable() {
        if (shoppingTableModel == null) return;
        shoppingTableModel.setRowCount(0);
        for (ShoppingItem item : shoppingItems) {
            shoppingTableModel.addRow(new Object[]{item.name, formatShoppingAmount(item), item.unit});
        }
        if (shoppingSummary != null && shoppingItems.isEmpty()) {
            shoppingSummary.setText("Chưa tạo danh sách");
        }
    }

    /** Định dạng số lượng dùng chung cho bảng, clipboard và file TXT. */
    private String formatShoppingAmount(ShoppingItem item) {
        DecimalFormat df = new DecimalFormat("0.##");
        if (item.nonNumericAmounts.isEmpty()) return df.format(item.amount);
        if (item.amount == 0) return String.join(" + ", item.nonNumericAmounts);
        return df.format(item.amount) + " + " + String.join(" + ", item.nonNumericAmounts);
    }

    /** Tạo nội dung dạng checklist để người dùng gửi sang điện thoại. */
    private String buildShoppingListText() {
        StringBuilder text = new StringBuilder();
        text.append("DANH SÁCH ĐI CHỢ\n");
        text.append("==============================\n");
        for (ShoppingItem item : shoppingItems) {
            text.append("[ ] ")
                    .append(item.name)
                    .append(" - ")
                    .append(formatShoppingAmount(item))
                    .append(" ")
                    .append(item.unit)
                    .append("\n");
        }
        text.append("\nTạo từ Sổ tay Công thức Nấu ăn");
        return text.toString();
    }

    /** Sao chép checklist vào clipboard của máy tính bằng Java AWT thuần. */
    private void copyShoppingListToClipboard() {
        if (shoppingItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Bạn hãy tổng hợp nguyên liệu trước khi sao chép.",
                    "Danh sách đang trống", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            StringSelection selection = new StringSelection(buildShoppingListText());
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
            JOptionPane.showMessageDialog(this,
                    "Đã sao chép danh sách đi chợ. Bạn có thể dán (Ctrl+V) vào Zalo hoặc Messenger trên máy tính.",
                    "Sao chép thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalStateException | HeadlessException ex) {
            JOptionPane.showMessageDialog(this,
                    "Không thể truy cập bộ nhớ tạm của hệ thống. Vui lòng thử lại.",
                    "Không thể sao chép", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Xuất checklist UTF-8 để giữ nguyên tiếng Việt trong file TXT. */
    private void exportShoppingListTxt() {
        if (shoppingItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Bạn hãy tổng hợp nguyên liệu trước khi xuất file.",
                    "Danh sách đang trống", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Xuất danh sách đi chợ");
        chooser.setSelectedFile(new File("DanhSachDiCho.txt"));
        chooser.setFileFilter(new FileNameExtensionFilter("Tệp văn bản (*.txt)", "txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File outputFile = chooser.getSelectedFile();
        if (!outputFile.getName().toLowerCase(Locale.ROOT).endsWith(".txt")) {
            outputFile = new File(outputFile.getParentFile(), outputFile.getName() + ".txt");
        }
        if (outputFile.exists()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Tệp đã tồn tại. Bạn có muốn ghi đè không?", "Xác nhận ghi đè",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) return;
        }
        try {
            Files.writeString(outputFile.toPath(), buildShoppingListText(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this,
                    "Đã xuất danh sách thành công:\n" + outputFile.getAbsolutePath(),
                    "Xuất file thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Không thể lưu file. Vui lòng kiểm tra quyền ghi của thư mục đã chọn.\nChi tiết: " + ex.getMessage(),
                    "Lỗi xuất file", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String[] withAllCategories() {
        String[] items = new String[CATEGORIES.length + 1]; items[0] = "Tất cả";
        System.arraycopy(CATEGORIES, 0, items, 1, CATEGORIES.length); return items;
    }

    private JPanel pagePanel() {
        JPanel p = new JPanel(); p.setBackground(BG); p.setBorder(new EmptyBorder(22, 26, 24, 26)); return p;
    }

    private JPanel whiteCard() {
        JPanel p = new JPanel(); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER), new EmptyBorder(15, 16, 15, 16)));
        return p;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text); l.setForeground(TEXT); l.setFont(new Font("SansSerif", Font.BOLD, 14)); return l;
    }

    private JLabel fieldTitle(String text) {
        JLabel l = new JLabel(text); l.setForeground(GREEN); l.setFont(new Font("SansSerif", Font.BOLD, 10)); return l;
    }

    private JTextArea readOnlyArea() {
        JTextArea a = new JTextArea(); a.setEditable(false); a.setLineWrap(true); a.setWrapStyleWord(true);
        a.setFont(new Font("SansSerif", Font.PLAIN, 11)); a.setForeground(TEXT); a.setBackground(new Color(250, 252, 250));
        a.setBorder(new EmptyBorder(8, 8, 8, 8)); return a;
    }

    /**
     * Thiết lập màu nút thống nhất, không phụ thuộc quá nhiều vào giao diện mặc định của Windows.
     * Nút chính dùng chữ trắng trên nền xanh đậm; nút phụ dùng chữ xanh đậm trên nền xanh nhạt.
     */
    private void configureButton(JButton button, Color background, Color foreground,
                                 Color hoverBackground, Insets padding) {
        button.setForeground(foreground);
        button.setBackground(background);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(false);
        button.setBorder(new EmptyBorder(padding.top, padding.left, padding.bottom, padding.right));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) button.setBackground(hoverBackground);
            }
            @Override public void mouseExited(MouseEvent e) {
                if (button.isEnabled()) button.setBackground(background);
            }
        });
        button.addPropertyChangeListener("enabled", e -> {
            if (button.isEnabled()) {
                button.setBackground(background);
                button.setForeground(foreground);
            } else {
                button.setBackground(DISABLED_BG);
                button.setForeground(DISABLED_TEXT);
            }
        });
        if (!button.isEnabled()) {
            button.setBackground(DISABLED_BG);
            button.setForeground(DISABLED_TEXT);
        }
    }

    private JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        configureButton(b, GREEN, Color.WHITE, GREEN_HOVER, new Insets(10, 15, 10, 15));
        return b;
    }

    private JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        configureButton(b, GREEN_LIGHT, BUTTON_TEXT_DARK, GREEN_LIGHT_HOVER, new Insets(8, 12, 8, 12));
        return b;
    }

    private JButton smallButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 10));
        configureButton(b, GREEN_LIGHT, BUTTON_TEXT_DARK, GREEN_LIGHT_HOVER, new Insets(6, 9, 6, 9));
        return b;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 12)); table.setForeground(TEXT);
        table.setBackground(Color.WHITE); table.setGridColor(new Color(238, 242, 238));
        table.setSelectionBackground(GREEN_LIGHT); table.setSelectionForeground(GREEN_DARK);
        table.setFillsViewportHeight(true); table.setShowVerticalLines(false); table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setForeground(GREEN_DARK); table.getTableHeader().setBackground(new Color(242, 247, 243));
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
    }

    private static class Recipe {
        int id; String name; String category; int minutes; String difficulty; boolean favorite;
        String imagePath; List<Ingredient> ingredients; String steps;
        Recipe(int id, String name, String category, int minutes, String difficulty, boolean favorite,
               String imagePath, List<Ingredient> ingredients, String steps) {
            this.id = id; this.name = name; this.category = category; this.minutes = minutes;
            this.difficulty = difficulty; this.favorite = favorite; this.imagePath = imagePath;
            this.ingredients = ingredients; this.steps = steps;
        }
    }

    private static class Ingredient {
        String name; String amount; String unit;
        Ingredient(String name, String amount, String unit) { this.name = name; this.amount = amount; this.unit = unit; }
    }

    private static class ShoppingItem {
        String name; double amount; String unit; List<String> nonNumericAmounts = new ArrayList<>();
        ShoppingItem(String name, double amount, String unit) { this.name = name; this.amount = amount; this.unit = unit; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Dùng Look & Feel cross-platform để Swing hiển thị màu nút nhất quán trên các máy.
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                UIManager.put("Button.disabledText", DISABLED_TEXT);
            } catch (Exception ignored) { }
            new App().setVisible(true);
        });
    }
}
