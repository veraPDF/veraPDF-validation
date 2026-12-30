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
package org.verapdf.gf.model.impl.pd.font;

import org.junit.Test;
import org.verapdf.as.ASAtom;
import org.verapdf.cos.COSDictionary;
import org.verapdf.cos.COSObject;
import org.verapdf.gf.model.factory.operators.RenderingMode;
import org.verapdf.pd.font.truetype.PDTrueTypeFont;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;

public class GFPDFontTest {

	/**
	 * The validator checks one object for each id. If a font first used for invisible text had the id of the same font
	 * used for visible text, nobody would notice that its program is missing.
	 */
	@Test
	public void aFontHasAnIdForEachRenderingMode() {
		PDTrueTypeFont font = font();
		Set<String> ids = new HashSet<>();
		for (RenderingMode mode : RenderingMode.values()) {
			ids.add(id(font, mode));
			assertEquals(id(font, mode), id(font, mode));
		}
		assertEquals(RenderingMode.values().length, ids.size());
	}

	private static String id(PDTrueTypeFont font, RenderingMode mode) {
		return new GFPDTrueTypeFont(font, mode, "F1").getID();
	}

	private static PDTrueTypeFont font() {
		COSObject dictionary = COSDictionary.construct();
		dictionary.setNameKey(ASAtom.TYPE, ASAtom.FONT);
		dictionary.setNameKey(ASAtom.SUBTYPE, ASAtom.TRUE_TYPE);
		dictionary.setNameKey(ASAtom.BASE_FONT, ASAtom.getASAtom("Arial"));
		return new PDTrueTypeFont((COSDictionary) dictionary.getDirectBase());
	}
}
