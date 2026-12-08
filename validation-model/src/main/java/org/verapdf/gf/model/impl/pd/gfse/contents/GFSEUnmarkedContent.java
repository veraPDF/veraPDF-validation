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
package org.verapdf.gf.model.impl.pd.gfse.contents;

import org.verapdf.as.ASAtom;
import org.verapdf.cos.COSObject;
import org.verapdf.gf.model.impl.operator.inlineimage.GFOp_EI;
import org.verapdf.gf.model.impl.operator.pathpaint.GFOpPathPaint;
import org.verapdf.gf.model.impl.operator.pathpaint.GFOp_n;
import org.verapdf.gf.model.impl.operator.shading.GFOp_sh;
import org.verapdf.gf.model.impl.operator.textshow.GFOpTextShow;
import org.verapdf.gf.model.impl.operator.xobject.GFOp_Do;
import org.verapdf.gf.model.impl.pd.images.GFPDXImage;
import org.verapdf.model.baselayer.Object;
import org.verapdf.model.operator.Operator;
import org.verapdf.model.pdlayer.PDXObject;
import org.verapdf.model.selayer.SEContentItem;
import org.verapdf.model.selayer.SEUnmarkedContent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author Maxim Plushchov
 */
public class GFSEUnmarkedContent extends GFSEGroupedContent implements SEUnmarkedContent {

    public static final String UNMARKED_CONTENT_TYPE = "SEUnmarkedContent";

    public GFSEUnmarkedContent(List<Operator> operators, COSObject parentStructElem, List<String> parentsTags, 
                               String defaultLang, boolean isSignature) {
        this(operators, parentStructElem, parentsTags, defaultLang, isSignature, (Integer)null);
    }

    public GFSEUnmarkedContent(List<Operator> operators, COSObject parentStructElem, List<String> parentsTags,
                               String defaultLang, boolean isSignature, int operatorIndexOffset) {
        this(operators, parentStructElem, parentsTags, defaultLang, isSignature,
                operatorIndexOffset >= 0 ? operatorIndexOffset : null);
    }

    public GFSEUnmarkedContent(List<Operator> operators, COSObject parentStructElem, List<String> parentsTags,
                               String defaultLang, boolean isSignature, Integer operatorIndexOffset) {
        super(UNMARKED_CONTENT_TYPE, operators, parentStructElem, parentsTags, defaultLang, isSignature,
                operatorIndexOffset, operatorIndexOffset);
    }

    @Override
    public List<? extends Object> getLinkedObjects(String link) {
        switch (link) {
            case CONTENT_ITEM:
                return this.getContentItem();
            default:
                return super.getLinkedObjects(link);
        }
    }

    private List<SEContentItem> getContentItem() {
        if (operators == null) {
            return Collections.emptyList();
        }
        List<SEContentItem> list = new ArrayList<>();
        for (int i = 0; i < operators.size(); i++) {
            Operator operator = operators.get(i);
            int operatorIndex = operatorIndexOffset != null ? operatorIndexOffset + i : -1;
            if (operator instanceof GFOpTextShow) {
                list.add(new GFSETextItem((GFOpTextShow)operator, this, operatorIndex));
            } else if (operator instanceof GFOp_sh) {
                list.add(new GFSEShadingItem((GFOp_sh)operator, this, operatorIndex));
            } else if (operator instanceof GFOpPathPaint && !(operator instanceof GFOp_n)) {
                list.add(new GFSELineArtItem((GFOpPathPaint)operator, this, operatorIndex));
            } else if (operator instanceof GFOp_EI) {
                list.add(new GFSEInlineImageItem((GFOp_EI)operator, this, operatorIndex));
            } else if (operator instanceof GFOp_Do) {
                PDXObject xObject = ((GFOp_Do)operator).getXObject();
                if (xObject != null && ASAtom.IMAGE.getValue().equals(xObject.getSubtype())) {
                    list.add(new GFSEImageXObjectItem((GFOp_Do)operator, (GFPDXImage)xObject, this, operatorIndex));
                }
            }
        }
        return Collections.unmodifiableList(list);
    }
}
