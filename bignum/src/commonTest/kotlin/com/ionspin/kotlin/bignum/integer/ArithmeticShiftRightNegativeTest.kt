package com.ionspin.kotlin.bignum.integer

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Regression tests for arithmetic shift right (`shr`) of negative values.
 *
 * `shr` is an arithmetic (sign-extending) shift, so for negative operands it must round toward
 * negative infinity, matching `java.math.BigInteger.shiftRight`. Previously the magnitude was
 * shifted while the sign was simply preserved, which truncates toward zero and produces a result
 * that is off by one whenever a set bit is discarded (e.g. `-5 shr 1` returned `-2` instead of `-3`).
 */
class ArithmeticShiftRightNegativeTest {

    @Test
    fun negativeShiftRightRoundsTowardNegativeInfinity() {
        // Bits are discarded -> result rounds down (away from zero for negatives).
        assertEquals("-3".toBigInteger(), "-5".toBigInteger() shr 1)
        assertEquals("-1".toBigInteger(), "-1".toBigInteger() shr 1)
        assertEquals("-3".toBigInteger(), "-9".toBigInteger() shr 2)
        assertEquals("-2".toBigInteger(), "-7".toBigInteger() shr 2)
        assertEquals("-1".toBigInteger(), "-1".toBigInteger() shr 64)

        // Exact shifts (no bits discarded) are unaffected.
        assertEquals("-2".toBigInteger(), "-4".toBigInteger() shr 1)
        assertEquals("-2".toBigInteger(), "-8".toBigInteger() shr 2)

        // Multi-word operand: -(2^64 + 1) shr 1 == -(2^63 + 1).
        assertEquals(
            "-9223372036854775809".toBigInteger(),
            "-18446744073709551617".toBigInteger() shr 1
        )
    }

    @Test
    fun positiveShiftRightIsUnchanged() {
        assertEquals("2".toBigInteger(), "5".toBigInteger() shr 1)
        assertEquals(
            "61728394506172839450617283945".toBigInteger(),
            "123456789012345678901234567890".toBigInteger() shr 1
        )
    }

    @Test
    fun negativePlacesStillShiftLeft() {
        // Negative shift counts shift in the opposite direction; this is an exact (left) shift.
        assertEquals("-10".toBigInteger(), "-5".toBigInteger() shr -1)
    }
}
