package com.audiosphere.api.controller;

import com.audiosphere.api.dto.AddSongRequest;
import com.audiosphere.api.dto.SongResponse;
import com.audiosphere.api.dto.TrendingTrackResponse;
import com.audiosphere.api.model.PlaylistLink;
import com.audiosphere.api.repository.PlaylistLinkRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/links")
public class PlaylistController {

    private final PlaylistLinkRepository repository;

    public PlaylistController(PlaylistLinkRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<SongResponse> getPlaylists(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        return repository.findByUserId(userId).stream()
                .map(PlaylistController::toSongResponse)
                .toList();
    }

    /**
     * Publicly aggregated chart data, with no user-level information exposed.
     * Authentication is still required by the application's security filter.
     */
    @GetMapping("/trending")
    public List<TrendingTrackResponse> getMostAddedTracks(
            @RequestParam(defaultValue = "12") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 30));
        return repository.findMostAddedTracks(PageRequest.of(0, safeLimit));
    }

    @PostMapping
    public ResponseEntity<SongResponse> addSong(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AddSongRequest request) {

        String userId = jwt.getSubject();

        if (repository.existsByUserIdAndUrl(userId, request.url())) {
            return ResponseEntity.badRequest().build();
        }

        PlaylistLink newLink = new PlaylistLink(
                userId,
                request.url(),
                request.title(),
                request.artist(),
                request.albumArtUrl(),
                request.genre(),
                request.releaseYear(),
                request.lyrics());

        repository.save(newLink);

        return ResponseEntity.ok(toSongResponse(newLink));
    }

    private static SongResponse toSongResponse(PlaylistLink link) {
        return new SongResponse(
                link.getUrl(),
                link.getTitle(),
                link.getAlbumArtUrl(),
                link.getGenre(),
                link.getReleaseYear(),
                link.getLyrics(),
                link.getArtist()
        );
    }

    @DeleteMapping
    public ResponseEntity<Void> removeSong(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("url") String url) {

        String userId = jwt.getSubject();
        repository.deleteByUserIdAndUrl(userId, url);

        return ResponseEntity.ok().build();
    }
}
