/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.tools.ToolsUtil;

import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaStringBytesReaderCheck extends BaseFileCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
		String fileName, String absolutePath, String content) {

		if (!content.contains("ByteArrayInputStream(")) {
			return content;
		}

		Matcher matcher = _byteArrayInputStreamPattern.matcher(content);

		while (matcher.find()) {
			if (ToolsUtil.isInsideQuotes(content, matcher.start())) {
				continue;
			}

			int index = _getClosingParenthesisIndex(content, matcher.end());

			if (index == -1) {
				continue;
			}

			String argument = content.substring(matcher.end(), index);

			if (!_isStringBytes(
					argument.trim(), content, fileName, matcher.start())) {

				continue;
			}

			String consumer = _getConsumer(
				content, index + 1, fileName, matcher.start());

			if (consumer == null) {
				continue;
			}

			addMessage(
				fileName,
				StringBundler.concat(
					"Pass the String to \"", consumer,
					"\" through a Reader or its String overload instead of ",
					"wrapping its bytes in an InputStream"),
				getLineNumber(content, matcher.start()));
		}

		return content;
	}

	private int _getArgumentsCount(String arguments) {
		int count = 1;
		int level = 0;

		for (int i = 0; i < arguments.length(); i++) {
			char c = arguments.charAt(i);

			if ((c == '(') || (c == '[') || (c == '{')) {
				level++;
			}
			else if ((c == ')') || (c == ']') || (c == '}')) {
				level--;
			}
			else if ((c == ',') && (level == 0) &&
					 !ToolsUtil.isInsideQuotes(arguments, i)) {

				count++;
			}
		}

		return count;
	}

	private int _getClosingParenthesisIndex(String content, int start) {
		int level = 1;

		for (int i = start; i < content.length(); i++) {
			char c = content.charAt(i);

			if (c == '(') {
				level++;
			}
			else if (c == ')') {
				level--;

				if (level == 0) {
					return i;
				}
			}
		}

		return -1;
	}

	private String _getConsumer(
		String content, int end, String fileName, int start) {

		Matcher matcher = _assignedVariablePattern.matcher(
			content.substring(Math.max(0, start - 200), start));

		if (matcher.find()) {
			Pattern pattern = Pattern.compile("\\b" + matcher.group(1) + "\\b");

			matcher = pattern.matcher(content);

			if (!matcher.find(end)) {
				return null;
			}

			start = matcher.start();
		}

		int openParenthesisIndex = _getOpenParenthesisIndex(content, start);

		if (openParenthesisIndex == -1) {
			return null;
		}

		matcher = _callNamePattern.matcher(
			content.substring(
				Math.max(0, openParenthesisIndex - 200), openParenthesisIndex));

		if (!matcher.find()) {
			return null;
		}

		int closingParenthesisIndex = _getClosingParenthesisIndex(
			content, openParenthesisIndex + 1);

		if (closingParenthesisIndex == -1) {
			return null;
		}

		String callName = matcher.group(1);

		if (_isConsumer(
				_getArgumentsCount(
					content.substring(
						openParenthesisIndex + 1, closingParenthesisIndex)),
				callName, content, fileName)) {

			return callName;
		}

		return null;
	}

	private int _getOpenParenthesisIndex(String content, int start) {
		int level = 0;

		for (int i = start - 1; i >= 0; i--) {
			char c = content.charAt(i);

			if (c == ')') {
				level++;
			}
			else if (c == '(') {
				if (level == 0) {
					return i;
				}

				level--;
			}
			else if ((level == 0) && ((c == ';') || (c == '{') || (c == '}'))) {
				return -1;
			}
		}

		return -1;
	}

	private boolean _isConsumer(
		int argumentsCount, String callName, String content, String fileName) {

		if (callName.startsWith("new ")) {
			String typeName = StringUtil.trim(callName.substring(4));

			return _consumerNames.contains(
				StringBundler.concat(typeName, "#", argumentsCount));
		}

		int index = callName.lastIndexOf('.');

		if (index == -1) {
			return false;
		}

		String receiver = callName.substring(0, index);

		if (receiver.startsWith("this.")) {
			receiver = receiver.substring(5);
		}

		index = receiver.lastIndexOf('.');

		if (index != -1) {
			receiver = receiver.substring(index + 1);
		}

		String typeName = receiver;

		if (!Character.isUpperCase(receiver.charAt(0))) {
			typeName = getVariableTypeName(
				content, null, content, fileName, receiver);
		}

		return _consumerNames.contains(
			StringBundler.concat(
				typeName, ".",
				callName.substring(callName.lastIndexOf('.') + 1), "#",
				argumentsCount));
	}

	private boolean _isStringBytes(
		String argument, String content, String fileName, int start) {

		Matcher matcher = _getBytesPattern.matcher(argument);

		if (matcher.matches()) {
			String receiver = matcher.group(1);

			if (receiver.startsWith("\"")) {
				return true;
			}

			if (receiver.endsWith(")")) {
				return !Character.isUpperCase(receiver.charAt(0));
			}

			Matcher classNameMatcher = _classNamePattern.matcher(receiver);

			if (classNameMatcher.matches()) {
				return false;
			}

			String typeName = getVariableTypeName(
				content, null, content, fileName, receiver);

			if ((typeName == null) || Objects.equals(typeName, "String")) {
				return true;
			}

			return false;
		}

		Matcher variableNameMatcher = _variableNamePattern.matcher(argument);

		if (!variableNameMatcher.matches()) {
			return false;
		}

		Pattern pattern = Pattern.compile(
			"\\bbyte\\[\\]\\s+" + argument + "\\s*=\\s*([^;]+);");

		matcher = pattern.matcher(content.substring(0, start));

		String initializer = null;

		while (matcher.find()) {
			initializer = matcher.group(1);
		}

		if (initializer == null) {
			return false;
		}

		return _isStringBytes(initializer.trim(), content, fileName, start);
	}

	private static final Pattern _assignedVariablePattern = Pattern.compile(
		"\\b(\\w+)\\s*=\\s*$");
	private static final Pattern _byteArrayInputStreamPattern = Pattern.compile(
		"new\\s+(?:[\\w.]+\\.)?(?:Unsync)?ByteArrayInputStream\\(");
	private static final Pattern _callNamePattern = Pattern.compile(
		"((?:new\\s+)?[\\w$]+(?:\\.[\\w$]+)*)\\s*$");
	private static final Pattern _classNamePattern = Pattern.compile(
		"(?:\\w+\\.)*[A-Z]\\w*[a-z]\\w*");
	private static final Set<String> _consumerNames = SetUtil.fromArray(
		"InputSource#1", "Jalopy.setInput#2", "Json.createParser#1",
		"Json.createReader#1", "JsonProvider.createParser#1",
		"JsonProvider.createReader#1", "PortletResponseUtil.write#2",
		"PropertiesUtil.load#2", "SAXReader.read#1", "SAXReader.read#2",
		"SAXReaderUtil.read#1", "SAXReaderUtil.read#2", "StreamSource#1",
		"StreamSource#2", "UnsecureSAXReaderUtil.read#1",
		"UnsecureSAXReaderUtil.read#2", "WorkflowModelParser.parse#1",
		"WorkflowModelParser.parse#2");
	private static final Pattern _getBytesPattern = Pattern.compile(
		"(\"(?:[^\"\\\\]|\\\\.)*\"|[\\w$.]+(?:\\(\\))?)\\." +
			"getBytes\\([^()]*\\)");
	private static final Pattern _variableNamePattern = Pattern.compile(
		"[a-z_]\\w*");

}