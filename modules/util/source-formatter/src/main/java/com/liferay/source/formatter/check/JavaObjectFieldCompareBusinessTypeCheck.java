/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.tools.ToolsUtil;
import com.liferay.source.formatter.parser.JavaClass;
import com.liferay.source.formatter.parser.JavaTerm;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaObjectFieldCompareBusinessTypeCheck extends BaseJavaTermCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
		String fileName, String absolutePath, JavaTerm javaTerm,
		String fileContent) {

		String javaTermContent = javaTerm.getContent();

		if (!javaTermContent.contains(".getBusinessType(")) {
			return javaTermContent;
		}

		List<String> importNames = getImportNames(javaTerm);
		Matcher matcher = _equalsMethodCallPattern.matcher(javaTermContent);

		while (matcher.find()) {
			String className = matcher.group(1);

			if ((className.equals("Objects") &&
				 !importNames.contains("java.util.Objects")) ||
				(className.equals("StringUtil") &&
				 !importNames.contains(
					 "com.liferay.portal.kernel.util.StringUtil"))) {

				continue;
			}

			String argument = null;
			String lineBreak = null;
			String variableName = matcher.group(3);

			if (variableName == null) {
				argument = matcher.group(6);
				lineBreak = _getLineBreak(matcher.group(2), matcher.group(7));
				variableName = matcher.group(8);
			}
			else {
				argument = matcher.group(5);
				lineBreak = _getLineBreak(matcher.group(4), matcher.group(2));
			}

			if (_isObjectField(
					javaTerm, javaTermContent, matcher.start(), variableName,
					importNames)) {

				return _replace(
					javaTermContent, matcher, variableName, argument,
					lineBreak);
			}
		}

		matcher = _stringEqualsMethodCallPattern.matcher(javaTermContent);

		while (matcher.find()) {
			String argument = null;
			String lineBreak = null;
			String variableName = matcher.group(3);

			if (variableName == null) {
				argument = matcher.group(6);
				lineBreak = _getLineBreak(matcher.group(5));
				variableName = matcher.group(4);
			}
			else {
				argument = matcher.group(1);
				lineBreak = _getLineBreak(matcher.group(2));
			}

			if (_isObjectField(
					javaTerm, javaTermContent, matcher.start(), variableName,
					importNames)) {

				return _replace(
					javaTermContent, matcher, variableName, argument,
					lineBreak);
			}
		}

		return javaTermContent;
	}

	@Override
	protected String[] getCheckableJavaTermNames() {
		return new String[] {
			JAVA_CONSTRUCTOR, JAVA_METHOD, JAVA_STATIC_BLOCK, JAVA_VARIABLE
		};
	}

	private int _getDeclarationPosition(
		String content, int position, String variableName,
		List<String> importNames) {

		String quotedVariableName = Pattern.quote(variableName);

		Pattern pattern = Pattern.compile(
			StringBundler.concat(
				"(?<![\\w$.])", quotedVariableName,
				"\\s*->|\\(\\s*(?:[\\w$]+\\s*,\\s*)*", quotedVariableName,
				"\\s*(?:,\\s*[\\w$]+\\s*)*\\)\\s*->"));

		Matcher matcher = pattern.matcher(content);

		while (matcher.find()) {
			if ((matcher.start() < position) &&
				(position < _getLambdaEndPosition(content, matcher.end()))) {

				return -1;
			}
		}

		pattern = Pattern.compile(
			StringBundler.concat(
				"(?<![\\w$.@])((?:[\\w$]+\\.)*[\\w$]+)(<[^;{}()]*>)?",
				"((?:\\[\\])*)(\\.\\.\\.)?\\s+", quotedVariableName,
				"(?![\\w$])"));

		matcher = pattern.matcher(content);

		int declarationPosition = Integer.MAX_VALUE;

		while (matcher.find()) {
			String typeName = matcher.group(1);

			if (ArrayUtil.contains(_KEYWORDS, typeName)) {
				continue;
			}

			if ((matcher.group(2) != null) ||
				Validator.isNotNull(matcher.group(3)) ||
				(matcher.group(4) != null) ||
				!(typeName.equals(_CLASS_NAME_OBJECT_FIELD) ||
				  (typeName.equals("ObjectField") &&
				   importNames.contains(_CLASS_NAME_OBJECT_FIELD)))) {

				return -1;
			}

			declarationPosition = Math.min(
				declarationPosition, matcher.start());
		}

		return declarationPosition;
	}

	private int _getLambdaEndPosition(String content, int start) {
		for (int i = start; i < content.length(); i++) {
			char c = content.charAt(i);

			if (((c != ',') && (c != ';') && (c != ')') && (c != ']') &&
				 (c != '}')) ||
				ToolsUtil.isInsideQuotes(content, i)) {

				continue;
			}

			int level = getLevel(
				content.substring(start, i), new String[] {"{", "(", "["},
				new String[] {"}", ")", "]"});

			if (level == 0) {
				return i;
			}
		}

		return content.length();
	}

	private String _getLineBreak(String... whitespaces) {
		for (String whitespace : whitespaces) {
			if (whitespace.contains("\n")) {
				return whitespace;
			}
		}

		return StringPool.BLANK;
	}

	private boolean _isObjectField(
		JavaTerm javaTerm, String javaTermContent, int position,
		String variableName, List<String> importNames) {

		int declarationPosition = _getDeclarationPosition(
			javaTermContent, position, variableName, importNames);

		if (declarationPosition == -1) {
			return false;
		}

		JavaClass javaClass = javaTerm.getParentJavaClass();

		for (JavaTerm childJavaTerm : javaClass.getChildJavaTerms()) {
			if (!childJavaTerm.isJavaVariable() ||
				!variableName.equals(childJavaTerm.getName())) {

				continue;
			}

			declarationPosition = _getDeclarationPosition(
				childJavaTerm.getContent(), -1, variableName, importNames);

			if ((declarationPosition != -1) &&
				(declarationPosition != Integer.MAX_VALUE)) {

				return true;
			}

			return false;
		}

		if (declarationPosition < position) {
			return true;
		}

		return false;
	}

	private String _replace(
		String content, Matcher matcher, String variableName, String argument,
		String lineBreak) {

		return StringBundler.concat(
			content.substring(0, matcher.start()), variableName,
			".compareBusinessType(", lineBreak, argument, ")",
			content.substring(matcher.end()));
	}

	private static final String _ARGUMENT =
		"(\"(?:[^\"\\\\\\n]|\\\\.)*\"|[\\w$]+(?:\\s*\\.\\s*[\\w$]+)*)";

	private static final String _CLASS_NAME_OBJECT_FIELD =
		"com.liferay.object.model.ObjectField";

	private static final String[] _KEYWORDS = {
		"assert", "case", "do", "else", "return", "throw", "yield"
	};

	private static final Pattern _equalsMethodCallPattern = Pattern.compile(
		StringBundler.concat(
			"(?<![\\w$.])(Objects|StringUtil)\\.equals\\((\\s*)(?:([\\w$]+)",
			"\\.getBusinessType\\(\\s*\\)\\s*,(\\s*)", _ARGUMENT, "|",
			_ARGUMENT,
			"\\s*,(\\s*)([\\w$]+)\\.getBusinessType\\(\\s*\\))\\s*\\)"));
	private static final Pattern _stringEqualsMethodCallPattern =
		Pattern.compile(
			StringBundler.concat(
				"(?<![\\w$.])(?:(\"(?:[^\"\\\\\\n]|\\\\.)*\"|(?:[\\w$]+\\s*\\.",
				"\\s*)*_?[A-Z][A-Z0-9_]*)\\.equals\\((\\s*)([\\w$]+)",
				"\\.getBusinessType\\(\\s*\\)|([\\w$]+)\\.getBusinessType",
				"\\(\\s*\\)\\s*\\.equals\\((\\s*)", _ARGUMENT, ")\\s*\\)"));

}