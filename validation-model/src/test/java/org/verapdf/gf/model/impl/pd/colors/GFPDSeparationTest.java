/*
 * This file is part of veraPDF Validation, a module of the veraPDF project.
 * Copyright (c) 2015-2026, veraPDF Consortium <info@verapdf.org>
 * All rights reserved.
 *
 * veraPDF Validation is free software: you can redistribute it and/or modify
 * it under the terms of either:
 *
 * The GNU General public license GPLv3+.
 * You should have received a copy of the GNU General Public License
 * along with veraPDF Validation as the LICENSE.GPL file in the root of the source
 * tree.  If not, see http://www.gnu.org/licenses/ or
 * https://www.gnu.org/licenses/gpl-3.0.en.html.
 *
 * The Mozilla Public License MPLv2+.
 * You should have received a copy of the Mozilla Public License along with
 * veraPDF Validation as the LICENSE.MPL file in the root of the source tree.
 * If a copy of the MPL was not distributed with this file, you can obtain one at
 * http://mozilla.org/MPL/2.0/.
 */
package org.verapdf.gf.model.impl.pd.colors;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.verapdf.as.ASAtom;
import org.verapdf.cos.COSArray;
import org.verapdf.cos.COSDictionary;
import org.verapdf.cos.COSName;
import org.verapdf.cos.COSObject;
import org.verapdf.gf.model.impl.containers.StaticContainers;
import org.verapdf.pd.colors.PDSeparation;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GFPDSeparationTest {

	private static final int NUMBER_OF_SEPARATIONS = 200;

	private int comparisons = 0;

	@Before
	@After
	public void clearContainers() {
		StaticContainers.clearAllContainers();
	}

	@Test
	public void equalSeparationsAreConsistent() {
		for (GFPDSeparation separation : separations(1, 1, 1)) {
			assertTrue(separation.getareTintAndAlternateConsistent());
		}
	}

	/**
	 * Whichever of them is asked first, and also if the different one is found after others were consistent.
	 */
	@Test
	public void oneDifferentSeparationMakesAllOfThemInconsistent() {
		for (int asked = 0; asked < 3; asked++) {
			StaticContainers.clearAllContainers();
			assertFalse(separations(1, 1, 2).get(asked).getareTintAndAlternateConsistent());
		}
		StaticContainers.clearAllContainers();
		assertTrue(separations(1, 1).get(1).getareTintAndAlternateConsistent());
		List<GFPDSeparation> different = separations(2);
		assertFalse(different.get(0).getareTintAndAlternateConsistent());
	}

	@Test
	public void eachSeparationIsComparedOnce() {
		int[] exponents = new int[NUMBER_OF_SEPARATIONS];
		for (GFPDSeparation separation : separations(exponents)) {
			assertTrue(separation.getareTintAndAlternateConsistent());
		}
		// Both sides of a comparison are read
		assertEquals(2 * (NUMBER_OF_SEPARATIONS - 1), comparisons);
	}

	private List<GFPDSeparation> separations(int... exponents) {
		List<GFPDSeparation> separations = new ArrayList<>();
		for (int exponent : exponents) {
			COSObject function = COSDictionary.construct();
			function.setIntegerKey(ASAtom.getASAtom("FunctionType"), 2);
			function.setIntegerKey(ASAtom.getASAtom("N"), exponent);
			COSObject colorSpace = COSArray.construct();
			colorSpace.add(COSName.construct(ASAtom.getASAtom("Separation")));
			colorSpace.add(COSName.construct(ASAtom.getASAtom("Spot")));
			colorSpace.add(COSName.construct(ASAtom.DEVICECMYK));
			colorSpace.add(function);
			separations.add(new GFPDSeparation(new PDSeparation(colorSpace) {
				@Override
				public COSObject getCosTintTransform() {
					comparisons++;
					return super.getCosTintTransform();
				}
			}));
		}
		return separations;
	}
}
