/*
 * This file is part of veraPDF WCAG Validation, a module of the veraPDF project.
 * Copyright (c) 2015-2026, veraPDF Consortium <info@verapdf.org>
 * All rights reserved.
 *
 * veraPDF WCAG Validation is free software: you can redistribute it and/or modify
 * it under the terms of either:
 *
 * The GNU General public license GPLv3+.
 * You should have received a copy of the GNU General Public License
 * along with veraPDF WCAG Validation as the LICENSE.GPL file in the root of the source
 * tree.  If not, see http://www.gnu.org/licenses/ or
 * https://www.gnu.org/licenses/gpl-3.0.en.html.
 *
 * The Mozilla Public License MPLv2+.
 * You should have received a copy of the Mozilla Public License along with
 * veraPDF WCAG Validation as the LICENSE.MPL file in the root of the source tree.
 * If a copy of the MPL was not distributed with this file, you can obtain one at
 * http://mozilla.org/MPL/2.0/.
 */
package org.verapdf.gf.model.impl.sa.structelems;

import org.verapdf.gf.model.impl.sa.GFSAStructElem;
import org.verapdf.model.salayer.SAL;
import org.verapdf.pd.structure.PDStructElem;
import org.verapdf.tools.AttributeHelper;
import org.verapdf.tools.TaggedPDFConstants;
import org.verapdf.wcag.algorithms.semanticalgorithms.utils.ListUtils;

public class GFSAL extends GFSAStructElem implements SAL {

    public static final String L_STRUCTURE_ELEMENT_TYPE = "SAL";

    public GFSAL(PDStructElem structElemDictionary, String parentStandardTags) {
        super(structElemDictionary, TaggedPDFConstants.L, L_STRUCTURE_ELEMENT_TYPE, parentStandardTags);
    }

    @Override
    public String getListNumbering() {
        return AttributeHelper.getListNumberingWithoutDefault(structElemDictionary.getObject());
    }

    @Override
    public Boolean getisOrderedList() {
        return ListUtils.isOrderedList(this.getNode());
    }
}
