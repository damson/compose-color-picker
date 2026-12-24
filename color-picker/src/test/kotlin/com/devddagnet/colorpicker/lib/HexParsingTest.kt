package com.devddagnet.colorpicker.lib

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class HexParsingTest {

    @Test
    fun `Should read six digits as an opaque color`() {
        assertThat(parseHexArgb("1FD8F2")).isEqualTo(0xFF1FD8F2.toInt())
    }

    @Test
    fun `Should read eight digits with the alpha first`() {
        assertThat(parseHexArgb("801FD8F2")).isEqualTo(0x801FD8F2.toInt())
    }

    @Test
    fun `Should read the digits With a leading hash, in either case, and spaces or tabs around them`() {
        listOf("#1fd8f2", "#1Fd8F2", " 1FD8F2 ", "\t#1FD8F2\t").forEach {
            assertThat(parseHexArgb(it)).describedAs(it).isEqualTo(0xFF1FD8F2.toInt())
        }
    }

    /** Only what a keyboard types around a pasted value: a line break or a wide space is not. */
    @Test
    fun `Should refuse the digits With other whitespace around them`() {
        listOf("1FD8F2\n", "\u00A01FD8F2", "1FD8F2\u3000").forEach {
            assertThat(parseHexArgb(it)).describedAs("'%s'", it).isNull()
        }
    }

    @Test
    fun `Should read fully transparent black as zero, not as nothing`() {
        assertThat(parseHexArgb("00000000")).isEqualTo(0)
    }

    @Test
    fun `Should refuse text That is not six or eight hex digits`() {
        listOf(
            "",
            "#",
            "1FD",
            "1FD8F",
            "1FD8F2A",
            "1FD8F2AB9",
            "1FD8G2",
            "+1FD8F2",
            "-1FD8F2",
            "##1FD8F2",
            "1FD 8F2",
            "0x1FD8F2",
            // Fullwidth digits, which a looser digit test would take.
            "１２３４５６",
        ).forEach { assertThat(parseHexArgb(it)).describedAs("'%s'", it).isNull() }
    }

    @Test
    fun `Should write an opaque color as six capitals after a hash`() {
        assertThat(0xFF1FD8F2.toInt().toHsvColor().toHex()).isEqualTo("#1FD8F2")
    }

    @Test
    fun `Should write a translucent color with its alpha first`() {
        assertThat(0x0A0B0C0D.toHsvColor().toHex()).isEqualTo("#0A0B0C0D")
    }

    @Test
    fun `Should read back every color it writes`() {
        listOf(0xFF000000.toInt(), 0xFFFFFFFF.toInt(), 0x00000000, 0x7F123456, 0xFF1FD8F2.toInt())
            .forEach {
                assertThat(
                    parseHexArgb(it.toHsvColor().toHex()),
                ).describedAs("%08X", it).isEqualTo(it)
            }
    }

    @Test
    fun `Should keep the hue it had When a grey is typed`() {
        val typed = SATURATED.withTyped(0xFF808080.toInt())

        assertThat(typed.hue).isEqualTo(SATURATED.hue)
        assertThat(typed.saturation).isZero
        assertThat(typed.toArgb()).isEqualTo(0xFF808080.toInt())
    }

    @Test
    fun `Should keep the hue and saturation it had When black is typed`() {
        val typed = SATURATED.withTyped(0x80000000.toInt())

        assertThat(typed).isEqualTo(SATURATED.copy(value = 0f, alpha = typed.alpha))
        assertThat(typed.toArgb()).isEqualTo(0x80000000.toInt())
    }

    @Test
    fun `Should take every component it was given When a color with a hue is typed`() {
        assertThat(SATURATED.withTyped(0xFF00FF00.toInt()))
            .isEqualTo(HsvColor(hue = 120f, saturation = 1f, value = 1f, alpha = 1f))
    }
}

private val SATURATED = HsvColor(hue = 186f, saturation = 0.85f, value = 0.95f, alpha = 1f)
