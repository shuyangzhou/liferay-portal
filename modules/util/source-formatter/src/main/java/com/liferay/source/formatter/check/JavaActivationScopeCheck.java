/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.NaturalOrderStringComparator;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.tools.ToolsUtil;
import com.liferay.portal.tools.java.parser.JavaParser;
import com.liferay.source.formatter.check.util.JavaSourceUtil;
import com.liferay.source.formatter.parser.JavaClass;
import com.liferay.source.formatter.parser.JavaClassParser;
import com.liferay.source.formatter.parser.JavaTerm;

import java.io.File;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaActivationScopeCheck extends BaseFileCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
			String fileName, String absolutePath, String content)
		throws Exception {

		if (absolutePath.endsWith("ResourceImpl.java") ||
			content.contains("_activationScope") ||
			!content.contains(
				"import org.osgi.service.component.annotations.Activate;") ||
			!content.contains(
				"import org.osgi.service.component.annotations.Deactivate;")) {

			return content;
		}

		JavaClass javaClass = JavaClassParser.parseJavaClass(fileName, content);

		JavaTerm activateJavaTerm = null;
		JavaTerm deactivateJavaTerm = null;

		for (JavaTerm javaTerm : javaClass.getChildJavaTerms()) {
			if (!javaTerm.isJavaMethod()) {
				continue;
			}

			if (javaTerm.hasAnnotation("Activate")) {
				if (activateJavaTerm != null) {
					return content;
				}

				activateJavaTerm = javaTerm;
			}

			if (!javaTerm.hasAnnotation("Deactivate")) {
				continue;
			}

			if (deactivateJavaTerm != null) {
				return content;
			}

			deactivateJavaTerm = javaTerm;
		}

		if ((activateJavaTerm == null) || (deactivateJavaTerm == null)) {
			return content;
		}

		String deactivateContent = _getContent(deactivateJavaTerm);

		List<String> fieldNames = _getTeardownFieldNames(deactivateContent);

		if (fieldNames.size() < 2) {
			return content;
		}

		String activateContent = activateJavaTerm.getContent();

		Matcher matcher = _openAssignmentPattern.matcher(activateContent);

		while (matcher.find()) {
			if (!fieldNames.contains(matcher.group(1))) {
				return content;
			}
		}

		Map<String, String> statements = new LinkedHashMap<>();

		for (String fieldName : fieldNames) {
			String statement = _getOpenStatement(
				activateContent, content, fieldName);

			if (statement == null) {
				return content;
			}

			statements.put(fieldName, statement);
		}

		if (!_hasServiceTrackerCollectionsDependency(absolutePath, content)) {
			return content;
		}

		List<String> teardownOnlyFieldNames = new ArrayList<>();

		for (Map.Entry<String, String> entry : statements.entrySet()) {
			String fieldName = entry.getKey();

			boolean teardownOnly = _isTeardownOnlyField(
				content, fieldName, javaClass);

			if (teardownOnly) {
				teardownOnlyFieldNames.add(fieldName);
			}

			activateContent = StringUtil.replaceFirst(
				activateContent, entry.getValue(),
				_wrap(fieldName, teardownOnly, entry.getValue()));
		}

		content = StringUtil.replaceFirst(
			content, activateJavaTerm.getContent(),
			_formatJavaMethod(absolutePath, activateContent));

		int x = deactivateContent.indexOf("{\n");

		content = StringUtil.replaceFirst(
			content, deactivateContent,
			deactivateContent.substring(0, x + 2) +
				"\t\t_activationScope.close();\n\t}");

		for (String teardownOnlyFieldName : teardownOnlyFieldNames) {
			content = _removeField(
				content, teardownOnlyFieldName,
				JavaClassParser.parseJavaClass(fileName, content));
		}

		content = _addField(
			content, JavaClassParser.parseJavaClass(fileName, content));

		return _addImport(content);
	}

	private String _addField(String content, JavaClass javaClass) {
		List<JavaTerm> childJavaTerms = javaClass.getChildJavaTerms();

		NaturalOrderStringComparator naturalOrderStringComparator =
			new NaturalOrderStringComparator(true, false);

		JavaTerm nextJavaTerm = null;
		JavaTerm previousJavaTerm = null;

		for (JavaTerm javaTerm : childJavaTerms) {
			if (javaTerm.isJavaStaticBlock()) {
				continue;
			}

			if (javaTerm.isJavaClass() && javaTerm.isPrivate()) {
				nextJavaTerm = javaTerm;

				break;
			}

			if (javaTerm.isJavaVariable() && javaTerm.isPrivate() &&
				!javaTerm.isStatic()) {

				int value = naturalOrderStringComparator.compare(
					javaTerm.getName(), "_activationScope");

				if (value > 0) {
					nextJavaTerm = javaTerm;

					break;
				}
			}

			previousJavaTerm = javaTerm;
		}

		String fieldContent =
			"\tprivate final ActivationScope _activationScope = new " +
				"ActivationScope();";

		if (nextJavaTerm == null) {
			String previousJavaTermContent = _getContent(previousJavaTerm);

			int x =
				content.lastIndexOf("\n" + previousJavaTermContent + "\n") +
					previousJavaTermContent.length() + 1;

			return StringBundler.concat(
				content.substring(0, x),
				_isPlainPrivateVariable(previousJavaTerm) ? "\n" : "\n\n",
				fieldContent, content.substring(x));
		}

		String nextJavaTermContent = _getContent(nextJavaTerm);

		int y = content.indexOf("\n" + nextJavaTermContent + "\n") + 1;

		int x = y - 1;

		while (content.charAt(x - 1) == '\n') {
			x--;
		}

		String separator = "\n\n";

		if ((previousJavaTerm != null) &&
			_isPlainPrivateVariable(previousJavaTerm)) {

			separator = "\n";
		}

		return StringBundler.concat(
			content.substring(0, x), separator, fieldContent,
			_isPlainPrivateVariable(nextJavaTerm) ? "\n" : "\n\n",
			content.substring(y));
	}

	private String _addImport(String content) {
		String importName =
			"com.liferay.osgi.service.tracker.collections.ActivationScope";

		Matcher matcher = _importPattern.matcher(content);

		int lastGroupEnd = -1;

		while (matcher.find()) {
			String name = matcher.group(1);

			if (!name.startsWith("com.liferay.")) {
				continue;
			}

			if (name.compareTo(importName) > 0) {
				return StringBundler.concat(
					content.substring(0, matcher.start()), "import ",
					importName, ";\n", content.substring(matcher.start()));
			}

			lastGroupEnd = matcher.end();
		}

		if (lastGroupEnd != -1) {
			return StringBundler.concat(
				content.substring(0, lastGroupEnd), "\nimport ", importName,
				";", content.substring(lastGroupEnd));
		}

		matcher.reset();

		while (matcher.find()) {
			String name = matcher.group(1);

			if (name.compareTo(importName) > 0) {
				return StringBundler.concat(
					content.substring(0, matcher.start()), "import ",
					importName, ";\n\n", content.substring(matcher.start()));
			}

			lastGroupEnd = matcher.end();
		}

		if (lastGroupEnd != -1) {
			return StringBundler.concat(
				content.substring(0, lastGroupEnd), "\n\nimport ", importName,
				";", content.substring(lastGroupEnd));
		}

		return JavaSourceUtil.addImports(content, importName);
	}

	private int _count(String content, Pattern pattern) {
		int count = 0;

		Matcher matcher = pattern.matcher(content);

		while (matcher.find()) {
			if (ToolsUtil.isInsideQuotes(content, matcher.start())) {
				continue;
			}

			count++;
		}

		return count;
	}

	private String _formatJavaMethod(
			String absolutePath, String javaMethodContent)
		throws Exception {

		String prefix = "public class Test {\n\n";
		String suffix = "\n}";

		String content = JavaParser.parse(
			new File(absolutePath), prefix + javaMethodContent + suffix,
			getMaxLineLength(), false);

		if (!content.startsWith(prefix) || !content.endsWith(suffix)) {
			return javaMethodContent;
		}

		return content.substring(
			prefix.length(), content.length() - suffix.length());
	}

	private int _getCloseParenthesisIndex(String s, int openIndex) {
		int level = 0;

		for (int i = openIndex; i < s.length(); i++) {
			char c = s.charAt(i);

			if ((c == '"') || (c == '\'')) {
				i = _getEndQuoteIndex(s, i);

				continue;
			}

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

	private String _getContent(JavaTerm javaTerm) {
		String javaTermContent = javaTerm.getContent();

		if (javaTermContent.endsWith("\n")) {
			return javaTermContent.substring(0, javaTermContent.length() - 1);
		}

		return javaTermContent;
	}

	private int _getEndQuoteIndex(String s, int index) {
		char quote = s.charAt(index);

		for (int i = index + 1; i < s.length(); i++) {
			char c = s.charAt(i);

			if (c == '\\') {
				i++;
			}
			else if (c == quote) {
				return i;
			}
		}

		return s.length();
	}

	private String _getOpenStatement(
		String activateContent, String content, String fieldName) {

		Pattern pattern = Pattern.compile(
			"\\b" + Pattern.quote(fieldName) + "\\s*=(?!=)");

		if (_count(content, pattern) != 1) {
			return null;
		}

		Matcher matcher = Pattern.compile(
			"\n(\t\t" + Pattern.quote(fieldName) + " =[ \n])"
		).matcher(
			activateContent
		);

		if (!matcher.find()) {
			return null;
		}

		int x = matcher.start(1);

		int y = _getStatementEndIndex(activateContent, x);

		if ((y == -1) || (activateContent.charAt(y + 1) != '\n')) {
			return null;
		}

		String statement = activateContent.substring(x, y + 1);

		String expression = StringUtil.trim(
			statement.substring(
				statement.indexOf('=') + 1, statement.length() - 1));

		Matcher openMatcher = _openPattern.matcher(expression);

		if (!openMatcher.lookingAt() ||
			(_getCloseParenthesisIndex(expression, openMatcher.end() - 1) !=
				(expression.length() - 1))) {

			return null;
		}

		return statement;
	}

	private int _getStatementEndIndex(String s, int start) {
		int level = 0;

		for (int i = start; i < s.length(); i++) {
			char c = s.charAt(i);

			if ((c == '"') || (c == '\'')) {
				i = _getEndQuoteIndex(s, i);

				continue;
			}

			if ((c == '(') || (c == '[') || (c == '{')) {
				level++;
			}
			else if ((c == ')') || (c == ']') || (c == '}')) {
				level--;
			}
			else if ((c == ';') && (level == 0)) {
				return i;
			}
		}

		return -1;
	}

	private List<String> _getTeardownFieldNames(String deactivateContent) {
		List<String> fieldNames = new ArrayList<>();

		int x = deactivateContent.indexOf("{\n");
		int y = deactivateContent.lastIndexOf("\n\t}");

		if ((x == -1) || (y <= x)) {
			return fieldNames;
		}

		String body = deactivateContent.substring(x + 2, y);

		for (String statement : body.split(";")) {
			statement = StringUtil.removeChars(
				statement, CharPool.NEW_LINE, CharPool.SPACE, CharPool.TAB);

			if (statement.isEmpty()) {
				continue;
			}

			Matcher matcher = _teardownStatementPattern.matcher(statement);

			if (!matcher.matches() || fieldNames.contains(matcher.group(1))) {
				return new ArrayList<>();
			}

			fieldNames.add(matcher.group(1));
		}

		return fieldNames;
	}

	private boolean _hasServiceTrackerCollectionsDependency(
			String absolutePath, String content)
		throws Exception {

		if (content.contains(
				"import com.liferay.osgi.service.tracker.collections.")) {

			return true;
		}

		String buildGradleContent = getBuildGradleContent(absolutePath);

		if ((buildGradleContent != null) &&
			buildGradleContent.contains(
				"project(\":core:osgi-service-tracker-collections\")")) {

			return true;
		}

		return false;
	}

	private boolean _isPlainPrivateVariable(JavaTerm javaTerm) {
		if (!javaTerm.isJavaVariable() || !javaTerm.isPrivate() ||
			javaTerm.isStatic()) {

			return false;
		}

		String name = javaTerm.getName();

		if (StringUtil.isUpperCase(name) && !StringUtil.isLowerCase(name)) {
			return false;
		}

		String javaTermContent = javaTerm.getContent();

		if (javaTermContent.matches("\\s*[/@*][\\S\\s]*") ||
			javaTermContent.contains("\n\n\t")) {

			return false;
		}

		return true;
	}

	private boolean _isTeardownOnlyField(
		String content, String fieldName, JavaClass javaClass) {

		Pattern pattern = Pattern.compile(
			"\\b" + Pattern.quote(fieldName) + "\\b");

		if (_count(content, pattern) != 3) {
			return false;
		}

		for (JavaTerm javaTerm : javaClass.getChildJavaTerms()) {
			if (javaTerm.isJavaVariable() &&
				fieldName.equals(javaTerm.getName())) {

				return true;
			}
		}

		return false;
	}

	private String _removeField(
		String content, String fieldName, JavaClass javaClass) {

		JavaTerm fieldJavaTerm = null;
		JavaTerm nextJavaTerm = null;
		JavaTerm previousJavaTerm = null;

		for (JavaTerm javaTerm : javaClass.getChildJavaTerms()) {
			if (fieldJavaTerm != null) {
				nextJavaTerm = javaTerm;

				break;
			}

			if (javaTerm.isJavaVariable() &&
				fieldName.equals(javaTerm.getName())) {

				fieldJavaTerm = javaTerm;
			}
			else {
				previousJavaTerm = javaTerm;
			}
		}

		String fieldContent = _getContent(fieldJavaTerm);

		int x = content.indexOf("\n" + fieldContent + "\n") + 1;

		int y = x + fieldContent.length();

		while (content.charAt(y) == '\n') {
			y++;
		}

		String separator = "";

		if ((nextJavaTerm != null) && (previousJavaTerm != null)) {
			while (content.charAt(x - 1) == '\n') {
				x--;
			}

			separator = "\n\n";

			if (_isPlainPrivateVariable(nextJavaTerm) &&
				_isPlainPrivateVariable(previousJavaTerm)) {

				separator = "\n";
			}
		}

		return _removeUnusedImports(
			content.substring(0, x) + separator + content.substring(y),
			fieldContent);
	}

	private String _removeUnusedImports(String content, String fieldContent) {
		Matcher matcher = _typeNamePattern.matcher(fieldContent);

		while (matcher.find()) {
			String typeName = matcher.group();

			Matcher importMatcher = Pattern.compile(
				"\nimport [\\w.]+\\." + typeName + ";\n"
			).matcher(
				content
			);

			if (!importMatcher.find()) {
				continue;
			}

			String contentWithoutImports = _importPattern.matcher(
				content
			).replaceAll(
				""
			);

			if (contentWithoutImports.matches(
					"(?s).*\\b" + typeName + "\\b.*")) {

				continue;
			}

			int x = importMatcher.start() + 1;
			int y = importMatcher.end();

			if ((content.charAt(x - 2) == '\n') &&
				(content.charAt(y) == '\n')) {

				y++;
			}

			content = content.substring(0, x) + content.substring(y);
		}

		return content;
	}

	private String _wrap(
		String fieldName, boolean teardownOnly, String statement) {

		String indent = "\t\t";

		String expression = StringUtil.trim(
			statement.substring(
				statement.indexOf('=') + 1, statement.length() - 1));

		String[] lines = expression.split("\n");

		String prefix = indent + "_activationScope.add(";

		if (!teardownOnly) {
			prefix = StringBundler.concat(
				indent, fieldName, " = _activationScope.add(");
		}

		if (lines.length == 1) {
			String line = prefix + expression + ");";

			if (getLineLength(line) <= getMaxLineLength()) {
				return line;
			}
		}

		String expressionIndent = indent + "\t";

		if (getLineLength(prefix) > getMaxLineLength()) {
			prefix = StringBundler.concat(
				indent, fieldName, " =\n", indent, "\t_activationScope.add(");

			expressionIndent += "\t";
		}

		String lineIndent = expressionIndent.substring(indent.length());

		if (statement.startsWith(indent + fieldName + " =\n")) {
			lineIndent = lineIndent.substring(1);
		}

		StringBundler sb = new StringBundler();

		sb.append(prefix);
		sb.append("\n");
		sb.append(expressionIndent);
		sb.append(lines[0]);

		for (int i = 1; i < lines.length; i++) {
			sb.append("\n");

			if (lines[i].isEmpty()) {
				continue;
			}

			sb.append(lineIndent);
			sb.append(lines[i]);
		}

		sb.append(");");

		return sb.toString();
	}

	private static final Pattern _importPattern = Pattern.compile(
		"(?m)^import ([\\w.]+);\n");
	private static final Pattern _openAssignmentPattern = Pattern.compile(
		"\\b(_\\w+)\\s*=\\s*(ServiceTracker(List|Map)Factory\\.open\\w*|" +
			"ServiceTrackerFactory\\.open|\\w+\\.registerService|" +
				"new ServiceTracker(<[^()]*>)?)\\(");
	private static final Pattern _openPattern = Pattern.compile(
		"(ServiceTracker(List|Map)Factory\\.open\\w*|ServiceTrackerFactory\\." +
			"open|\\w+\\.registerService|new ServiceTracker(<[^()]*>)?)\\(");
	private static final Pattern _teardownStatementPattern = Pattern.compile(
		"(_\\w+)\\.(close|unregister)\\(\\)");
	private static final Pattern _typeNamePattern = Pattern.compile(
		"\\b[A-Z]\\w*\\b");

}