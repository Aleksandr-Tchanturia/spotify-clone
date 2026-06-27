package com.spotifyclone.model;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * წარმოადგენს ერთ სიმღერას.
 * streamUrl არის პირდაპირი (direct) URL ინტერნეტში განთავსებულ mp3 ფაილზე —
 * JavaFX-ის Media/MediaPlayer კლასს შეუძლია ის პირდაპირ stream-ად დაუკრას,
 * ლოკალურად ჩამოტვირთვის გარეშე.
 */
public class Song {

    private int id;
    private final SimpleStringProperty title;
    private final SimpleStringProperty artist;
    private final SimpleStringProperty album;
    private final SimpleStringProperty coverImageUrl;
    private final SimpleStringProperty streamUrl;
    private int durationSeconds;
    private final SimpleBooleanProperty liked = new SimpleBooleanProperty(false);

    public Song(int id, String title, String artist, String album,
                String coverImageUrl, String streamUrl, int durationSeconds) {
        this.id = id;
        this.title = new SimpleStringProperty(title);
        this.artist = new SimpleStringProperty(artist);
        this.album = new SimpleStringProperty(album);
        this.coverImageUrl = new SimpleStringProperty(coverImageUrl);
        this.streamUrl = new SimpleStringProperty(streamUrl);
        this.durationSeconds = durationSeconds;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title.get();
    }

    public SimpleStringProperty titleProperty() {
        return title;
    }

    public String getArtist() {
        return artist.get();
    }

    public SimpleStringProperty artistProperty() {
        return artist;
    }

    public String getAlbum() {
        return album.get();
    }

    public SimpleStringProperty albumProperty() {
        return album;
    }

    public String getCoverImageUrl() {
        return coverImageUrl.get();
    }

    public SimpleStringProperty coverImageUrlProperty() {
        return coverImageUrl;
    }

    public String getStreamUrl() {
        return streamUrl.get();
    }

    public SimpleStringProperty streamUrlProperty() {
        return streamUrl;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public String getDurationFormatted() {
        int minutes = durationSeconds / 60;
        int seconds = durationSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    public boolean isLiked() {
        return liked.get();
    }

    public void setLiked(boolean value) {
        liked.set(value);
    }

    public SimpleBooleanProperty likedProperty() {
        return liked;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Song)) return false;
        return id == ((Song) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
