/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.tools.ToolsUtil;
import com.liferay.source.formatter.check.util.JavaSourceUtil;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaServiceTrackerFactoryRawClassCheck extends BaseFileCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
		String fileName, String absolutePath, String content) {

		Matcher matcher = _resultDoubleCastPattern.matcher(content);

		while (matcher.find()) {
			if (ToolsUtil.isInsideQuotes(content, matcher.start()) ||
				!_isFactoryMethod(matcher.group(4), matcher.group(5)) ||
				!_isAssignedToCastType(
					matcher.start(), matcher.group(2), content,
					matcher.group(3))) {

				continue;
			}

			return content.substring(0, matcher.start(1)) +
				content.substring(matcher.end(1));
		}

		if (!content.contains("(Class<?>)")) {
			return content;
		}

		matcher = _factoryMethodCallPattern.matcher(content);

		while (matcher.find()) {
			if (ToolsUtil.isInsideQuotes(content, matcher.start(1)) ||
				!_isFactoryMethod(matcher.group(1), matcher.group(2))) {

				continue;
			}

			String methodCall = JavaSourceUtil.getMethodCall(
				content, matcher.start(1));

			List<String> parameters = JavaSourceUtil.splitParameters(
				JavaSourceUtil.getParameters(methodCall));

			if (parameters.size() < 2) {
				continue;
			}

			String parameter = parameters.get(1);

			Matcher castMatcher = _doubleCastClassLiteralPattern.matcher(
				parameter);

			if (!castMatcher.matches()) {
				continue;
			}

			int index = methodCall.indexOf(parameter);

			if (index == -1) {
				continue;
			}

			return StringUtil.replaceFirst(
				content, parameter, castMatcher.group(1) + ".class",
				matcher.start(1) + index);
		}

		return content;
	}

	private boolean _isAssignedToCastType(
		int assignmentIndex, String className, String content,
		String typeArguments) {

		if (assignmentIndex == 0) {
			return false;
		}

		char previousChar = content.charAt(assignmentIndex - 1);

		if ("!%&*+-/<=>^|".indexOf(previousChar) != -1) {
			return false;
		}

		Matcher matcher = _variableNamePattern.matcher(
			content.substring(0, assignmentIndex));

		if (!matcher.find()) {
			return false;
		}

		Pattern pattern = Pattern.compile(
			StringBundler.concat(
				"\\b", className, "\\s*(<[^;=(){}]*>)\\s+", matcher.group(1),
				"\\s*[;=]"));

		matcher = pattern.matcher(content);

		String castTypeArguments = StringUtil.removeChars(
			typeArguments, CharPool.NEW_LINE, CharPool.SPACE, CharPool.TAB);

		while (matcher.find()) {
			String declaredTypeArguments = StringUtil.removeChars(
				matcher.group(1), CharPool.NEW_LINE, CharPool.SPACE,
				CharPool.TAB);

			if (declaredTypeArguments.equals(castTypeArguments)) {
				return true;
			}
		}

		return false;
	}

	private boolean _isFactoryMethod(String className, String methodName) {
		if (className.equals("ServiceTrackerFactory")) {
			if (methodName.equals("create") || methodName.equals("open")) {
				return true;
			}

			return false;
		}

		if (className.equals("ServiceTrackerListFactory")) {
			return methodName.equals("open");
		}

		return methodName.startsWith("open");
	}

	private static final Pattern _doubleCastClassLiteralPattern =
		Pattern.compile(
			"\\(Class<\\s*([\\w.]+)\\s*<[^()]+>\\s*>\\)\\s*\\(Class<\\?>\\)" +
				"\\s*\\1\\.class");
	private static final Pattern _factoryMethodCallPattern = Pattern.compile(
		"\\W(ServiceTracker(?:List|Map)?Factory)\\.\\s*(\\w+)\\(");
	private static final Pattern _resultDoubleCastPattern = Pattern.compile(
		"=\\s*(\\(\\s*(\\w+)\\s*(<[^()]+>)\\s*\\)\\s*\\(\\s*\\2\\s*\\)\\s*)" +
			"(ServiceTracker(?:List|Map)?Factory)\\.\\s*(\\w+)\\(");
	private static final Pattern _variableNamePattern = Pattern.compile(
		"(\\w+)\\s*$");

}