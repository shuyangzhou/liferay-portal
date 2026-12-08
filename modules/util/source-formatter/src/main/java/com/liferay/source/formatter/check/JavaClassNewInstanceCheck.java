/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.tools.ToolsUtil;
import com.liferay.source.formatter.check.util.JavaSourceUtil;

import java.io.IOException;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaClassNewInstanceCheck extends BaseFileCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
			String fileName, String absolutePath, String content)
		throws IOException {

		if (!fileName.endsWith(".java") ||
			!content.contains(".newInstance()") ||
			_isBelowJava9(absolutePath)) {

			return content;
		}

		boolean autoFixable = _isAutoFixable(absolutePath, content);
		boolean replaced = false;

		int x = -1;

		while (true) {
			x = content.indexOf(".newInstance()", x + 1);

			if (x == -1) {
				break;
			}

			if (ToolsUtil.isInsideQuotes(content, x) ||
				_isInsideComment(content, x)) {

				continue;
			}

			String receiver = _getClassReceiver(content, x);

			if (receiver == null) {
				continue;
			}

			int start = x - receiver.length();

			if (autoFixable &&
				_isReflectiveOperationExceptionHandled(content, start)) {

				content = StringBundler.concat(
					content.substring(0, start), "ReflectionUtil.newInstance(",
					receiver, ")", content.substring(x + 14));

				replaced = true;

				continue;
			}

			addMessage(
				fileName,
				"Use 'ReflectionUtil.newInstance(Class)' instead of " +
					"'Class.newInstance()'",
				getLineNumber(content, x));
		}

		if (replaced) {
			content = JavaSourceUtil.addImports(
				content, "com.liferay.petra.reflect.ReflectionUtil");
		}

		return content;
	}

	private String _getBlockHeader(String content, int openCurlyBracePos) {
		int level = 0;

		for (int i = openCurlyBracePos - 1; i >= 0; i--) {
			char c = content.charAt(i);

			if ((c != CharPool.CLOSE_CURLY_BRACE) &&
				(c != CharPool.CLOSE_PARENTHESIS) &&
				(c != CharPool.OPEN_CURLY_BRACE) &&
				(c != CharPool.OPEN_PARENTHESIS) && (c != CharPool.SEMICOLON)) {

				continue;
			}

			if (ToolsUtil.isInsideQuotes(content, i)) {
				continue;
			}

			if (c == CharPool.CLOSE_PARENTHESIS) {
				level++;
			}
			else if (c == CharPool.OPEN_PARENTHESIS) {
				level--;

				if (level < 0) {
					return StringUtil.trim(
						content.substring(i + 1, openCurlyBracePos));
				}
			}
			else if (level == 0) {
				return StringUtil.trim(
					content.substring(i + 1, openCurlyBracePos));
			}
		}

		return StringUtil.trim(content.substring(0, openCurlyBracePos));
	}

	private String _getClassReceiver(String content, int x) {
		if (content.charAt(x - 1) == CharPool.CLOSE_PARENTHESIS) {
			int y = _getOpenParenthesisPos(content, x - 1);

			if ((y == -1) || !content.startsWith("Class.forName", y - 13) ||
				_isIdentifierPart(content.charAt(y - 14))) {

				return null;
			}

			return content.substring(y - 13, x);
		}

		int start = x;

		while (_isIdentifierPart(content.charAt(start - 1))) {
			start--;
		}

		String receiver = content.substring(start, x);

		if (receiver.isEmpty() || receiver.startsWith(".")) {
			return null;
		}

		if (receiver.endsWith(".class")) {
			return receiver;
		}

		if (receiver.contains(".") ||
			!_isClassVariable(content, start, receiver)) {

			return null;
		}

		return receiver;
	}

	private int _getCloseCurlyBracePos(String content, int openCurlyBracePos) {
		int level = 0;

		for (int i = openCurlyBracePos; i < content.length(); i++) {
			char c = content.charAt(i);

			if (((c != CharPool.CLOSE_CURLY_BRACE) &&
				 (c != CharPool.OPEN_CURLY_BRACE)) ||
				ToolsUtil.isInsideQuotes(content, i)) {

				continue;
			}

			if (c == CharPool.OPEN_CURLY_BRACE) {
				level++;
			}
			else {
				level--;

				if (level == 0) {
					return i;
				}
			}
		}

		return -1;
	}

	private int _getOpenParenthesisPos(
		String content, int closeParenthesisPos) {

		int level = 0;

		for (int i = closeParenthesisPos; i >= 0; i--) {
			char c = content.charAt(i);

			if (((c != CharPool.CLOSE_PARENTHESIS) &&
				 (c != CharPool.OPEN_PARENTHESIS)) ||
				ToolsUtil.isInsideQuotes(content, i)) {

				continue;
			}

			if (c == CharPool.CLOSE_PARENTHESIS) {
				level++;
			}
			else {
				level--;

				if (level == 0) {
					return i;
				}
			}
		}

		return -1;
	}

	private String _getTypeName(String content, int end) {
		int i = end;

		while ((i > 0) && Character.isWhitespace(content.charAt(i - 1))) {
			i--;
		}

		int typeNameEnd = i;

		if ((i > 0) && (content.charAt(i - 1) == CharPool.GREATER_THAN)) {
			int level = 0;

			for (i = i - 1; i >= 0; i--) {
				char c = content.charAt(i);

				if (c == CharPool.GREATER_THAN) {
					level++;
				}
				else if (c == CharPool.LESS_THAN) {
					level--;

					if (level == 0) {
						break;
					}
				}
			}

			if (i < 0) {
				return null;
			}
		}

		while ((i > 0) && _isIdentifierPart(content.charAt(i - 1))) {
			i--;
		}

		return content.substring(i, typeNameEnd);
	}

	private boolean _hasCatchAll(String content, int openCurlyBracePos) {
		int x = _getCloseCurlyBracePos(content, openCurlyBracePos);

		while (x != -1) {
			String s = StringUtil.trimLeading(content.substring(x + 1));

			if (!s.startsWith("catch (")) {
				return false;
			}

			int y = content.indexOf("catch (", x);

			int z = content.indexOf(CharPool.CLOSE_PARENTHESIS, y);

			if (z == -1) {
				return false;
			}

			for (String exceptionTypeName :
					StringUtil.split(
						content.substring(y + 7, z), CharPool.PIPE)) {

				Matcher matcher = _typeNamePattern.matcher(exceptionTypeName);

				if (matcher.find() &&
					_catchAllExceptionTypeNames.contains(matcher.group())) {

					return true;
				}
			}

			x = content.indexOf(CharPool.OPEN_CURLY_BRACE, z);

			if (x == -1) {
				return false;
			}

			x = _getCloseCurlyBracePos(content, x);
		}

		return false;
	}

	private boolean _isAutoFixable(String absolutePath, String content)
		throws IOException {

		for (String importName : JavaSourceUtil.getImportNames(content)) {
			if (importName.endsWith(".ReflectionUtil") &&
				!importName.equals(
					"com.liferay.petra.reflect.ReflectionUtil")) {

				return false;
			}
		}

		if (absolutePath.contains("/src/testIntegration/") ||
			(!isModulesFile(absolutePath) &&
			 (absolutePath.contains("/portal-impl/") ||
			  absolutePath.contains("/portal-kernel/") ||
			  absolutePath.contains("/portal-test/")))) {

			return true;
		}

		String buildGradleContent = getBuildGradleContent(absolutePath);

		if ((buildGradleContent != null) &&
			(buildGradleContent.contains(":core:petra:petra-reflect") ||
			 buildGradleContent.contains(
				 "name: \"com.liferay.petra.reflect\""))) {

			return true;
		}

		return false;
	}

	private boolean _isBelowJava9(String absolutePath) throws IOException {
		String buildGradleContent = getBuildGradleContent(absolutePath);

		if (buildGradleContent == null) {
			return false;
		}

		Matcher matcher = _sourceCompatibilityPattern.matcher(
			buildGradleContent);

		return matcher.find();
	}

	private boolean _isClassVariable(
		String content, int pos, String variableName) {

		Pattern pattern = Pattern.compile(
			"\\s" + Pattern.quote(variableName) + "\\s*[;=),:]");

		Matcher matcher = pattern.matcher(content);

		String typeName = null;

		while (matcher.find()) {
			String curTypeName = _getTypeName(content, matcher.start() + 1);

			if ((curTypeName == null) || curTypeName.isEmpty() ||
				_keywords.contains(curTypeName)) {

				continue;
			}

			if ((typeName != null) && (matcher.start() > pos)) {
				break;
			}

			typeName = curTypeName;

			if (matcher.start() > pos) {
				break;
			}
		}

		if (typeName == null) {
			return false;
		}

		int index = typeName.indexOf(CharPool.LESS_THAN);

		if (index != -1) {
			typeName = typeName.substring(0, index);
		}

		if (typeName.equals("Class") || typeName.equals("java.lang.Class")) {
			return true;
		}

		return false;
	}

	private boolean _isControlBlockHeader(String header) {
		if (header.isEmpty() || header.endsWith("=") || header.endsWith("]")) {
			return true;
		}

		for (String keyword : _CONTROL_BLOCK_KEYWORDS) {
			if (header.equals(keyword) || header.startsWith(keyword + " ") ||
				header.startsWith(keyword + "(")) {

				return true;
			}
		}

		return false;
	}

	private boolean _isIdentifierPart(char c) {
		if (Character.isJavaIdentifierPart(c) || (c == CharPool.PERIOD)) {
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

	private boolean _isReflectiveOperationExceptionHandled(
		String content, int pos) {

		int statementStart = Math.max(
			content.lastIndexOf(CharPool.SEMICOLON, pos),
			Math.max(
				content.lastIndexOf(CharPool.CLOSE_CURLY_BRACE, pos),
				content.lastIndexOf(CharPool.OPEN_CURLY_BRACE, pos)));

		if (statementStart == -1) {
			return false;
		}

		String statement = content.substring(statementStart, pos);

		if (statement.contains("->")) {
			return false;
		}

		int level = 0;

		for (int i = pos - 1; i >= 0; i--) {
			char c = content.charAt(i);

			if (((c != CharPool.CLOSE_CURLY_BRACE) &&
				 (c != CharPool.OPEN_CURLY_BRACE)) ||
				ToolsUtil.isInsideQuotes(content, i)) {

				continue;
			}

			if (c == CharPool.CLOSE_CURLY_BRACE) {
				level++;

				continue;
			}

			if (level > 0) {
				level--;

				continue;
			}

			String header = _getBlockHeader(content, i);

			if (header.endsWith("->")) {
				return false;
			}

			if (header.equals("try") || header.startsWith("try (")) {
				if (_hasCatchAll(content, i)) {
					return true;
				}

				continue;
			}

			if (_isControlBlockHeader(header)) {
				continue;
			}

			Matcher matcher = _throwsPattern.matcher(header);

			if (!matcher.find()) {
				return false;
			}

			for (String exceptionTypeName :
					StringUtil.split(matcher.group(1))) {

				if (_catchAllExceptionTypeNames.contains(
						StringUtil.trim(exceptionTypeName))) {

					return true;
				}
			}

			return false;
		}

		return false;
	}

	private static final String[] _CONTROL_BLOCK_KEYWORDS = {
		"case", "catch", "default", "do", "else", "finally", "for", "if",
		"switch", "synchronized", "while"
	};

	private static final Set<String> _catchAllExceptionTypeNames =
		SetUtil.fromArray(
			"Exception", "ReflectiveOperationException", "Throwable",
			"java.lang.Exception", "java.lang.ReflectiveOperationException",
			"java.lang.Throwable");
	private static final Set<String> _keywords = SetUtil.fromArray(
		"assert", "case", "else", "new", "return", "throw", "yield");
	private static final Pattern _sourceCompatibilityPattern = Pattern.compile(
		"sourceCompatibility\\s*=\\s*(?:[\"']1\\.\\d+[\"']|" +
			"JavaVersion\\.VERSION_1_\\d+\\b)");
	private static final Pattern _throwsPattern = Pattern.compile(
		"\\)\\s*throws\\s+([\\w$.,\\s]+)$");
	private static final Pattern _typeNamePattern = Pattern.compile("[\\w$.]+");

}