package com.spotifyclone.controller;

import com.spotifyclone.model.Song;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Custom ListCell სიმღერების სიისთვის — ტვირთავს song_cell.fxml-ს და
 * ავსებს მონაცემებით, ასევე ამაგრებს play/like ღილაკების event-ებს.
 */
public class SongRowCell extends ListCell<Song> {

    @FXML private ImageView coverImageView;
    @FXML private Label titleLabel;
    @FXML private Label artistLabel;
    @FXML private Label durationLabel;
    @FXML private Button likeButton;
    @FXML private Button playButton;

    private FXMLLoader loader;

    private final Consumer<Song> onPlayRequested;
    private final BiConsumer<Song, Boolean> onLikeToggled;

    public SongRowCell(Consumer<Song> onPlayRequested, BiConsumer<Song, Boolean> onLikeToggled) {
        this.onPlayRequested = onPlayRequested;
        this.onLikeToggled = onLikeToggled;
    }

    @Override
    protected void updateItem(Song song, boolean empty) {
        super.updateItem(song, empty);

        if (empty || song == null) {
            setText(null);
            setGraphic(null);
            return;
        }

        if (loader == null) {
            try {
                loader = new FXMLLoader(getClass().getResource("/com/spotifyclone/fxml/song_cell.fxml"));
                loader.setController(this);
                loader.setRoot(new HBox());
                loader.load();
            } catch (IOException e) {
                throw new RuntimeException("song_cell.fxml ჩატვირთვა ვერ მოხერხდა: " + e.getMessage(), e);
            }
        }

        titleLabel.setText(song.getTitle());
        artistLabel.setText(song.getArtist() + " • " + song.getAlbum());
        durationLabel.setText(song.getDurationFormatted());

        try {
            coverImageView.setImage(new Image(song.getCoverImageUrl(), 46, 46, true, true, true));
        } catch (Exception e) {
            // სურათის ჩატვირთვის შეცდომა არ უნდა ჩაშალოს UI-ის დანარჩენი ნაწილი
        }

        updateLikeButtonStyle(song.isLiked());

        playButton.setOnAction(e -> {
            if (onPlayRequested != null) {
                onPlayRequested.accept(song);
            }
        });

        likeButton.setOnAction(e -> {
            boolean newLiked = !song.isLiked();
            song.setLiked(newLiked);
            updateLikeButtonStyle(newLiked);
            if (onLikeToggled != null) {
                onLikeToggled.accept(song, newLiked);
            }
        });

        setText(null);
        setGraphic(loader.getRoot());
    }

    private void updateLikeButtonStyle(boolean liked) {
        likeButton.setText(liked ? "♥" : "♡");
        if (liked) {
            if (!likeButton.getStyleClass().contains("liked")) {
                likeButton.getStyleClass().add("liked");
            }
        } else {
            likeButton.getStyleClass().remove("liked");
        }
    }
}
