package org.tcgivent.dto;

public record TournamentMatchDto(
        Long id,
        int round,
        String bracket,
        int position,
        Long p1AccountId,
        String p1Name,
        Long p2AccountId,
        String p2Name,
        String result,
        Long winnerAccountId) {
}
