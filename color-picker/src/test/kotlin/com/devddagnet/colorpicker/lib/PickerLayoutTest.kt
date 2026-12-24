package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class PickerLayoutTest {

    @Test
    fun `Should put the color field area beside Under the expanded width When beside leaves it larger`() {
        val pickerLayout =
            choose(
                windowDpSize = DpSize(839.dp, 500.dp),
                innerDpSize = DpSize(400.dp, 300.dp),
                besideSideDp = 101.dp,
            )

        assertThat(pickerLayout.isColorFieldAreaBeside).isTrue
    }

    @Test
    fun `Should stack Under the expanded width When stacking leaves it as large`() {
        val pickerLayout =
            choose(
                windowDpSize = DpSize(411.dp, 891.dp),
                innerDpSize = DpSize(400.dp, 700.dp),
                besideSideDp = 368.dp,
            )

        assertThat(pickerLayout.isColorFieldAreaBeside).isFalse
    }

    @Test
    fun `Should stack From the expanded width From the compact height up However much larger beside is`() {
        val pickerLayout = choose(windowDpSize = DpSize(840.dp, 480.dp), besideSideDp = 400.dp)

        assertThat(pickerLayout.isColorFieldAreaBeside).isFalse
    }

    @Test
    fun `Should put the color field area beside From the expanded width Under the compact height`() {
        val pickerLayout =
            choose(
                windowDpSize = DpSize(1280.dp, 479.dp),
                innerDpSize = DpSize(400.dp, 1000.dp),
                besideSideDp = 100.dp,
            )

        assertThat(pickerLayout.isColorFieldAreaBeside).isTrue
    }

    @Test
    fun `Should keep every swatch line Where the width decides a stacked area's side`() {
        val pickerLayout = choose(
            innerDpSize = DpSize(300.dp, 700.dp),
            stackedWidthDp = 300.dp,
            stackedControlsHeights = ControlsHeights(250.dp, 200.dp),
        )

        assertThat(
            pickerLayout,
        ).isEqualTo(PickerLayout(isColorFieldAreaBeside = false, isFooterOneLine = false))
    }

    @Test
    fun `Should keep the swatches to the buttons' line Where the height decides a stacked area's side`() {
        val pickerLayout = choose(
            innerDpSize = DpSize(300.dp, 500.dp),
            stackedWidthDp = 300.dp,
            stackedControlsHeights = ControlsHeights(250.dp, 200.dp),
        )

        assertThat(
            pickerLayout,
        ).isEqualTo(PickerLayout(isColorFieldAreaBeside = false, isFooterOneLine = true))
    }

    @Test
    fun `Should weigh beside against the stacked area the one line leaves`() {
        // Stacked, every swatch line leaves 250dp and one line 300dp: beside's 280dp beats only the first.
        val pickerLayout = choose(
            innerDpSize = DpSize(400.dp, 500.dp),
            stackedWidthDp = 400.dp,
            stackedControlsHeights = ControlsHeights(250.dp, 200.dp),
            besideSideDp = 280.dp,
        )

        assertThat(pickerLayout.isColorFieldAreaBeside).isFalse
    }

    @Test
    fun `Should keep every swatch line beside When the controls fit the sheet with them`() {
        val pickerLayout = choose(
            innerDpSize = DpSize(800.dp, 208.dp),
            besideControlsHeights = ControlsHeights(208.dp, 160.dp),
            besideSideDp = 208.dp,
        )

        assertThat(
            pickerLayout,
        ).isEqualTo(PickerLayout(isColorFieldAreaBeside = true, isFooterOneLine = false))
    }

    @Test
    fun `Should keep the swatches to the buttons' line beside When the controls with every line overrun the sheet`() {
        val pickerLayout = choose(
            innerDpSize = DpSize(800.dp, 208.dp),
            besideControlsHeights = ControlsHeights(209.dp, 160.dp),
            besideSideDp = 208.dp,
        )

        assertThat(
            pickerLayout,
        ).isEqualTo(PickerLayout(isColorFieldAreaBeside = true, isFooterOneLine = true))
    }

    /** The height decides the area's side here, which takes the swatches to the buttons' line
     *  without presets; with them, the area gives their lines the height down to its least. */
    @Test
    fun `Should keep every preset line stacked While the area keeps its least side`() {
        val pickerLayout = choose(
            windowDpSize = STACKING_WINDOW,
            innerDpSize = DpSize(300.dp, 500.dp),
            stackedWidthDp = 300.dp,
            stackedControlsHeights = ControlsHeights(452.dp, 200.dp, onePresetLineDp = 400.dp),
            hasPresets = true,
        )

        assertThat(pickerLayout).isEqualTo(
            PickerLayout(isColorFieldAreaBeside = false, isFooterOneLine = false, presetLines = 2),
        )
    }

    @Test
    fun `Should keep one preset line stacked Where every line would take the area below its least`() {
        val pickerLayout = choose(
            windowDpSize = STACKING_WINDOW,
            innerDpSize = DpSize(300.dp, 500.dp),
            stackedWidthDp = 300.dp,
            stackedControlsHeights = ControlsHeights(453.dp, 200.dp, onePresetLineDp = 452.dp),
            hasPresets = true,
        )

        assertThat(pickerLayout).isEqualTo(
            PickerLayout(isColorFieldAreaBeside = false, isFooterOneLine = false, presetLines = 1),
        )
    }

    @Test
    fun `Should take the presets to the buttons' line stacked Where not even one line leaves the area its least`() {
        val pickerLayout = choose(
            windowDpSize = STACKING_WINDOW,
            innerDpSize = DpSize(300.dp, 500.dp),
            stackedWidthDp = 300.dp,
            stackedControlsHeights = ControlsHeights(500.dp, 200.dp, onePresetLineDp = 453.dp),
            hasPresets = true,
        )

        assertThat(pickerLayout.isFooterOneLine).isTrue
    }

    @Test
    fun `Should keep as many preset lines beside As the sheet holds with the controls`() {
        fun besideWith(fullDp: Dp, onePresetLineDp: Dp) = choose(
            innerDpSize = DpSize(800.dp, 208.dp),
            besideControlsHeights = ControlsHeights(fullDp, 120.dp, onePresetLineDp),
            besideSideDp = 208.dp,
            hasPresets = true,
        )

        assertThat(besideWith(208.dp, 160.dp)).describedAs("every line fits")
            .isEqualTo(PickerLayout(isColorFieldAreaBeside = true, isFooterOneLine = false))
        assertThat(besideWith(256.dp, 208.dp)).describedAs("one line fits").isEqualTo(
            PickerLayout(isColorFieldAreaBeside = true, isFooterOneLine = false, presetLines = 1),
        )
        assertThat(besideWith(256.dp, 209.dp).isFooterOneLine).describedAs("none fits").isTrue
    }

    @Test
    fun `Should leave the swatches as they are stacked When one line would save no height`() {
        val pickerLayout = choose(
            innerDpSize = DpSize(300.dp, 500.dp),
            stackedWidthDp = 300.dp,
            stackedControlsHeights = ControlsHeights(250.dp, 250.dp),
        )

        assertThat(
            pickerLayout,
        ).isEqualTo(PickerLayout(isColorFieldAreaBeside = false, isFooterOneLine = false))
    }

    @Test
    fun `Should leave the swatches as they are beside When one line would save no height`() {
        val pickerLayout = choose(
            innerDpSize = DpSize(800.dp, 208.dp),
            besideControlsHeights = ControlsHeights(230.dp, 230.dp),
            besideSideDp = 208.dp,
        )

        assertThat(
            pickerLayout,
        ).isEqualTo(PickerLayout(isColorFieldAreaBeside = true, isFooterOneLine = false))
    }

    @Test
    fun `Should pick each container by the window size class, height first`() {
        val containers = listOf(
            DpSize(891.dp, 479.dp),
            DpSize(1280.dp, 479.dp),
            DpSize(599.dp, 480.dp),
            DpSize(600.dp, 480.dp),
            DpSize(839.dp, 480.dp),
            DpSize(840.dp, 480.dp),
        ).map(::choosePickerContainer)

        assertThat(containers).containsExactly(
            PickerContainer.EndSheet,
            PickerContainer.EndSheet,
            PickerContainer.BottomSheet,
            PickerContainer.Dialog,
            PickerContainer.Dialog,
            PickerContainer.SideSheet,
        )
    }

    @Test
    fun `Should give the page past a fold Whatever the window's size class`() {
        val windowDpSize = DpSize(1280.dp, 800.dp)
        val downPickerFold = PickerFold(DpRect(640.dp, 0.dp, 640.dp, 800.dp), isVertical = true)
        val acrossPickerFold = PickerFold(DpRect(0.dp, 400.dp, 1280.dp, 400.dp), isVertical = false)

        assertThat(
            choosePickerContainer(windowDpSize, downPickerFold),
        ).isEqualTo(PickerContainer.EndPage)
        assertThat(
            choosePickerContainer(windowDpSize, acrossPickerFold),
        ).isEqualTo(PickerContainer.BottomPage)
        assertThat(choosePickerContainer(windowDpSize)).isEqualTo(PickerContainer.SideSheet)
    }

    /** Across a page down the fold, the controls' 240dp least width and 16dp of sheet
     *  padding either side: 272dp. Under it, the page before the fold. */
    @Test
    fun `Should take the page before the fold When the page past it is under 272dp`() {
        val windowDpSize = DpSize(1280.dp, 800.dp)
        fun at(x: Float) = PickerFold(DpRect(x.dp, 0.dp, x.dp, 800.dp), isVertical = true)

        assertThat(choosePickerContainer(windowDpSize, at(1008f))).describedAs("a 272dp page")
            .isEqualTo(PickerContainer.EndPage)
        assertThat(choosePickerContainer(windowDpSize, at(1009f))).describedAs("a 271dp page")
            .isEqualTo(PickerContainer.StartPage)
        assertThat(choosePickerContainer(windowDpSize, at(272f), LayoutDirection.Rtl))
            .describedAs(
                "a 272dp page on the left, right to left",
            ).isEqualTo(PickerContainer.EndPage)
        assertThat(choosePickerContainer(windowDpSize, at(271f), LayoutDirection.Rtl))
            .describedAs(
                "a 271dp page on the left, right to left",
            ).isEqualTo(PickerContainer.StartPage)
    }

    @Test
    fun `Should take the page above the fold When the page below it is under 240dp`() {
        val windowDpSize = DpSize(1280.dp, 800.dp)
        fun at(y: Float) = PickerFold(DpRect(0.dp, y.dp, 1280.dp, y.dp), isVertical = false)

        assertThat(choosePickerContainer(windowDpSize, at(560f))).describedAs("a 240dp page")
            .isEqualTo(PickerContainer.BottomPage)
        assertThat(choosePickerContainer(windowDpSize, at(561f))).describedAs("a 239dp page")
            .isEqualTo(PickerContainer.TopPage)
    }

    @Test
    fun `Should take the page before the fold From the same least extent`() {
        val downPickerFold = PickerFold(DpRect(272.dp, 0.dp, 273.dp, 800.dp), isVertical = true)
        val acrossPickerFold = PickerFold(DpRect(0.dp, 240.dp, 800.dp, 242.dp), isVertical = false)

        assertThat(
            choosePickerContainer(DpSize(544.dp, 800.dp), downPickerFold),
        ).describedAs("a 272dp page before, 271dp past")
            .isEqualTo(PickerContainer.StartPage)
        assertThat(
            choosePickerContainer(DpSize(800.dp, 481.dp), acrossPickerFold),
        ).describedAs("a 240dp page above, 239dp below")
            .isEqualTo(PickerContainer.TopPage)
    }

    @Test
    fun `Should measure a page less the inset on the edge it runs to`() {
        val acrossPickerFold = PickerFold(DpRect(0.dp, 264.dp, 800.dp, 266.dp), isVertical = false)
        val downPickerFold = PickerFold(DpRect(0.dp, 0.dp, 0.dp, 800.dp), isVertical = true)
        fun choose(
            windowDpSize: DpSize,
            pickerFold: PickerFold,
            insetsPaddingValues: PaddingValues,
        ) = choosePickerContainer(
            windowDpSize,
            pickerFold,
            insetsPaddingValues = insetsPaddingValues,
        )

        assertThat(choose(DpSize(800.dp, 505.dp), acrossPickerFold, PaddingValues(top = 24.dp)))
            .describedAs("264dp above, 24dp of it status bar").isEqualTo(PickerContainer.TopPage)
        assertThat(choose(DpSize(800.dp, 505.dp), acrossPickerFold, PaddingValues(top = 25.dp)))
            .describedAs("264dp above, 25dp of it status bar").isEqualTo(PickerContainer.Dialog)
        assertThat(choose(DpSize(800.dp, 506.dp), acrossPickerFold, PaddingValues(bottom = 1.dp)))
            .describedAs("240dp below, 1dp of it navigation bar").isEqualTo(PickerContainer.TopPage)
        assertThat(choose(DpSize(272.dp, 800.dp), downPickerFold, PaddingValues(end = 1.dp)))
            .describedAs("a 272dp end page, 1dp of it inset").isEqualTo(PickerContainer.BottomSheet)
        val beforeHingePickerFold =
            PickerFold(DpRect(272.dp, 0.dp, 273.dp, 800.dp), isVertical = true)
        assertThat(
            choose(DpSize(544.dp, 800.dp), beforeHingePickerFold, PaddingValues(start = 1.dp)),
        )
            .describedAs(
                "a 272dp start page, 1dp of it inset",
            ).isEqualTo(PickerContainer.BottomSheet)
    }

    @Test
    fun `Should take each page's inset from its own edge In a right-to-left layout`() {
        fun choose(width: Float, left: Float, insetsPaddingValues: PaddingValues) =
            choosePickerContainer(
                DpSize(width.dp, 800.dp),
                PickerFold(DpRect(left.dp, 0.dp, (left + 1).dp, 800.dp), isVertical = true),
                LayoutDirection.Rtl,
                insetsPaddingValues = insetsPaddingValues,
            )

        assertThat(choose(545f, 272f, PaddingValues.Absolute(left = 1.dp)))
            .describedAs(
                "a 272dp end page on the left, 1dp of it inset",
            ).isEqualTo(PickerContainer.StartPage)
        assertThat(choose(545f, 272f, PaddingValues.Absolute(right = 1.dp)))
            .describedAs(
                "a 272dp end page on the left, the inset on the right",
            ).isEqualTo(PickerContainer.EndPage)
        assertThat(choose(544f, 271f, PaddingValues.Absolute(right = 1.dp)))
            .describedAs(
                "a 272dp start page on the right, 1dp of it inset",
            ).isEqualTo(PickerContainer.BottomSheet)
        assertThat(choose(544f, 271f, PaddingValues.Absolute(left = 1.dp)))
            .describedAs(
                "a 272dp start page on the right, the inset on the left",
            ).isEqualTo(PickerContainer.StartPage)
    }

    @Test
    fun `Should keep to the size class When both pages are too small`() {
        val downPickerFold = PickerFold(DpRect(271.dp, 0.dp, 272.dp, 800.dp), isVertical = true)
        val acrossPickerFold = PickerFold(DpRect(0.dp, 239.dp, 800.dp, 241.dp), isVertical = false)

        assertThat(
            choosePickerContainer(DpSize(543.dp, 800.dp), downPickerFold),
        ).describedAs("two 271dp pages")
            .isEqualTo(PickerContainer.BottomSheet)
        assertThat(
            choosePickerContainer(DpSize(800.dp, 480.dp), acrossPickerFold),
        ).describedAs("two 239dp pages")
            .isEqualTo(PickerContainer.Dialog)
    }

    @Test
    fun `Should read a hinge's bounds in dp`() {
        val hingeInfo =
            HingeInfo(
                Rect(672f, 0f, 680f, 1682f),
                isFlat = true,
                isVertical = true,
                isSeparating = false,
                isOccluding = false,
            )

        val pickerFold = hingeInfo.toPickerFold(Density(2f))

        assertThat(pickerFold.boundsDpRect).isEqualTo(DpRect(336.dp, 0.dp, 340.dp, 841.dp))
        assertThat(pickerFold.isVertical).isTrue()
        assertThat(pickerFold.thicknessDp).isEqualTo(4.dp)
    }

    @Test
    fun `Should float a popover for a fine pointer From the expanded width`() {
        val downPickerFold = PickerFold(DpRect(640.dp, 0.dp, 640.dp, 800.dp), isVertical = true)

        assertThat(
            choosePickerContainer(DpSize(840.dp, 800.dp), hasFinePointer = true),
        ).isEqualTo(PickerContainer.Popover)
        assertThat(
            choosePickerContainer(DpSize(839.dp, 800.dp), hasFinePointer = true),
        ).isEqualTo(PickerContainer.Dialog)
        assertThat(
            choosePickerContainer(DpSize(1280.dp, 480.dp), hasFinePointer = true),
        ).isEqualTo(PickerContainer.Popover)
        assertThat(choosePickerContainer(DpSize(1280.dp, 479.dp), hasFinePointer = true))
            .describedAs("under the compact height").isEqualTo(PickerContainer.EndSheet)
        assertThat(
            choosePickerContainer(DpSize(1280.dp, 800.dp)),
        ).describedAs("touch").isEqualTo(PickerContainer.SideSheet)
        assertThat(
            choosePickerContainer(DpSize(1280.dp, 800.dp), downPickerFold, hasFinePointer = true),
        )
            .describedAs("a fold first").isEqualTo(PickerContainer.EndPage)
    }

    private fun choose(
        windowDpSize: DpSize = DpSize(800.dp, 600.dp),
        innerDpSize: DpSize = DpSize(400.dp, 400.dp),
        stackedWidthDp: Dp = 368.dp,
        stackedControlsHeights: ControlsHeights = ControlsHeights(300.dp, 252.dp),
        besideSideDp: Dp = 160.dp,
        besideControlsHeights: ControlsHeights = ControlsHeights(200.dp, 152.dp),
        hasPresets: Boolean = false,
    ) = choosePickerLayout(
        windowDpSize,
        innerDpSize,
        stackedWidthDp,
        stackedControlsHeights,
        besideSideDp,
        besideControlsHeights,
        smallestAreaDp = 48.dp,
        hasPresets = hasPresets,
    )
}

/** From the expanded width and the compact height, so the sheet stacks whatever beside leaves. */
private val STACKING_WINDOW = DpSize(840.dp, 600.dp)
