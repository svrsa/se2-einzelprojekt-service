package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/leaderboard")
class LeaderboardController(
    private val gameResultService: GameResultService
) {

    @GetMapping
    fun getLeaderboard(@RequestParam(required = false) rank: Int?): List<GameResult> {
        // sortiert wie in 2.2.1 gefordert:
        // 1) höherer Score zuerst
        // 2) bei gleichem Score kleinere Zeit zuerst
        val sortedResults = gameResultService.getGameResults()
            .sortedWith(compareBy<GameResult>({ -it.score }, { it.timeInSeconds }))

        // kein rank angegeben -> komplettes Leaderboard zurück
        if (rank == null) {
            return sortedResults
        }

        // ungültige Ränge laut Aufgabenstellung -> HTTP 400
        if (rank <= 0 || rank > sortedResults.size) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid rank")
        }

        // rank beginnt bei 1, Listenindex aber bei 0
        val index = rank - 1

        // 3 darüber und 3 darunter, aber nicht über Listenrand hinaus
        val start = maxOf(0, index - 3)
        val end = minOf(sortedResults.size, index + 4)

        return sortedResults.subList(start, end)
    }

}