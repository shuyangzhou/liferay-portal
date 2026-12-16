/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.source.formatter.check.util.JavaSourceUtil;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class UpgradeJavaJSPRendererCheck extends BaseUpgradeCheck {

	@Override
	protected String format(
		String fileName, String absolutePath, String content) {

		if (!content.contains("JSPRenderer")) {
			return content;
		}

		Matcher fieldMatcher = _fieldPattern.matcher(content);

		if (!fieldMatcher.find()) {
			return content;
		}

		String fieldName = fieldMatcher.group(2);

		Pattern renderJSPPattern = Pattern.compile(
			"(?<![\\w.])" + Pattern.quote(fieldName) + "\\.renderJSP\\(");

		Matcher renderJSPMatcher = renderJSPPattern.matcher(content);

		String newContent = content;

		while (renderJSPMatcher.find()) {
			String methodCall = JavaSourceUtil.getMethodCall(
				content, renderJSPMatcher.start());

			newContent = StringUtil.replace(
				newContent, methodCall, _getIncludeMethodCall(methodCall));
		}

		Pattern fieldNamePattern = Pattern.compile(
			"(?<![\\w.])" + Pattern.quote(fieldName) + "\\b");

		Matcher fieldNameMatcher = fieldNamePattern.matcher(newContent);

		int count = 0;

		while (fieldNameMatcher.find()) {
			count++;
		}

		boolean converted = !newContent.equals(content);

		if (count > 1) {
			if (!converted) {
				return content;
			}

			return JavaSourceUtil.addImports(
				newContent,
				"com.liferay.portal.kernel.servlet.RequestDispatcherUtil");
		}

		newContent = StringUtil.removeSubstring(
			newContent, fieldMatcher.group());

		String requestDispatcherUtilImport =
			"import com.liferay.portal.kernel.servlet.RequestDispatcherUtil;\n";

		if (!converted || newContent.contains(requestDispatcherUtilImport)) {
			requestDispatcherUtilImport = "";
		}

		newContent = StringUtil.replace(
			newContent,
			"import com.liferay.frontend.taglib.servlet.taglib.util." +
				"JSPRenderer;\n",
			requestDispatcherUtilImport);

		if (!newContent.contains("@Reference")) {
			newContent = StringUtil.removeSubstring(
				newContent,
				"import org.osgi.service.component.annotations.Reference;\n");
		}

		return newContent;
	}

	private String _getIncludeMethodCall(String methodCall) {
		String parameters = JavaSourceUtil.getParameters(methodCall);

		List<String> parameterList = JavaSourceUtil.splitParameters(parameters);

		if (parameterList.size() == 4) {
			parameters = StringBundler.concat(
				parameterList.get(1), StringPool.COMMA_AND_SPACE,
				parameterList.get(2), StringPool.COMMA_AND_SPACE,
				parameterList.get(3), StringPool.COMMA_AND_SPACE,
				parameterList.get(0));
		}

		return "RequestDispatcherUtil.include(" + parameters +
			StringPool.CLOSE_PARENTHESIS;
	}

	private static final Pattern _fieldPattern = Pattern.compile(
		"\n(\t+@Reference[^\n]*\n)?\t+(?:private|protected|public)" +
			"(?: final)?\\s+JSPRenderer\\s+(\\w+);\n");

}