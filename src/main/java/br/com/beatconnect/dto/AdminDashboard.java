package br.com.beatconnect.dto;

import br.com.beatconnect.model.Beat;
import br.com.beatconnect.model.User;

import java.util.List;

public record AdminDashboard(long users, long producers, long beats, long services, long messages,
                             List<Beat> mostLiked, List<User> recentProducers) { }
