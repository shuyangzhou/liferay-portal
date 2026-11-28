/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.StringBundler;
import com.liferay.source.formatter.parser.JavaTerm;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaReferenceCollectionCheck extends BaseJavaTermCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
		String fileName, String absolutePath, JavaTerm javaTerm,
		String fileContent) {

		String javaTermContent = javaTerm.getContent();

		if (javaTerm.isStatic() || !javaTerm.hasAnnotation("Reference") ||
			isExcludedPath(_REFERENCE_COLLECTION_EXCLUDES, absolutePath)) {

			return javaTermContent;
		}

		Matcher matcher = _collectionVariablePattern.matcher(javaTermContent);

		if (matcher.find()) {
			addMessage(
				fileName,
				StringBundler.concat(
					"Use \"ServiceTrackerList\" instead of \"@Reference\" on ",
					"collection field \"", javaTerm.getName(), "\""),
				javaTerm.getLineNumber());
		}

		return javaTermContent;
	}

	@Override
	protected String[] getCheckableJavaTermNames() {
		return new String[] {JAVA_VARIABLE};
	}

	private static final String _REFERENCE_COLLECTION_EXCLUDES =
		"reference.collection.excludes";

	private static final Pattern _collectionVariablePattern = Pattern.compile(
		"(\\A|\n)\\s*((final|private|protected|public|transient|volatile)" +
			"\\s+)*(java\\.util\\.)?(Collection|List|NavigableSet|Set|" +
				"SortedSet)(\\s*<.*>)?\\s+\\w+\\s*;\\s*\\Z",
		Pattern.DOTALL);

}