/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.source.formatter.BNDSettings;
import com.liferay.source.formatter.check.util.BNDSourceUtil;
import com.liferay.source.formatter.parser.JavaClass;
import com.liferay.source.formatter.parser.JavaTerm;

import java.io.IOException;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaServletContextReferenceCheck extends BaseJavaTermCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
			String fileName, String absolutePath, JavaTerm javaTerm,
			String fileContent)
		throws IOException {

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
				!Objects.equals(childJavaTerm.getName(), "getServletContext")) {

				continue;
			}

			Matcher matcher = _getServletContextMethodPattern.matcher(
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

		String bundleSymbolicName = null;
		JavaTerm variableJavaTerm = null;

		for (JavaTerm childJavaTerm : javaClass.getChildJavaTerms()) {
			if (!childJavaTerm.isJavaVariable() ||
				!Objects.equals(childJavaTerm.getName(), variableName)) {

				continue;
			}

			Matcher matcher = _servletContextVariablePattern.matcher(
				childJavaTerm.getContent());

			if (matcher.matches()) {
				bundleSymbolicName = matcher.group(1);
				variableJavaTerm = childJavaTerm;
			}

			break;
		}

		if ((variableJavaTerm == null) ||
			!Objects.equals(
				bundleSymbolicName, _getBundleSymbolicName(fileName)) ||
			!_isDerivedFromBaseClass(absolutePath, fileContent) ||
			(_countOccurrences(fileContent, variableName) != 2)) {

			return javaClassContent;
		}

		String methodContent = "\n\n" + methodJavaTerm.getContent();
		String variableContent = "\n\n" + variableJavaTerm.getContent();

		if (!javaClassContent.contains(methodContent) ||
			!javaClassContent.contains(variableContent)) {

			return javaClassContent;
		}

		javaClassContent = StringUtil.replaceFirst(
			javaClassContent, methodContent, StringPool.BLANK);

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

	private String _getBundleSymbolicName(String fileName) throws IOException {
		BNDSettings bndSettings = getBNDSettings(fileName);

		if (bndSettings == null) {
			return null;
		}

		return BNDSourceUtil.getDefinitionValue(
			bndSettings.getContent(), "Bundle-SymbolicName");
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

	private static final Pattern _getServletContextMethodPattern =
		Pattern.compile(
			"\\s*@Override\\s+(?:protected|public) ServletContext " +
				"getServletContext\\(\\) \\{\\s*return (\\w+);\\s*\\}\\s*");
	private static final Pattern _servletContextVariablePattern =
		Pattern.compile(
			"\\s*@Reference\\(\\s*target = \"\\(osgi\\.web\\.symbolicname=" +
				"([^\"()]+)\\)\"(?:,\\s*unbind = \"-\")?\\s*\\)\\s+" +
					"private ServletContext \\w+;\\s*");

}