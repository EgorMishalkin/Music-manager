package project;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Database {
    private static final Logger log = LogManager.getLogger(Database.class);

    private static final String URL = "jdbc:mysql://localhost:3306/music_manager?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "443081443081";

    // ===========================
    // Получить все группы с участниками, альбомами, песнями и гастролями
    // ===========================
    public static List<Group> getGroups() {
        List<Group> groups = new ArrayList<>();
        log.info("Начата загрузка групп из базы данных");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

                String groupQuery = "SELECT * FROM music_groups";
                try (PreparedStatement ps = conn.prepareStatement(groupQuery);
                     ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        int groupId = rs.getInt("id");
                        String name = rs.getString("name");
                        int year = rs.getInt("founded_year");

                        Group group = new Group(name, year);
                        group.setId(groupId);

                        // --- участники ---
                        String membersQuery = "SELECT * FROM members WHERE group_id=?";
                        try (PreparedStatement psM = conn.prepareStatement(membersQuery)) {
                            psM.setInt(1, groupId);
                            try (ResultSet rsM = psM.executeQuery()) {
                                while (rsM.next()) {
                                    String memberName = rsM.getString("name");
                                    group.addMember(memberName);
                                }
                            }
                        }

                        // --- альбомы и песни ---
                        String albumsQuery = "SELECT * FROM albums WHERE group_id=?";
                        try (PreparedStatement psA = conn.prepareStatement(albumsQuery)) {
                            psA.setInt(1, groupId);
                            try (ResultSet rsA = psA.executeQuery()) {
                                while (rsA.next()) {
                                    int albumId = rsA.getInt("id");
                                    String albumTitle = rsA.getString("title");
                                    int releaseYear = rsA.getInt("release_year");

                                    Album album = new Album(albumTitle, releaseYear);
                                    album.setId(albumId);

                                    // --- песни альбома ---
                                    String songsQuery = "SELECT * FROM songs WHERE album_id=?";
                                    try (PreparedStatement psS = conn.prepareStatement(songsQuery)) {
                                        psS.setInt(1, albumId);
                                        try (ResultSet rsS = psS.executeQuery()) {
                                            while (rsS.next()) {
                                                int songId = rsS.getInt("id");
                                                String title = rsS.getString("title");
                                                int chart = rsS.getInt("chart_position");

                                                Song song = new Song(title, chart);
                                                song.setId(songId);
                                                song.setAlbum(album);
                                                album.addSong(song);
                                            }
                                        }
                                    }

                                    group.getRepertoire().addAll(album.getSongs());
                                }
                            }
                        }

                        // --- гастроли ---
                        String toursQuery = "SELECT * FROM tours WHERE group_id=?";
                        try (PreparedStatement psT = conn.prepareStatement(toursQuery)) {
                            psT.setInt(1, groupId);
                            try (ResultSet rsT = psT.executeQuery()) {
                                while (rsT.next()) {
                                    String city = rsT.getString("city");
                                    String date = rsT.getString("date");
                                    String comment = rsT.getString("comment");
                                    Tour tour = new Tour(city, date);
                                    tour.setComment(comment);
                                    group.addTour(tour);
                                }
                            }
                        }

                        groups.add(group);
                    }
                }

                log.info("Загрузка групп завершена");
            }
        } catch (Exception e) {
            log.error("Ошибка при загрузке групп из базы данных", e);
        }

        return groups;
    }

    // ===========================
    // Добавить новую группу с альбомами, песнями, участниками и гастролями
    // ===========================
    public static void addGroup(Group group, List<Album> albums) {
        log.info("Добавление группы: " + group.getName());
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

            // --- группа ---
            String insertGroup = "INSERT INTO music_groups(name, founded_year) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertGroup, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, group.getName());
                ps.setInt(2, group.getFoundedYear());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int groupId = keys.getInt(1);
                        group.setId(groupId);

                        // --- участники ---
                        String insertMember = "INSERT INTO members(group_id, name) VALUES (?, ?)";
                        try (PreparedStatement psM = conn.prepareStatement(insertMember)) {
                            for (String member : group.getMembers()) {
                                psM.setInt(1, groupId);
                                psM.setString(2, member);
                                psM.addBatch();
                            }
                            psM.executeBatch();
                        }

                        // --- альбомы и песни ---
                        String insertAlbum = "INSERT INTO albums(group_id, title, release_year) VALUES (?, ?, ?)";
                        String insertSong = "INSERT INTO songs(album_id, title, chart_position) VALUES (?, ?, ?)";

                        try (PreparedStatement psA = conn.prepareStatement(insertAlbum, Statement.RETURN_GENERATED_KEYS);
                             PreparedStatement psS = conn.prepareStatement(insertSong)) {

                            for (Album album : albums) {
                                psA.setInt(1, groupId);
                                psA.setString(2, album.getTitle());
                                psA.setInt(3, album.getReleaseYear());
                                psA.executeUpdate();

                                try (ResultSet keysA = psA.getGeneratedKeys()) {
                                    if (keysA.next()) {
                                        int albumId = keysA.getInt(1);
                                        album.setId(albumId);

                                        for (Song song : album.getSongs()) {
                                            psS.setInt(1, albumId);
                                            psS.setString(2, song.getTitle());
                                            psS.setInt(3, song.getChartPosition());
                                            psS.addBatch();
                                        }
                                        psS.executeBatch();
                                    }
                                }
                            }
                        }

                        // --- гастроли ---
                        String insertTour = "INSERT INTO tours(group_id, city, date, comment) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement psT = conn.prepareStatement(insertTour)) {
                            for (Tour tour : group.getTours()) {
                                psT.setInt(1, groupId);
                                psT.setString(2, tour.getCity());
                                psT.setString(3, tour.getDate());
                                psT.setString(4, tour.getComment() != null ? tour.getComment() : "");
                                psT.addBatch();
                            }
                            psT.executeBatch();
                        }
                    }
                }
            }

            log.info("Группа успешно добавлена: " + group.getName());
        } catch (Exception e) {
            log.error("Ошибка при добавлении группы", e);
        }
    }

    // ===========================
    // Удалить группу
    // ===========================
    public static void deleteGroup(Group group) {
        log.info("Удаление группы: " + group.getName());
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String delete = "DELETE FROM music_groups WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(delete)) {
                ps.setInt(1, group.getId());
                ps.executeUpdate();
            }
            log.info("Группа удалена: " + group.getName());
        } catch (Exception e) {
            log.error("Ошибка при удалении группы", e);
        }
    }

    // ===========================
    // Обновить группу (только базовые данные)
    // ===========================
    public static void updateGroup(Group group) {
        log.info("Обновление группы: " + group.getName());
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String update = "UPDATE music_groups SET name=?, founded_year=? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(update)) {
                ps.setString(1, group.getName());
                ps.setInt(2, group.getFoundedYear());
                ps.setInt(3, group.getId());
                ps.executeUpdate();
            }
            log.info("Группа обновлена: " + group.getName());
        } catch (Exception e) {
            log.error("Ошибка при обновлении группы", e);
        }
    }
}
