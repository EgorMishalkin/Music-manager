package project;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class App {

    private static final Logger log = LogManager.getLogger(App.class);

    private JFrame frame;
    private JPanel mainPanel;
    private CardLayout cardLayout;

    private static final String MAIN_MENU = "mainMenu";
    private static final String GROUPS = "groups";
    private static final String GROUP_INFO = "groupInfo";

    private DefaultListModel<Group> groupListModel;
    private JList<Group> groupList;
    private JTextArea groupInfoArea;

    public App() {
        frame = new JFrame("Менеджер музыкальных групп");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(Styles.BACKGROUND_COLOR);

        mainPanel.add(createMainMenu(), MAIN_MENU);
        mainPanel.add(createGroupsPanel(), GROUPS);
        mainPanel.add(createGroupInfoPanel(), GROUP_INFO);

        frame.add(mainPanel);
        frame.setVisible(true);

        log.info("Приложение запущено");
    }

    // ===========================
    // Основное меню
    // ===========================
    private JPanel createMainMenu() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Styles.BACKGROUND_COLOR);

        JLabel title = new JLabel("Менеджер музыкальных групп", SwingConstants.CENTER);
        title.setFont(Styles.TITLE_FONT);
        JPanel topBar = new JPanel();
        topBar.setBackground(Styles.SECONDARY_COLOR);
        topBar.add(title);
        panel.add(topBar, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 15, 15));
        grid.setBackground(Styles.BACKGROUND_COLOR);
        grid.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        grid.add(createMenuCard("Группы", "🎵", e -> {
            log.info("Открыто окно списка групп");
            refreshGroups();
            cardLayout.show(mainPanel, GROUPS);
        }));

        grid.add(createMenuCard("Гастроли", "🎤", e -> {
            log.info("Окно гастролей пока не реализовано");
            JOptionPane.showMessageDialog(frame, "Окно гастролей пока не реализовано");
        }));

        grid.add(createMenuCard("Хит-парад", "⭐", e -> {
            log.info("Окно хит-парада пока не реализовано");
            JOptionPane.showMessageDialog(frame, "Окно хит-парада пока не реализовано");
        }));

        grid.add(createMenuCard("Отчет", "📑", e -> {
            log.info("Начата генерация отчета");
            generateReport();
        }));

        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    // ===========================
    // Панель со списком групп
    // ===========================
    private JPanel createGroupsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Styles.BACKGROUND_COLOR);

        groupListModel = new DefaultListModel<>();
        groupList = new JList<>(groupListModel);
        groupList.setFont(Styles.TEXT_FONT);
        JScrollPane scroll = new JScrollPane(groupList);

        JLabel title = new JLabel("Список групп:", SwingConstants.CENTER);
        title.setFont(Styles.TITLE_FONT);
        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        groupList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && groupList.getSelectedValue() != null) {
                    showGroupInfo(groupList.getSelectedValue());
                    cardLayout.show(mainPanel, GROUP_INFO);
                }
            }
        });

        panel.add(createGroupsBottomPanel(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createGroupsBottomPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 6, 10, 10));
        panel.setBackground(Styles.BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addBtn = createButton("Добавить группу", e -> addGroup());
        JButton editBtn = createButton("Редактировать группу", e -> editGroup());
        JButton deleteBtn = createButton("Удалить группу", e -> deleteGroup());
        JButton loadBtn = createButton("Загрузить из XML", e -> xmlLoad());
        JButton saveBtn = createButton("Сохранить в XML", e -> xmlSave());
        JButton backBtn = createButton("← Назад", e -> cardLayout.show(mainPanel, MAIN_MENU));

        panel.add(addBtn);
        panel.add(editBtn);
        panel.add(deleteBtn);
        panel.add(loadBtn);
        panel.add(saveBtn);
        panel.add(backBtn);

        return panel;
    }

    // ===========================
    // Панель информации о группе
    // ===========================
    private JPanel createGroupInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Styles.BACKGROUND_COLOR);

        groupInfoArea = new JTextArea();
        groupInfoArea.setEditable(false);
        groupInfoArea.setFont(Styles.TEXT_FONT);
        groupInfoArea.setLineWrap(true);
        groupInfoArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(groupInfoArea);
        panel.add(scroll, BorderLayout.CENTER);

        JButton back = createButton("← Назад", e -> cardLayout.show(mainPanel, GROUPS));
        panel.add(back, BorderLayout.SOUTH);

        return panel;
    }

    private JButton createButton(String text, java.awt.event.ActionListener listener) {
        JButton btn = Styles.styledButton(text);
        Styles.addHoverEffect(btn);
        btn.addActionListener(listener);
        return btn;
    }

    private JPanel createMenuCard(String title, String icon, java.awt.event.ActionListener listener) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Styles.BORDER_COLOR, 1));
        card.setBackground(Styles.BACKGROUND_COLOR);

        JButton btn = new JButton(icon);
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        btn.setBackground(Styles.PRIMARY_COLOR);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.addActionListener(listener);
        Styles.addHoverEffect(btn);

        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setFont(Styles.TEXT_FONT);

        card.add(btn, BorderLayout.CENTER);
        card.add(label, BorderLayout.SOUTH);
        return card;
    }

    // ===========================
    // Добавление новой группы
    // ===========================
    private void addGroup() {
        try {
            Group group = inputGroupData(null);
            if (group != null) {
                Database.addGroup(group, group.getAlbums());
                refreshGroups();
                log.info("Группа добавлена: " + group.getName());
            }
        } catch (BlankFieldError e) {
            showError(e.getMessage());
        }
    }

    // ===========================
    // Редактирование группы
    // ===========================
    private void editGroup() {
        Group selected = groupList.getSelectedValue();
        if (selected == null) {
            showError("Выберите группу для редактирования!");
            return;
        }
        try {
            Group updated = inputGroupData(selected);
            if (updated != null) {
                Database.updateGroup(updated);
                refreshGroups();
                log.info("Группа отредактирована: " + updated.getName());
            }
        } catch (BlankFieldError e) {
            showError(e.getMessage());
        }
    }

    // ===========================
    // Удаление группы
    // ===========================
    private void deleteGroup() {
        Group selected = groupList.getSelectedValue();
        if (selected == null) {
            showError("Выберите группу для удаления!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(frame,
                "Вы действительно хотите удалить группу \"" + selected.getName() + "\"?",
                "Подтвердите удаление",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Database.deleteGroup(selected);
            refreshGroups();
            log.info("Группа удалена: " + selected.getName());
        }
    }

    // ===========================
    // Ввод данных группы (добавление/редактирование)
    // ===========================
    private Group inputGroupData(Group group) throws BlankFieldError {
        boolean isNew = group == null;
        if (isNew) group = new Group();

        String name = JOptionPane.showInputDialog(frame,
                "Название группы:", group.getName() == null ? "" : group.getName());
        Validator.checkNotEmpty(name, "Название группы");
        group.setName(name);

        int currentYear = Year.now().getValue();
        String yearStr = JOptionPane.showInputDialog(frame,
                "Год основания (1800-" + currentYear + "):",
                group.getFoundedYear() == null ? "" : group.getFoundedYear().toString());
        Validator.checkIsNumber(yearStr, "Год основания");
        int year = Integer.parseInt(yearStr);
        if (year < 1800 || year > currentYear) throw new BlankFieldError("Год основания вне реалистичного диапазона");
        group.setFoundedYear(year);

        // Участники
        List<String> members = new ArrayList<>();
        while (true) {
            String member = JOptionPane.showInputDialog(frame,
                    "Введите имя участника (или пусто для завершения):");
            if (member == null || member.trim().isEmpty()) break;
            members.add(member.trim());
        }
        if (!members.isEmpty()) {
            group.getMembers().clear();
            group.getMembers().addAll(members);
        }

        // Альбомы и песни
        List<Album> albums = new ArrayList<>();
        while (true) {
            String albumTitle = JOptionPane.showInputDialog(frame,
                    "Введите название альбома (или пусто для завершения):");
            if (albumTitle == null || albumTitle.trim().isEmpty()) break;

            String albumYearStr = JOptionPane.showInputDialog(frame,
                    "Год выпуска альбома (1900-" + currentYear + "):");
            Validator.checkIsNumber(albumYearStr, "Год выпуска альбома");
            int albumYear = Integer.parseInt(albumYearStr);
            if (albumYear < 1900 || albumYear > currentYear) throw new BlankFieldError("Год выпуска альбома вне диапазона");
            Album album = new Album(albumTitle, albumYear);

            // Песни
            while (true) {
                String songTitle = JOptionPane.showInputDialog(frame,
                        "Введите название песни (или пусто для завершения):");
                if (songTitle == null || songTitle.trim().isEmpty()) break;

                String chartStr = JOptionPane.showInputDialog(frame,
                        "Позиция в хит-параде (>=1):");
                Validator.checkIsNumber(chartStr, "Позиция песни");
                int chart = Integer.parseInt(chartStr);
                if (chart < 1) throw new BlankFieldError("Позиция песни должна быть >= 1");

                Song song = new Song(songTitle, chart);
                song.setAlbum(album);
                album.addSong(song);
            }

            albums.add(album);
        }

        if (!albums.isEmpty()) {
            group.getAlbums().clear();
            group.getAlbums().addAll(albums);
            // добавляем песни в общий репертуар группы
            group.getRepertoire().clear();
            for (Album a : albums) group.getRepertoire().addAll(a.getSongs());
        }

        return group;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
        log.warn("Ошибка: " + message);
    }

    private void refreshGroups() {
        groupListModel.clear();
        List<Group> groups = Database.getGroups();
        for (Group g : groups) groupListModel.addElement(g);
    }

    private void showGroupInfo(Group group) {
        StringBuilder sb = new StringBuilder();
        sb.append("Название: ").append(group.getName()).append("\n");
        sb.append("Год основания: ").append(group.getFoundedYear()).append("\n\n");

        sb.append("Участники:\n");
        for (String m : group.getMembers()) sb.append(" - ").append(m).append("\n");

        sb.append("\nАльбомы и песни:\n");
        for (Album a : group.getAlbums()) {
            sb.append("• ").append(a.getTitle()).append(" (").append(a.getReleaseYear()).append(")\n");
            for (Song s : a.getSongs()) sb.append("    - ").append(s.getTitle())
                    .append(" (место в чарте: ").append(s.getChartPosition()).append(")\n");
        }

        sb.append("\nГастроли:\n");
        for (Tour t : group.getTours()) sb.append(" - ").append(t.getCity())
                .append(" (").append(t.getDate()).append(")")
                .append(t.getComment() != null ? " — " + t.getComment() : "").append("\n");

        groupInfoArea.setText(sb.toString());
    }

    private void xmlSave() {
        // оставляем старую логику XML
    }

    private void xmlLoad() {
        // оставляем старую логику XML
    }

    private File getDownloadsFolder() {
        String userHome = System.getProperty("user.home");
        File downloads = new File(userHome, "Downloads");
        if (!downloads.exists()) downloads = new File(userHome);
        return downloads;
    }

    private void generateReport() {
        // оставляем старую логику PDF
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::new);
    }
}
