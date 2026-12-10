package com.detailedadvancementtooltips.ui;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TooltipLayoutTest {

	@Test
	void selectsExpectedColumnCountsBasedOnItemCountAndScreenWidth() {
		TooltipLayout.Result small = TooltipLayout.compute(
				640, 360, 100, 80, 160, 40,
				120, 100, Collections.nCopies(5, 85), 0
		);
		assertEquals(1, small.columns());
		assertEquals(5, small.totalRows());
		assertFalse(small.scrollable());

		TooltipLayout.Result medium = TooltipLayout.compute(
				640, 360, 100, 80, 160, 40,
				120, 100, Collections.nCopies(12, 85), 0
		);
		assertEquals(2, medium.columns());
		assertEquals(6, medium.totalRows());

		TooltipLayout.Result large = TooltipLayout.compute(
				640, 360, 100, 80, 160, 40,
				120, 100, Collections.nCopies(42, 85), 0
		);
		assertEquals(3, large.columns());
		assertEquals(14, large.totalRows());
	}

	@Test
	void stepsDownColumnsAndStaysClampedWithinNarrowScreen() {
		TooltipLayout.Result narrow = TooltipLayout.compute(
				320, 240, 20, 20, 150, 40,
				140, 120, Collections.nCopies(30, 110), 0
		);
		assertTrue(narrow.columns() <= 2);
		assertTrue(narrow.x() >= TooltipLayout.SCREEN_MARGIN);
		assertTrue(narrow.y() >= TooltipLayout.SCREEN_MARGIN);
		assertTrue(narrow.x() + narrow.width() <= 320 - TooltipLayout.SCREEN_MARGIN);
		assertTrue(narrow.y() + narrow.height() <= 240 - TooltipLayout.SCREEN_MARGIN);
	}

	@Test
	void prefersBelowThenAboveThenSidesWithoutGoingOffscreen() {
		// Anchor near top: should place below
		TooltipLayout.Result below = TooltipLayout.compute(
				640, 360, 200, 50, 160, 40,
				140, 100, Collections.nCopies(6, 90), 0
		);
		assertEquals(50 + 40 + TooltipLayout.ANCHOR_GAP, below.y());

		// Anchor near bottom: should place above
		TooltipLayout.Result above = TooltipLayout.compute(
				640, 360, 200, 270, 160, 50,
				140, 100, Collections.nCopies(6, 90), 0
		);
		assertEquals(270 - TooltipLayout.ANCHOR_GAP - above.height(), above.y());

		// Tall panel with anchor near center on short screen: should place beside if neither above nor below fits
		TooltipLayout.Result side = TooltipLayout.compute(
				960, 240, 100, 70, 160, 100,
				140, 100, Collections.nCopies(36, 90), 0
		);
		assertTrue(side.x() >= 100 + 160 + TooltipLayout.ANCHOR_GAP);
		assertTrue(side.x() + side.width() <= 960 - TooltipLayout.SCREEN_MARGIN);
		assertTrue(side.y() >= TooltipLayout.SCREEN_MARGIN);
		assertTrue(side.y() + side.height() <= 240 - TooltipLayout.SCREEN_MARGIN);
	}

	@Test
	void clampsScrollOffsetWithinValidBounds() {
		TooltipLayout.Result scrolledTooHigh = TooltipLayout.compute(
				480, 220, 100, 50, 150, 40,
				140, 100, Collections.nCopies(57, 90), 999
		);
		assertTrue(scrolledTooHigh.scrollable());
		assertTrue(scrolledTooHigh.maxScrollOffset() > 0);
		assertEquals(scrolledTooHigh.maxScrollOffset(), scrolledTooHigh.scrollOffset());

		TooltipLayout.Result negativeScroll = TooltipLayout.compute(
				480, 220, 100, 50, 150, 40,
				140, 100, Collections.nCopies(57, 90), -5
		);
		assertEquals(0, negativeScroll.scrollOffset());
	}
}
