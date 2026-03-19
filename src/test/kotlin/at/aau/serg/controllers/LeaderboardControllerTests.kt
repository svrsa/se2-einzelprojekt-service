package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.BeforeEach
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.mockito.Mockito.`when` as whenever // when is a reserved keyword in Kotlin

class LeaderboardControllerTests {

    private lateinit var mockedService: GameResultService
    private lateinit var controller: LeaderboardController

    @BeforeEach
    fun setup() {
        mockedService = mock<GameResultService>()
        controller = LeaderboardController(mockedService)
    }

    @Test
    fun test_getLeaderboard_correctScoreSorting() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 15, 10.0)
        val third = GameResult(3, "third", 10, 15.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        val res: List<GameResult> = controller.getLeaderboard(null)

        verify(mockedService).getGameResults()
        assertEquals(3, res.size)
        assertEquals(first, res[0])
        assertEquals(second, res[1])
        assertEquals(third, res[2])
    }

    @Test
    fun test_getLeaderboard_sameScore_CorrectTimeSorting() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 20, 10.0)
        val third = GameResult(3, "third", 20, 15.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        val res: List<GameResult> = controller.getLeaderboard(null)

        verify(mockedService).getGameResults()
        assertEquals(3, res.size)
        assertEquals(second, res[0])
        assertEquals(third, res[1])
        assertEquals(first, res[2])
    }
    @Test
    fun test_getLeaderboard_withRank_returnsPlayerAndNeighbors() {
        val first = GameResult(1, "first", 70, 30.0)
        val second = GameResult(2, "second", 60, 30.0)
        val third = GameResult(3, "third", 50, 30.0)
        val fourth = GameResult(4, "fourth", 40, 30.0)
        val fifth = GameResult(5, "fifth", 30, 30.0)
        val sixth = GameResult(6, "sixth", 20, 30.0)
        val seventh = GameResult(7, "seventh", 10, 30.0)
        val eighth = GameResult(8, "eighth", 0, 30.0)

        whenever(mockedService.getGameResults()).thenReturn(
            listOf(fifth, third, first, eighth, second, seventh, fourth, sixth)
        )

        val res: List<GameResult> = controller.getLeaderboard(5)

        verify(mockedService).getGameResults()
        assertEquals(7, res.size)
        assertEquals(second, res[0])
        assertEquals(third, res[1])
        assertEquals(fourth, res[2])
        assertEquals(fifth, res[3])
        assertEquals(sixth, res[4])
        assertEquals(seventh, res[5])
        assertEquals(eighth, res[6])
    }

    @Test
    fun test_getLeaderboard_withRankAtStart_returnsAvailableEntriesOnly() {
        val first = GameResult(1, "first", 40, 30.0)
        val second = GameResult(2, "second", 30, 30.0)
        val third = GameResult(3, "third", 20, 30.0)
        val fourth = GameResult(4, "fourth", 10, 30.0)
        val fifth = GameResult(5, "fifth", 0, 30.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(third, first, fifth, second, fourth))

        val res: List<GameResult> = controller.getLeaderboard(1)

        verify(mockedService).getGameResults()
        assertEquals(4, res.size)
        assertEquals(first, res[0])
        assertEquals(second, res[1])
        assertEquals(third, res[2])
        assertEquals(fourth, res[3])
    }

    @Test
    fun test_getLeaderboard_invalidRank_throwsBadRequest() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 10, 10.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(first, second))

        val exception = assertFailsWith<ResponseStatusException> {
            controller.getLeaderboard(0)
        }

        verify(mockedService).getGameResults()
        assertEquals(HttpStatus.BAD_REQUEST, exception.statusCode)
    }
}