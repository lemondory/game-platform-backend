package com.gwangmo.gameplatformbackend.ranking.domain.model

data class LeaderBoard(
    val entries: List<RankingEntry>,
    val totalPlayers: Long,
) {
    val top: RankingEntry? get() = entries.firstOrNull()
}
