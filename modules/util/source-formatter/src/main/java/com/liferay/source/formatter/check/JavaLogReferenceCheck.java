/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.source.formatter.parser.JavaClass;
import com.liferay.source.formatter.parser.JavaTerm;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaLogReferenceCheck extends BaseJavaTermCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
		String fileName, String absolutePath, JavaTerm javaTerm,
		String fileContent) {

		JavaClass javaClass = (JavaClass)javaTerm;

		String javaClassContent = javaTerm.getContent();

		if (isSubrepository() || absolutePath.contains("/workspaces/") ||
			javaClass.isAnonymous() ||
			(javaClass.getParentJavaClass() != null)) {

			return javaClassContent;
		}

		JavaTerm methodJavaTerm = null;
		String variableName = null;

		for (JavaTerm childJavaTerm : javaClass.getChildJavaTerms()) {
			if (!childJavaTerm.isJavaMethod() ||
				!Objects.equals(childJavaTerm.getName(), "getLog")) {

				continue;
			}

			Matcher matcher = _getLogMethodPattern.matcher(
				childJavaTerm.getContent());

			if (matcher.matches()) {
				methodJavaTerm = childJavaTerm;
				variableName = matcher.group(1);

				break;
			}
		}

		if (methodJavaTerm == null) {
			return javaClassContent;
		}

		JavaTerm variableJavaTerm = null;

		for (JavaTerm childJavaTerm : javaClass.getChildJavaTerms()) {
			if (!childJavaTerm.isJavaVariable() ||
				!Objects.equals(childJavaTerm.getName(), variableName)) {

				continue;
			}

			Matcher matcher = _logVariablePattern.matcher(
				childJavaTerm.getContent());

			if (matcher.matches() &&
				Objects.equals(matcher.group(1), javaClass.getName())) {

				variableJavaTerm = childJavaTerm;
			}

			break;
		}

		if ((variableJavaTerm == null) ||
			!_isDerivedFromBaseClass(absolutePath, fileContent)) {

			return javaClassContent;
		}

		String methodContent = "\n" + methodJavaTerm.getContent();
		String variableContent = "\n" + variableJavaTerm.getContent();

		if (!javaClassContent.contains("\n" + methodContent) ||
			!javaClassContent.contains("\n" + variableContent)) {

			return javaClassContent;
		}

		javaClassContent = StringUtil.replaceFirst(
			javaClassContent, methodContent, StringPool.BLANK);

		if (_countOccurrences(fileContent, variableName) != 2) {
			return javaClassContent;
		}

		return StringUtil.replaceFirst(
			javaClassContent, variableContent, StringPool.BLANK);
	}

	@Override
	protected String[] getCheckableJavaTermNames() {
		return new String[] {JAVA_CLASS};
	}

	private int _countOccurrences(String content, String variableName) {
		Pattern pattern = Pattern.compile("\\b" + variableName + "\\b");

		Matcher matcher = pattern.matcher(content);

		int count = 0;

		while (matcher.find()) {
			count++;
		}

		return count;
	}

	private boolean _isDerivedFromBaseClass(
		String absolutePath, String content) {

		List<String> baseClassNames = getAttributeValues(
			_BASE_CLASS_NAMES_KEY, absolutePath);

		for (String baseClassName : baseClassNames) {
			if (isDerivedFrom(absolutePath, content, baseClassName)) {
				return true;
			}
		}

		return false;
	}

	private static final String _BASE_CLASS_NAMES_KEY = "baseClassNames";

	private static final Pattern _getLogMethodPattern = Pattern.compile(
		"\\s*@Override\\s+protected Log getLog\\(\\) \\{\\s*return (\\w+);" +
			"\\s*\\}\\s*");
	private static final Pattern _logVariablePattern = Pattern.compile(
		"\\s*private static final Log \\w+ = LogFactoryUtil\\.getLog\\(" +
			"\\s*(\\w+)\\.class\\);\\s*");

}