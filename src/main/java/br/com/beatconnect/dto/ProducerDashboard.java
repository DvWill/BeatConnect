package br.com.beatconnect.dto;

import br.com.beatconnect.model.User;

public record ProducerDashboard(User producer, long beatCount, long likesReceived, long serviceCount) { }
