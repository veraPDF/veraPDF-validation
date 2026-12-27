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
package org.verapdf.gf.model.tools;

import org.junit.Test;
import org.verapdf.cos.COSDictionary;
import org.verapdf.cos.COSKey;
import org.verapdf.gf.model.impl.containers.StaticContainers;
import org.verapdf.pd.PDDocument;
import org.verapdf.pd.PDPage;
import org.verapdf.pd.PDResources;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

/**
 * The documents are built in the tests. Object 1 0 R is the catalog, 2 0 R the page tree, 3 0 R the first page.
 */
public class FileSpecificationKeysHelperTest {

	private static final String FILE_SPECIFICATION = "<< /Type /Filespec /F (a.txt) /UF (a.txt) >>";

	@Test
	public void directType3FontUsingTheResourcesItIsListedIn() throws IOException {
		assertEquals(keys(6), collectKeys(pdf(1,
				page("4 0 R"),
				"<< /Font << /F1 " + type3Font("4 0 R") + " >> /XObject << /X1 5 0 R >> >>",
				form("/AF [6 0 R]"),
				FILE_SPECIFICATION)));
	}

	@Test
	public void indirectType3FontUsingTheResourcesItIsListedIn() throws IOException {
		assertEquals(keys(7), collectKeys(pdf(1,
				page("4 0 R"),
				"<< /Font << /F1 5 0 R >> /XObject << /X1 6 0 R >> >>",
				type3Font("4 0 R"),
				form("/AF [7 0 R]"),
				FILE_SPECIFICATION)));
	}

	/**
	 * The resources of the font are a direct object without a key, the cycle runs through the font names in 5 0 R.
	 */
	@Test
	public void directResourcesInTheCycle() throws IOException {
		assertEquals(keys(7), collectKeys(pdf(1,
				page("4 0 R"),
				"<< /Font 5 0 R >>",
				"<< /F1 " + type3Font("<< /Font 5 0 R /XObject << /X1 6 0 R >> >>") + " >>",
				form("/AF [7 0 R]"),
				FILE_SPECIFICATION)));
	}

	@Test
	public void cycleThroughFontAndForm() throws IOException {
		assertEquals(keys(7), collectKeys(pdf(1,
				page("4 0 R"),
				"<< /Font << /F1 " + type3Font("5 0 R") + " >> >>",
				"<< /XObject << /X1 6 0 R >> >>",
				form("/Resources 4 0 R /AF [7 0 R]"),
				FILE_SPECIFICATION)));
	}

	@Test
	public void cycleThroughFontPatternAndGraphicsState() throws IOException {
		assertEquals(keys(7), collectKeys(pdf(1,
				page("4 0 R"),
				"<< /Font << /F1 " + type3Font("5 0 R") + " >> >>",
				"<< /Pattern << /P1 " + shadingPattern("<< /Type /ExtGState /Font [" + type3Font("4 0 R") + " 1] >>")
						+ " >> /XObject << /X1 6 0 R >> >>",
				form("/AF [7 0 R]"),
				FILE_SPECIFICATION)));
	}

	/**
	 * The first associated file is reachable only through both fonts of the cycle, the second one is on the next page.
	 */
	@Test
	public void associatedFilesBehindTheCycleAreFound() throws IOException {
		assertEquals(keys(9, 10), collectKeys(pdf(2,
				page("5 0 R"),
				page("<< /XObject << /X1 8 0 R >> >>"),
				"<< /Font << /F1 " + type3Font("6 0 R") + " >> >>",
				"<< /Font << /F1 " + type3Font("5 0 R") + " /F2 " + type3Font("<< /XObject << /X1 7 0 R >> >>") + " >> >>",
				form("/AF [9 0 R]"),
				form("/AF [10 0 R]"),
				FILE_SPECIFICATION,
				FILE_SPECIFICATION)));
	}

	@Test
	public void masksAndAlternatesOfAnImage() throws IOException {
		assertEquals(keys(9, 10, 11), collectKeys(pdf(1,
				page("<< /XObject << /X1 4 0 R /X2 5 0 R >> >>"),
				image("/Mask 6 0 R"),
				image("/SMask 7 0 R /Alternates [<< /Image 8 0 R >>]"),
				image("/AF [9 0 R]"),
				image("/AF [10 0 R]"),
				image("/AF [11 0 R]"),
				FILE_SPECIFICATION,
				FILE_SPECIFICATION,
				FILE_SPECIFICATION)));
	}

	@Test
	public void alternateWithoutAnImage() throws IOException {
		assertEquals(keys(6), collectKeys(pdf(1,
				page("<< /XObject << /X1 4 0 R /X2 5 0 R >> >>"),
				image("/Alternates [<< /Image null >>]"),
				image("/AF [6 0 R]"),
				FILE_SPECIFICATION)));
	}

	/**
	 * Without a cycle: resources shared by two pages, and the direct resources of 6 0 R and 7 0 R. These are equal down to
	 * the content of the forms and file specifications they refer to, but lead to different associated files.
	 */
	@Test
	public void sharedAndEqualResources() throws IOException {
		assertEquals(keys(10, 11), collectKeys(pdf(2,
				page("5 0 R"),
				page("5 0 R"),
				"<< /XObject << /X1 6 0 R /X2 7 0 R >> >>",
				form("/Resources << /XObject << /X1 8 0 R >> >>"),
				form("/Resources << /XObject << /X1 9 0 R >> >>"),
				form("/AF [10 0 R]"),
				form("/AF [11 0 R]"),
				FILE_SPECIFICATION,
				FILE_SPECIFICATION)));
	}

