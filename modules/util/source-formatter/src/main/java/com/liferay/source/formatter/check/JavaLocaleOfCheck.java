/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.tools.ToolsUtil;
import com.liferay.source.formatter.check.util.JavaSourceUtil;

import java.io.IOException;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaLocaleOfCheck extends BaseFileCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
			String fileName, String absolutePath, String content)
		throws IOException {

		if (!content.contains("Locale")) {
			return content;
		}

		Matcher matcher = _newLocalePattern.matcher(content);

		if (!matcher.find() || _isBelowJava19(absolutePath)) {
			return content;
		}

		List<String> importNames = JavaSourceUtil.getImportNames(content);

		boolean javaUtilLocaleImported = importNames.contains(
			"java.util.Locale");

		int x = 0;

		while (matcher.find(x)) {
			String className = matcher.group(3);
			int start = matcher.start(2);

			if ((className.equals("Locale") && !javaUtilLocaleImported) ||
				ToolsUtil.isInsideQuotes(content, start) ||
				_isInsideComment(content, start) ||
				_isComparedByIdentity(content, matcher.group(1)) ||
				_isIdentityOperand(content, start)) {

				x = matcher.end();

				continue;
			}

			content = StringBundler.concat(
				content.substring(0, start), className, ".of(",
				content.substring(matcher.end(2)));

			x = start + className.length() + 4;

			matcher = _newLocalePattern.matcher(content);
		}

		return content;
	}

	private boolean _isBelowJava19(String absolutePath) throws IOException {
		String buildGradleContent = getBuildGradleContent(absolutePath);

		if (buildGradleContent == null) {
			return false;
		}

		Matcher matcher = _javaVersionPattern.matcher(buildGradleContent);

		while (matcher.find()) {
			if (GetterUtil.getInteger(matcher.group(1)) < 19) {
				return true;
			}
		}

		return false;
	}

	private boolean _isComparedByIdentity(String content, String variableName) {
		if (variableName == null) {
			return false;
		}

		String quotedVariableName = Pattern.quote(variableName);

		Pattern pattern = Pattern.compile(
			StringBundler.concat(
				"(?<![\\w$])", quotedVariableName, "\\s*[!=]=\\s*([\\w$]*)|",
				"([\\w$]*)\\s*[!=]=\\s*", quotedVariableName, "(?![\\w$])"));

		Matcher matcher = pattern.matcher(content);

		while (matcher.find()) {
			String operand = matcher.group(1);

			if (operand == null) {
				operand = matcher.group(2);
			}

			if (!operand.equals("null")) {
				return true;
			}
		}

		return false;
	}

	private boolean _isIdentityOperand(String content, int start) {
		int x = start - 1;

		while ((x > 0) && Character.isWhitespace(content.charAt(x))) {
			x--;
		}

		if (content.startsWith("==", x - 1) ||
			content.startsWith("!=", x - 1)) {

			return true;
		}

		String methodCall = JavaSourceUtil.getMethodCall(content, start);

		x = start + methodCall.length();

		while ((x < content.length()) &&
			   Character.isWhitespace(content.charAt(x))) {

			x++;
		}

		if (content.startsWith("==", x) || content.startsWith("!=", x)) {
			return true;
		}

		return false;
	}

	private boolean _isInsideComment(String content, int pos) {
		int lineStart = content.lastIndexOf(CharPool.NEW_LINE, pos) + 1;

		String linePrefix = StringUtil.trim(content.substring(lineStart, pos));

		if (linePrefix.startsWith("*") || linePrefix.startsWith("/*") ||
			linePrefix.contains("//")) {

			return true;
		}

		return false;
	}

	private static final Pattern _javaVersionPattern = Pattern.compile(
		"(?:source|target)Compatibility\\s*=\\s*" +
			"(?:JavaVersion\\.VERSION_|[\"']?)(?:1[._])?(\\d+)");
	private static final Pattern _newLocalePattern = Pattern.compile(
		"(?:([\\w$]+)\\s*=\\s*)?" +
			"(\\bnew\\s+((?:java\\.util\\.)?Locale)\\s*\\()");

}