package br.com.beatconnect.dto;

import br.com.beatconnect.model.Beat;

public record BeatCard(Beat beat, long likeCount, long commentCount, boolean likedByCurrentUser) { }
