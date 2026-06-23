package br.com.beatconnect.dto;

import br.com.beatconnect.model.Beat;
import br.com.beatconnect.model.Comment;

import java.util.List;

public record BeatDetails(Beat beat, long likeCount, boolean likedByCurrentUser, List<Comment> comments) { }
