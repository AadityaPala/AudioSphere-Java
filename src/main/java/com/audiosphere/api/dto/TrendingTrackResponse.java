package com.audiosphere.api.dto;

/**
 * A user-agnostic summary of a track saved in AudioSphere libraries.
 */
public record TrendingTrackResponse(
        String id,
        String title,
        String artist,
        String artwork,
        String url,
        long additions,
        String source
) {}