	/**
	 * The second document is processed completely on another thread while the first one is still being processed. In
	 * both of them 5 0 R is a form, with a different associated file each.
	 */
	@Test
	public void documentsProcessedAtTheSameTimeDoNotShareState() throws IOException {
		AtomicReference<Set<COSKey>> secondKeys = new AtomicReference<>();
		ExecutorService otherThread = Executors.newSingleThreadExecutor();
		try {
			Set<COSKey> firstKeys = collectKeys(formWithAssociatedFile(6), () -> {
				try {
					secondKeys.set(otherThread.submit(() -> collectKeys(formWithAssociatedFile(7))).get(30, TimeUnit.SECONDS));
				} catch (Exception e) {
					throw new IllegalStateException(e);
				}
			});
			assertEquals(keys(6), firstKeys);
			assertEquals(keys(7), secondKeys.get());
		} finally {
			otherThread.shutdownNow();
		}
	}

	@Test
	public void failureInOneDocumentDoesNotAffectTheNextOne() throws IOException {
		assertThrows(IllegalStateException.class, () -> collectKeys(formWithAssociatedFile(6), () -> {
			throw new IllegalStateException();
		}));
		assertEquals(keys(7), collectKeys(formWithAssociatedFile(7)));
	}

	private static byte[] formWithAssociatedFile(int fileSpecification) {
		return pdf(1,
				page("4 0 R"),
				"<< /XObject << /X1 5 0 R >> >>",
				form("/AF [" + fileSpecification + " 0 R]"),
				FILE_SPECIFICATION,
				FILE_SPECIFICATION);
	}

	private static Set<COSKey> collectKeys(byte[] file) throws IOException {
		return collectKeys(file, null);
	}

	/**
	 * @param afterLastPage is run after the last page has been processed and before the processing ends
	 */
	private static Set<COSKey> collectKeys(byte[] file, Runnable afterLastPage) throws IOException {
		StaticContainers.clearAllContainers();
		TestDocument document = new TestDocument(new ByteArrayInputStream(file));
		try {
			document.afterLastPage = afterLastPage;
			FileSpecificationKeysHelper.registerFileSpecificationKeys(document.getDocument());
			return new HashSet<>(StaticContainers.getFileSpecificationKeys());
		} finally {
			document.close();
			StaticContainers.clearAllContainers();
		}
	}

	private static Set<COSKey> keys(int... numbers) {
		Set<COSKey> keys = new HashSet<>();
		for (int number : numbers) {
			keys.add(new COSKey(number));
		}
		return keys;
	}

	private static String page(String resources) {
		return "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 100 100] /Resources " + resources + " >>";
	}

	private static String type3Font(String resources) {
		return "<< /Type /Font /Subtype /Type3 /FontBBox [0 0 1 1] /FontMatrix [1 0 0 1 0 0] /CharProcs << >>"
				+ " /Encoding << /Type /Encoding /Differences [] >> /FirstChar 0 /LastChar 0 /Widths [0] /Resources "
				+ resources + " >>";
	}

	private static String shadingPattern(String extGState) {
		return "<< /Type /Pattern /PatternType 2 /Shading << /ShadingType 2 /ColorSpace /DeviceGray /Coords [0 0 1 1]"
				+ " /Function << /FunctionType 2 /Domain [0 1] /N 1 >> >> /ExtGState " + extGState + " >>";
	}

	private static String form(String entries) {
		return "<< /Type /XObject /Subtype /Form /BBox [0 0 1 1] /Length 0 " + entries + " >>\nstream\n\nendstream";
	}

	private static String image(String entries) {
		return "<< /Type /XObject /Subtype /Image /Width 1 /Height 1 /BitsPerComponent 8 /ColorSpace /DeviceGray"
				+ " /Length 1 " + entries + " >>\nstream\n0\nendstream";
	}

	/**
	 * @param objects the objects from 3 0 R on, the pages first
	 */
	private static byte[] pdf(int numberOfPages, String... objects) {
		StringBuilder kids = new StringBuilder();
		for (int i = 0; i < numberOfPages; i++) {
			kids.append(3 + i).append(" 0 R ");
		}
		StringBuilder file = new StringBuilder("%PDF-1.7\n");
		StringBuilder xref = new StringBuilder("xref\n0 " + (objects.length + 3) + "\n0000000000 65535 f \n");
		appendObject(file, xref, 1, "<< /Type /Catalog /Pages 2 0 R >>");
		appendObject(file, xref, 2, "<< /Type /Pages /Kids [" + kids + "] /Count " + numberOfPages + " >>");
		for (int i = 0; i < objects.length; i++) {
			appendObject(file, xref, 3 + i, objects[i]);
		}
		int startXref = file.length();
		file.append(xref).append("trailer\n<< /Size ").append(objects.length + 3).append(" /Root 1 0 R >>\nstartxref\n")
				.append(startXref).append("\n%%EOF\n");
		return file.toString().getBytes(StandardCharsets.US_ASCII);
	}

	private static void appendObject(StringBuilder file, StringBuilder xref, int number, String object) {
		xref.append(String.format(Locale.ROOT, "%010d 00000 n \n", file.length()));
		file.append(number).append(" 0 obj\n").append(object).append("\nendobj\n");
	}

	private static class TestDocument extends PDDocument {

		private Runnable afterLastPage;

		private TestDocument(InputStream file) throws IOException {
			super(file);
		}

		@Override
		public List<PDPage> getPages() {
			List<PDPage> pages = super.getPages();
			if (afterLastPage != null) {
				pages.add(new PDPage(COSDictionary.construct()) {
					@Override
					public PDResources getResources() {
						afterLastPage.run();
						return null;
					}
				});
			}
			return pages;
		}
	}
}
