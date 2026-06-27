package com.spotifyclone.controller;

import com.spotifyclone.dao.SongDAO;
import com.spotifyclone.model.Song;
import com.spotifyclone.model.User;
import com.spotifyclone.service.AuthService;
import com.spotifyclone.service.MusicPlayerService;
import com.spotifyclone.service.PremiumService;
import com.spotifyclone.util.PlayerContext;
import com.spotifyclone.util.SessionManager;
import com.spotifyclone.util.ViewManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.util.List;

public class MainController {

    @FXML private Label usernameLabel;
    @FXML private Label planLabel;
    @FXML private Button premiumButton;
    @FXML private Label sectionTitleLabel;
    @FXML private Label skipInfoLabel;
    @FXML private ListView<Song> songListView;

    @FXML private ProgressBar trackProgressBar;
    @FXML private ImageView currentCoverImage;
    @FXML private Label currentTitleLabel;
    @FXML private Label currentArtistLabel;
    @FXML private ToggleButton likeButton;
    @FXML private Button prevButton;
    @FXML private Button playPauseButton;
    @FXML private Button nextButton;
    @FXML private Label currentTimeLabel;
    @FXML private Label totalTimeLabel;
    @FXML private javafx.scene.control.Slider volumeSlider;

    private final SongDAO songDAO = new SongDAO();
    private final AuthService authService = new AuthService();
    private final MusicPlayerService playerService = PlayerContext.getMusicPlayerService();
    private final PremiumService premiumService = PlayerContext.getPremiumService();

    private List<Song> allSongs;
    private List<Song> likedSongs;
    private boolean showingLiked = false;

