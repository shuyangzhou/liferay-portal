/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.source.formatter.check.util.JavaSourceUtil;

import java.io.IOException;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaSizedHashCollectionCheck extends BaseFileCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
			String fileName, String absolutePath, String content)
		throws IOException {

		if (!fileName.endsWith(".java") ||
			absolutePath.contains("/workspaces/")) {

			return content;
		}

		Matcher matcher = _constructorPattern.matcher(content);

		if (!matcher.find() || _isBelowJava19(absolutePath)) {
			return content;
		}

		String strippedContent = _stripCommentsAndLiterals(content);

		matcher = _constructorPattern.matcher(strippedContent);

		StringBundler sb = new StringBundler();
		int index = 0;

		while (matcher.find()) {
			int openParenthesisIndex = matcher.end() - 1;

			int closeParenthesisIndex = _getCloseParenthesisIndex(
				strippedContent, openParenthesisIndex);

			if (closeParenthesisIndex == -1) {
				continue;
			}

			List<String> arguments = JavaSourceUtil.splitParameters(
				strippedContent.substring(
					openParenthesisIndex + 1, closeParenthesisIndex));

			if ((arguments.size() != 1) ||
				_isAnonymousClass(strippedContent, closeParenthesisIndex)) {

				continue;
			}

			String argument = arguments.get(0);

			Matcher entryCountMatcher = _entryCountPattern.matcher(argument);

			boolean entryCount = entryCountMatcher.matches();

			String className = matcher.group(1);
			String typeArguments = StringUtil.trim(matcher.group(2));

			if (entryCount && typeArguments.isEmpty()) {
				sb.append(content.substring(index, matcher.start()));
				sb.append(className);
				sb.append(".new");
				sb.append(className);
				sb.append("(");

				index = openParenthesisIndex + 1;

				continue;
			}

			Matcher capacityFormulaMatcher = _capacityFormulaPattern.matcher(
				argument);

			if (!entryCount && !capacityFormulaMatcher.matches()) {
				continue;
			}

			addMessage(
				fileName,
				StringBundler.concat(
					"Use '", className, ".new", className,
					"(int)' and pass the entry count"),
				getLineNumber(content, matcher.start()));
		}

		if (index == 0) {
			return content;
		}

		sb.append(content.substring(index));

		return sb.toString();
	}

	private int _getCloseParenthesisIndex(
		String content, int openParenthesisIndex) {

		int level = 0;

		for (int i = openParenthesisIndex; i < content.length(); i++) {
			char c = content.charAt(i);

			if (c == CharPool.OPEN_PARENTHESIS) {
				level++;
			}
			else if (c == CharPool.CLOSE_PARENTHESIS) {
				level--;

				if (level == 0) {
					return i;
				}
			}
		}

		return -1;
	}

	private boolean _isAnonymousClass(
		String content, int closeParenthesisIndex) {

		for (int i = closeParenthesisIndex + 1; i < content.length(); i++) {
			char c = content.charAt(i);

			if (Character.isWhitespace(c)) {
				continue;
			}

			if (c == CharPool.OPEN_CURLY_BRACE) {
				return true;
			}

			return false;
		}

		return false;
	}

	private boolean _isBelowJava19(String absolutePath) throws IOException {
		String buildGradleContent = getBuildGradleContent(absolutePath);

		if (buildGradleContent == null) {
			return false;
		}

		Matcher matcher = _sourceCompatibilityPattern.matcher(
			buildGradleContent);

		return matcher.find();
	}

	private void _strip(char[] chars, int index) {
		if (chars[index] != CharPool.NEW_LINE) {
			chars[index] = CharPool.SPACE;
		}
	}

	private String _stripCommentsAndLiterals(String content) {
		char[] chars = content.toCharArray();
		int i = 0;

		while (i < chars.length) {
			char c = chars[i];

			if ((c == CharPool.SLASH) && ((i + 1) < chars.length) &&
				(chars[i + 1] == CharPool.SLASH)) {

				while ((i < chars.length) && (chars[i] != CharPool.NEW_LINE)) {
					_strip(chars, i++);
				}
			}
			else if ((c == CharPool.SLASH) && ((i + 1) < chars.length) &&
					 (chars[i + 1] == CharPool.STAR)) {

				int end = content.indexOf("*/", i + 2);

				if (end == -1) {
					end = chars.length;
				}
				else {
					end += 2;
				}

				while (i < end) {
					_strip(chars, i++);
				}
			}
			else if ((c == CharPool.APOSTROPHE) || (c == CharPool.QUOTE)) {
				i++;

				while ((i < chars.length) && (chars[i] != c) &&
					   (chars[i] != CharPool.NEW_LINE)) {

					if ((chars[i] == CharPool.BACK_SLASH) &&
						((i + 1) < chars.length)) {

						_strip(chars, i++);
					}

					_strip(chars, i++);
				}

				i++;
			}
			else {
				i++;
			}
		}

		return new String(chars);
	}

	private static final String _ENTRY_COUNT_REGEX =
		"[\\w$]+(?:\\s*(?:\\.\\s*[\\w$]+|\\((?:[^()]++|\\([^()]*+\\))*+\\)|" +
			"\\[[^\\[\\]]*+\\]))*\\s*\\.\\s*(?:length(?:\\s*\\(\\s*\\))?|" +
				"size\\s*\\(\\s*\\))";

	private static final Pattern _capacityFormulaPattern = Pattern.compile(
		StringBundler.concat(
			"(?:(?:\\(\\s*int\\s*\\)\\s*)?(?:Math\\s*\\.\\s*ceil\\s*)?",
			"\\(\\s*)?(?:\\(\\s*(?:double|float)\\s*\\)\\s*)?",
			_ENTRY_COUNT_REGEX,
			"\\s*(?:\\*\\s*4\\s*/\\s*3|/\\s*0?\\.75[dDfF]?|",
			"\\*\\s*1\\.4[dDfF]?)(?:\\s*\\))?(?:\\s*\\+\\s*1)?"));
	private static final Pattern _constructorPattern = Pattern.compile(
		"(?<![\\w$.])new\\s+(HashMap|HashSet|LinkedHashMap|LinkedHashSet)" +
			"\\s*<([^()]*?)>\\s*\\(");
	private static final Pattern _entryCountPattern = Pattern.compile(
		_ENTRY_COUNT_REGEX);
	private static final Pattern _sourceCompatibilityPattern = Pattern.compile(
		"sourceCompatibility\\s*=\\s*(?:[\"'](?:1\\.\\d+|9|1[0-8])[\"']|" +
			"JavaVersion\\.VERSION_1_\\d+\\b)");

}