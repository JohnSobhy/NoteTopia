package com.john_halaka.noteTopia.core.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ResultTest {

    private enum class TestError : Error { BOOM }

    @Test
    fun success_maps_data() {
        val mapped = Result.Success(10).map { it * 2 }
        assertIs<Result.Success<Int>>(mapped)
        assertEquals(20, mapped.data)
    }

    @Test
    fun error_is_propagated_through_map() {
        val original: Result<Int, TestError> = Result.Error(TestError.BOOM)
        val mapped = original.map { it * 2 }
        assertIs<Result.Error<TestError>>(mapped)
        assertEquals(TestError.BOOM, mapped.error)
    }

    @Test
    fun onSuccess_runs_only_on_success() {
        var sideEffect = 0
        Result.Success(1).onSuccess { sideEffect = it }
        assertEquals(1, sideEffect)

        sideEffect = 0
        val err: Result<Int, TestError> = Result.Error(TestError.BOOM)
        err.onSuccess { sideEffect = 99 }
        assertEquals(0, sideEffect)
    }

    @Test
    fun onFailure_runs_only_on_error() {
        var captured: TestError? = null
        val err: Result<Int, TestError> = Result.Error(TestError.BOOM)
        err.onFailure { captured = it }
        assertEquals(TestError.BOOM, captured)

        captured = null
        val ok: Result<Int, TestError> = Result.Success(1)
        ok.onFailure { captured = TestError.BOOM }
        assertEquals(null, captured)
    }

    @Test
    fun asEmptyResult_drops_data() {
        val empty: EmptyResult<TestError> = Result.Success(42).asEmptyResult()
        assertIs<Result.Success<Unit>>(empty)
    }
}
