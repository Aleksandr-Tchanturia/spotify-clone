package com.spotifyclone.service;

import com.spotifyclone.model.Song;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.util.List;
import java.util.function.Consumer;

/**
 * ახვევს JavaFX-ის Media/MediaPlayer კლასებს და უზრუნველყოფს
 * play / pause / resume / next / previous ფუნქციონალს, ასევე
 * მიმდინარე სიმღერისა და progress-ის observable თვისებებს UI-სთვის.
 *
 * MediaPlayer-ს შეუძლია პირდაპირ http(s) URL-ის stream-ად დაკვრა,
 * ამიტომ აქ mp3 ფაილები არსად არ ინახება ლოკალურად — ისინი მოდის
 * პირდაპირ ინტერნეტიდან (იხ. Song.getStreamUrl()).
 */
public class MusicPlayerService {

    private MediaPlayer mediaPlayer;
    private List<Song> queue;
    private int currentIndex = -1;

    private final ObjectProperty<Song> currentSong = new SimpleObjectProperty<>();
    private final SimpleDoubleProperty progress = new SimpleDoubleProperty(0); // 0.0 - 1.0
    private final SimpleObjectProperty<Duration> currentTime = new SimpleObjectProperty<>(Duration.ZERO);
    private final SimpleObjectProperty<Duration> totalDuration = new SimpleObjectProperty<>(Duration.ZERO);
    private final javafx.beans.property.SimpleBooleanProperty playing = new javafx.beans.property.SimpleBooleanProperty(false);

    private Consumer<Song> onSongChanged;
    private Runnable onQueueEnded;

    public void setQueue(List<Song> songs, int startIndex) {
        this.queue = songs;
        this.currentIndex = startIndex;
        playCurrent();
    }

    private void playCurrent() {
        if (queue == null || currentIndex < 0 || currentIndex >= queue.size()) {
            return;
        }
        Song song = queue.get(currentIndex);
        loadAndPlay(song);
    }

    private void loadAndPlay(Song song) {
        disposeCurrentPlayer();

        Media media = new Media(song.getStreamUrl());
        mediaPlayer = new MediaPlayer(media);

        mediaPlayer.setOnReady(() -> {
            totalDuration.set(mediaPlayer.getTotalDuration());
            mediaPlayer.play();
        });

        mediaPlayer.currentTimeProperty().addListener((obs, oldVal, newVal) -> {
            currentTime.set(newVal);
            Duration total = mediaPlayer.getTotalDuration();
            if (total != null && total.greaterThan(Duration.ZERO)) {
                progress.set(newVal.toMillis() / total.toMillis());
            }
        });

        mediaPlayer.setOnPlaying(() -> playing.set(true));
        mediaPlayer.setOnPaused(() -> playing.set(false));
        mediaPlayer.setOnStopped(() -> playing.set(false));

        mediaPlayer.setOnEndOfMedia(this::handleAutoNext);

        mediaPlayer.setOnError(() -> {
            System.err.println("MediaPlayer შეცდომა: " + mediaPlayer.getError());
            // ავტომატურად გადავხტეთ შემდეგზე, თუ ტრეკის ჩატვირთვა ვერ მოხერხდა (მაგ. ინტერნეტის გათიშვა)
            handleAutoNext();
        });

        currentSong.set(song);
        if (onSongChanged != null) {
            onSongChanged.accept(song);
        }
    }

    private void handleAutoNext() {
        if (queue != null && currentIndex < queue.size() - 1) {
            currentIndex++;
            playCurrent();
        } else {
            playing.set(false);
            if (onQueueEnded != null) {
                onQueueEnded.run();
            }
        }
    }

    public void togglePlayPause() {
        if (mediaPlayer == null) return;
        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
        } else {
            mediaPlayer.play();
        }
    }

    public void pause() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }

    public void play() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
        }
    }

    public void stop() {
        disposeCurrentPlayer();
        currentSong.set(null);
        currentIndex = -1;
        progress.set(0);
        currentTime.set(Duration.ZERO);
        totalDuration.set(Duration.ZERO);
        playing.set(false);
    }

    /** შემდეგი სიმღერა — ეს არის "skip", რომელსაც ლიმიტი ეხება free მომხმარებლისთვის. */
    public boolean next() {
        if (queue == null || currentIndex >= queue.size() - 1) {
            return false;
        }
        currentIndex++;
        playCurrent();
        return true;
    }

    public boolean previous() {
        if (queue == null || currentIndex <= 0) {
            return false;
        }
        currentIndex--;
        playCurrent();
        return true;
    }

    public void seekTo(double fraction) {
        if (mediaPlayer == null) return;
        Duration total = mediaPlayer.getTotalDuration();
        if (total != null && !total.isUnknown()) {
            mediaPlayer.seek(total.multiply(fraction));
        }
    }

    public void setVolume(double volume) {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volume);
        }
    }

    private void disposeCurrentPlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }

    // --- observable getters UI-სთვის ---

    public ObjectProperty<Song> currentSongProperty() {
        return currentSong;
    }

    public DoubleProperty progressProperty() {
        return progress;
    }

    public ObjectProperty<Duration> currentTimeProperty() {
        return currentTime;
    }

    public ObjectProperty<Duration> totalDurationProperty() {
        return totalDuration;
    }

    public javafx.beans.property.BooleanProperty playingProperty() {
        return playing;
    }

    public Song getCurrentSong() {
        return currentSong.get();
    }

    public boolean isPlaying() {
        return playing.get();
    }

    public boolean hasNext() {
        return queue != null && currentIndex < queue.size() - 1;
    }

    public boolean hasPrevious() {
        return queue != null && currentIndex > 0;
    }

    public void setOnSongChanged(Consumer<Song> listener) {
        this.onSongChanged = listener;
    }

    public void setOnQueueEnded(Runnable listener) {
        this.onQueueEnded = listener;
    }
}