    @FXML
    public void initialize() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            // დაცვა იმ შემთხვევისთვის, თუ ვინმე main ეკრანზე მოხვდა სესიის გარეშე
            ViewManager.switchTo("login.fxml", "Spotify Clone — შესვლა", 1000, 650);
            return;
        }

        usernameLabel.setText(user.getUsername());
        refreshPlanLabel(user);

        songListView.setCellFactory(lv -> new SongRowCell(this::playSong, this::handleLikeToggleFromList));

        loadAllSongs();
        showAllSongs();

        bindPlayerControls();
        updateSkipInfo();

        // თუ აპლიკაცია უკვე უკრავდა სიმღერას (sidebar-დან ისევ main-ზე დაბრუნებისას), UI-ს განვაახლოთ
        Song current = playerService.getCurrentSong();
        if (current != null) {
            updateNowPlayingUI(current);
            likeButton.setSelected(current.isLiked());
        }
    }

    // ---------- სიის ჩატვირთვა ----------

    private void loadAllSongs() {
        User user = SessionManager.getCurrentUser();
        allSongs = songDAO.findAll(user.getId());
    }

    @FXML
    private void showAllSongs() {
        showingLiked = false;
        sectionTitleLabel.setText("ყველა სიმღერა");
        loadAllSongs();
        songListView.getItems().setAll(allSongs);
    }

    @FXML
    private void showLikedSongs() {
        showingLiked = true;
        sectionTitleLabel.setText("მოწონებული სიმღერები");
        User user = SessionManager.getCurrentUser();
        likedSongs = songDAO.findLikedByUser(user.getId());
        songListView.getItems().setAll(likedSongs);
    }

    // ---------- დაკვრის ლოგიკა ----------

    private void playSong(Song song) {
        List<Song> currentList = songListView.getItems();
        int index = currentList.indexOf(song);
        if (index < 0) return;

        playerService.setQueue(currentList, index);
        likeButton.setSelected(song.isLiked());
    }

    private void bindPlayerControls() {
        playerService.setOnSongChanged(song -> Platform.runLater(() -> {
            updateNowPlayingUI(song);
            likeButton.setSelected(song.isLiked());
        }));

        playerService.setOnQueueEnded(() -> Platform.runLater(() ->
                playPauseButton.setText("▶")));

        playerService.playingProperty().addListener((obs, oldVal, newVal) ->
                Platform.runLater(() -> playPauseButton.setText(newVal ? "⏸" : "▶")));

        playerService.progressProperty().addListener((obs, oldVal, newVal) ->
                Platform.runLater(() -> trackProgressBar.setProgress(newVal.doubleValue())));

        playerService.currentTimeProperty().addListener((obs, oldVal, newVal) ->
                Platform.runLater(() -> currentTimeLabel.setText(formatDuration(newVal))));

        playerService.totalDurationProperty().addListener((obs, oldVal, newVal) ->
                Platform.runLater(() -> totalTimeLabel.setText(formatDuration(newVal))));

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                playerService.setVolume(newVal.doubleValue()));
        playerService.setVolume(volumeSlider.getValue());

        // progress bar-ზე დაწკაპუნებით ტრეკის შესაბამის წერტილზე გადახტომა (seek)
        trackProgressBar.setOnMouseClicked(e -> {
            if (playerService.getCurrentSong() == null) return;
            double fraction = e.getX() / trackProgressBar.getWidth();
            fraction = Math.max(0, Math.min(1, fraction));
            playerService.seekTo(fraction);
        });
    }

    private void updateNowPlayingUI(Song song) {
        currentTitleLabel.setText(song.getTitle());
        currentArtistLabel.setText(song.getArtist());
        try {
            currentCoverImage.setImage(new Image(song.getCoverImageUrl(), 52, 52, true, true, true));
        } catch (Exception ignored) {
        }
        updateSkipInfo();
    }

    @FXML
    private void handlePlayPause() {
        if (playerService.getCurrentSong() == null) {
            // არაფერი არ უკრავს — დავუკრათ პირველი ხელმისაწვდომი სიმღერა სიიდან
            if (!songListView.getItems().isEmpty()) {
                playSong(songListView.getItems().get(0));
            }
            return;
        }
        playerService.togglePlayPause();
    }

    @FXML
    private void handleNext() {
        User user = SessionManager.getCurrentUser();

        if (!playerService.hasNext()) {
            return; // ბოლო ტრეკია queue-ში
        }

        if (!premiumService.canSkip(user)) {
            long minutesLeft = premiumService.minutesUntilNextSkip(user);
            showSkipLimitAlert(minutesLeft);
            return;
        }

        premiumService.recordSkip(user);
        playerService.next();
        updateSkipInfo();
    }

    @FXML
    private void handlePrevious() {
        // წინ დაბრუნება არ ითვლება "skip"-ად ამ ლოგიკაში — შეზღუდვა მხოლოდ წინსვლაზეა
        playerService.previous();
    }

    private void showSkipLimitAlert(long minutesLeft) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Skip ლიმიტი ამოიწურა");
        alert.setHeaderText("უფასო პაკეტში დასაშვებია მაქს. " + PremiumService.FREE_SKIP_LIMIT_PER_HOUR + " skip 1 საათში");
        alert.setContentText("შემდეგი skip ხელმისაწვდომი იქნება დაახლოებით " + minutesLeft +
                " წუთში, ან გადადით Premium-ზე შეუზღუდავი skip-ისთვის.");
        alert.showAndWait();
    }

    private void updateSkipInfo() {
        User user = SessionManager.getCurrentUser();
        if (user == null) return;

        if (user.isPremium()) {
            skipInfoLabel.setText("⭐ Premium — შეუზღუდავი skip");
        } else {
            int remaining = premiumService.remainingFreeSkips(user);
            skipInfoLabel.setText("დარჩენილი skip ამ საათში: " + remaining + " / " + PremiumService.FREE_SKIP_LIMIT_PER_HOUR);
        }
    }

    // ---------- Like ----------

    @FXML
    private void handleLikeToggle() {
        Song current = playerService.getCurrentSong();
        if (current == null) return;

        boolean newLiked = likeButton.isSelected();
        current.setLiked(newLiked);
        persistLike(current, newLiked);
        refreshVisibleListLikeState(current);
    }

    private void handleLikeToggleFromList(Song song, boolean liked) {
        persistLike(song, liked);

        // თუ ეს არის მიმდინარე დაკვრადი სიმღერა, player bar-ის ღილაკიც განვაახლოთ
        Song current = playerService.getCurrentSong();
        if (current != null && current.equals(song)) {
            likeButton.setSelected(liked);
        }

        if (showingLiked && !liked) {
            // თუ "მოწონებული" სიაში ვართ და ლაიქი მოიხსნა, სიიდანაც წავშალოთ
            songListView.getItems().remove(song);
        }
    }

    private void persistLike(Song song, boolean liked) {
        User user = SessionManager.getCurrentUser();
        if (liked) {
            songDAO.like(user.getId(), song.getId());
        } else {
            songDAO.unlike(user.getId(), song.getId());
        }
    }

    private void refreshVisibleListLikeState(Song updatedSong) {
        for (Song s : songListView.getItems()) {
            if (s.equals(updatedSong)) {
                s.setLiked(updatedSong.isLiked());
            }
        }
        songListView.refresh();
    }

    // ---------- Premium / Logout ----------

    @FXML
    private void openPremiumScreen() {
        ViewManager.switchTo("premium.fxml", "Spotify Clone — Premium", 1000, 650);
    }

    @FXML
    private void handleLogout() {
        playerService.stop();
        authService.logout();
        ViewManager.switchTo("login.fxml", "Spotify Clone — შესვლა", 1000, 650);
    }

    private void refreshPlanLabel(User user) {
        planLabel.setText(user.isPremium() ? "⭐ Premium წევრი" : "უფასო პაკეტი");
        premiumButton.setVisible(!user.isPremium());
        premiumButton.setManaged(!user.isPremium());
    }

    private String formatDuration(Duration duration) {
        if (duration == null || duration.isUnknown()) {
            return "0:00";
        }
        int totalSeconds = (int) duration.toSeconds();
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}
