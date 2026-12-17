/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.tools.ImportsFormatter;
import com.liferay.portal.tools.JavaImportsFormatter;
import com.liferay.portal.tools.ToolsUtil;
import com.liferay.source.formatter.check.util.JavaSourceUtil;
import com.liferay.source.formatter.check.util.SourceUtil;
import com.liferay.source.formatter.parser.JavaClass;
import com.liferay.source.formatter.parser.JavaClassParser;
import com.liferay.source.formatter.parser.JavaParameter;
import com.liferay.source.formatter.parser.JavaSignature;
import com.liferay.source.formatter.parser.JavaTerm;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class CompanyAdminRequestCompanyCheck extends BaseFileCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
			String fileName, String absolutePath, String content)
		throws Exception {

		if (!content.contains(".isCompanyAdmin(")) {
			return content;
		}

		if (fileName.endsWith(".java")) {
			return _formatJava(fileName, content);
		}

		return _formatJSP(content);
	}

	private String _addEmptyLineAfterLastReference(
		String s, String indent, String name) {

		int referencesCount = 0;

		int x = 0;

		while (true) {
			int y = s.indexOf(CharPool.NEW_LINE, x);

			if (y == -1) {
				return s;
			}

			String line = s.substring(x, y);

			if (line.isEmpty() || !line.startsWith(indent) ||
				line.startsWith(indent + "}")) {

				return s;
			}

			if (!line.startsWith(indent + "\t")) {
				int end = x;

				while (true) {
					end = s.indexOf(";\n", end + 1);

					if ((end == -1) || !s.startsWith(indent + "\t", end + 2)) {
						break;
					}
				}

				if (end == -1) {
					return s;
				}

				end += 2;

				if (_countReferences(s.substring(x, end), name, 0) > 0) {
					referencesCount++;
				}
				else if (referencesCount > 0) {
					return s.substring(0, x) + "\n" + s.substring(x);
				}
				else {
					return s;
				}

				x = end;

				continue;
			}

			x = y + 1;
		}
	}

	private void _addJavaTermRanges(
		String content, JavaClass javaClass,
		List<JavaTermRange> javaTermRanges) {

		for (JavaTerm javaTerm : javaClass.getChildJavaTerms()) {
			if (javaTerm instanceof JavaClass) {
				_addJavaTermRanges(
					content, (JavaClass)javaTerm, javaTermRanges);

				continue;
			}

			if (!javaTerm.isJavaConstructor() && !javaTerm.isJavaMethod()) {
				continue;
			}

			String javaTermContent = javaTerm.getContent();

			int start = content.indexOf(javaTermContent);

			if ((start == -1) ||
				(start != content.lastIndexOf(javaTermContent))) {

				continue;
			}

			javaTermRanges.add(
				new JavaTermRange(
					javaTerm, start, start + javaTermContent.length()));
		}
	}

	private String _cleanUpVariable(
		JavaTerm javaTerm, String javaTermContent, String name, int anchor,
		boolean inline, Map<String, String> unusedParameterNames, int depth) {

		if (depth > _MAX_DEPTH) {
			return javaTermContent;
		}

		int bodyStart = _getBodyStart(javaTerm, javaTermContent);

		if (bodyStart == -1) {
			return javaTermContent;
		}

		Pattern pattern = Pattern.compile(
			"\n(\t+)(final )?[\\w.]+(<[^;=()]*>)? " + Pattern.quote(name) +
				" =[ \n]");

		Matcher matcher = pattern.matcher(javaTermContent);

		if (!matcher.find(bodyStart - 1)) {
			if (javaTerm.isPrivate() && _hasParameter(javaTerm, name, null) &&
				(_countReferences(javaTermContent, name, bodyStart) == 0)) {

				unusedParameterNames.put(javaTerm.getName(), name);
			}

			return javaTermContent;
		}

		int declarationStart = matcher.start() + 1;

		int declarationEnd = javaTermContent.indexOf(";\n", matcher.end() - 1);

		if (declarationEnd == -1) {
			return javaTermContent;
		}

		declarationEnd += 2;

		String declaration = javaTermContent.substring(
			declarationStart, declarationEnd);

		String initializer = StringUtil.trim(
			declaration.substring(
				declaration.indexOf(" = ") + 3, declaration.length() - 2));

		int count = _countReferences(javaTermContent, name, bodyStart) - 1;

		if (count == 0) {
			int[] range = _getRemovalRange(
				javaTermContent, declarationStart, declarationEnd);

			javaTermContent =
				javaTermContent.substring(0, range[0]) +
					javaTermContent.substring(range[1]);

			if (range[1] <= anchor) {
				anchor -= range[1] - range[0];
			}

			for (String variableName : _getVariableNames(initializer)) {
				javaTermContent = _cleanUpVariable(
					javaTerm, javaTermContent, variableName, anchor, false,
					unusedParameterNames, depth + 1);
			}

			return javaTermContent;
		}

		if (inline && (count == 1)) {
			String newJavaTermContent = _inline(
				javaTermContent, name, initializer, bodyStart, declarationStart,
				declarationEnd);

			if (newJavaTermContent != null) {
				return newJavaTermContent;
			}
		}

		return _moveAfterIfStatement(
			javaTermContent, name, matcher.group(1), declarationStart,
			declarationEnd, anchor);
	}

	private String _convertJava(
			String fileName, String content,
			Map<String, String> unusedParameterNames)
		throws Exception {

		JavaClass javaClass = JavaClassParser.parseJavaClass(fileName, content);

		List<JavaTermRange> javaTermRanges = new ArrayList<>();

		_addJavaTermRanges(content, javaClass, javaTermRanges);

		for (JavaTermRange javaTermRange : javaTermRanges) {
			JavaTerm javaTerm = javaTermRange._javaTerm;

			String javaTermContent = javaTerm.getContent();

			int x = -1;

			while (true) {
				x = javaTermContent.indexOf(".isCompanyAdmin(", x + 1);

				if (x == -1) {
					break;
				}

				String receiver = _getReceiver(javaTermContent, x);

				if (!_isPermissionChecker(content, javaTermContent, receiver)) {
					continue;
				}

				String methodCall = JavaSourceUtil.getMethodCall(
					javaTermContent, x + 1);

				List<String> parameters = JavaSourceUtil.splitParameters(
					JavaSourceUtil.getParameters(methodCall));

				if (parameters.size() != 1) {
					continue;
				}

				String parameter = _normalize(parameters.get(0));

				if (!_isRequestCompany(
						content, javaTermRanges, javaTerm, javaTermContent,
						receiver, parameter, 0)) {

					continue;
				}

				String newJavaTermContent = StringBundler.concat(
					javaTermContent.substring(0, x + 1), "isCompanyAdmin()",
					javaTermContent.substring(x + 1 + methodCall.length()));

				for (String variableName : _getVariableNames(parameter)) {
					newJavaTermContent = _cleanUpVariable(
						javaTerm, newJavaTermContent, variableName, x,
						parameter.equals(variableName), unusedParameterNames,
						0);
				}

				return StringBundler.concat(
					content.substring(0, javaTermRange._start),
					newJavaTermContent, content.substring(javaTermRange._end));
			}
		}

		return null;
	}

	private int _countReferences(String s, String name, int start) {
		int count = 0;

		Pattern pattern = Pattern.compile(
			"(?<![\\w.])" + Pattern.quote(name) + "(?!\\w)");

		Matcher matcher = pattern.matcher(s);

		while (matcher.find(start)) {
			if (!ToolsUtil.isInsideQuotes(s, matcher.start())) {
				count++;
			}

			start = matcher.end();
		}

		return count;
	}

	private String _formatJSP(String content) {
		int x = -1;

		while (true) {
			x = content.indexOf(".isCompanyAdmin(", x + 1);

			if (x == -1) {
				return content;
			}

			String receiver = _getReceiver(content, x);

			if (receiver.isEmpty()) {
				continue;
			}

			String methodCall = _getJSPMethodCall(content, x + 1);

			if (methodCall == null) {
				continue;
			}

			List<String> parameters = JavaSourceUtil.splitParameters(
				JavaSourceUtil.getParameters(methodCall));

			if ((parameters.size() != 1) ||
				!_isJSPRequestCompany(
					content, receiver, _normalize(parameters.get(0)))) {

				continue;
			}

			content = StringBundler.concat(
				content.substring(0, x + 1), "isCompanyAdmin()",
				content.substring(x + 1 + methodCall.length()));
		}
	}

	private String _formatJava(String fileName, String content)
		throws Exception {

		String originalContent = content;

		Map<String, String> unusedParameterNames = new LinkedHashMap<>();

		for (int i = 0; i < _MAX_ITERATIONS; i++) {
			String newContent = _convertJava(
				fileName, content, unusedParameterNames);

			if (newContent == null) {
				break;
			}

			content = newContent;
		}

		for (int i = 0; i < _MAX_ITERATIONS; i++) {
			String newContent = _removeUnusedParameter(
				fileName, content, unusedParameterNames);

			if (newContent == null) {
				break;
			}

			content = newContent;
		}

		if (content.equals(originalContent)) {
			return originalContent;
		}

		ImportsFormatter importsFormatter = new JavaImportsFormatter();

		return importsFormatter.format(
			content, JavaSourceUtil.getPackageName(content),
			JavaSourceUtil.getClassName(fileName));
	}

	private int _getBodyStart(JavaTerm javaTerm, String javaTermContent) {
		int x = javaTermContent.indexOf(javaTerm.getName() + "(");

		if (x == -1) {
			return -1;
		}

		String signature = JavaSourceUtil.getMethodCall(javaTermContent, x);

		x = javaTermContent.indexOf("{\n", x + signature.length());

		if (x == -1) {
			return -1;
		}

		return x + 2;
	}

	private int _getIfStatementEnd(String s, int ifStart, String indent) {
		int x = s.indexOf(CharPool.OPEN_PARENTHESIS, ifStart);

		String condition = JavaSourceUtil.getMethodCall(s, x);

		x += condition.length();

		if (!s.startsWith(" {\n", x)) {
			return -1;
		}

		int y = s.indexOf("\n" + indent + "}", x);

		if ((y == -1) || !s.startsWith("\n", y + indent.length() + 2)) {
			return -1;
		}

		String body = s.substring(x + 3, y + 1);

		String lastStatement = null;

		for (String line : _getLines(body)) {
			if (!line.startsWith(indent + "\t") ||
				line.startsWith(indent + "\t\t")) {

				continue;
			}

			lastStatement = StringUtil.trim(line);
		}

		if ((lastStatement == null) ||
			(!lastStatement.startsWith("return") &&
			 !lastStatement.startsWith("throw "))) {

			return -1;
		}

		return y + indent.length() + 3;
	}

	private int _getIfStatementStart(String s, int anchor) {
		int x = anchor;

		while (true) {
			x = s.lastIndexOf("if (", x - 1);

			if (x == -1) {
				return -1;
			}

			int lineStart = s.lastIndexOf(CharPool.NEW_LINE, x) + 1;

			String linePrefix = s.substring(lineStart, x);

			if (!linePrefix.matches("\t*")) {
				continue;
			}

			String condition = JavaSourceUtil.getMethodCall(s, x + 3);

			if ((x + 3 + condition.length()) > anchor) {
				return lineStart;
			}

			return -1;
		}
	}

	private String _getJSPMethodCall(String s, int start) {
		int level = 0;

		for (int i = s.indexOf(CharPool.OPEN_PARENTHESIS, start);
			 i < s.length(); i++) {

			char c = s.charAt(i);

			if (c == CharPool.OPEN_PARENTHESIS) {
				level++;
			}
			else if (c == CharPool.CLOSE_PARENTHESIS) {
				level--;

				if (level == 0) {
					return s.substring(start, i + 1);
				}
			}
		}

		return null;
	}

	private int _getLineLength(String line) {
		int length = 0;

		for (int i = 0; i < line.length(); i++) {
			if (line.charAt(i) == CharPool.TAB) {
				length += 4;
			}
			else {
				length++;
			}
		}

		return length;
	}

	private List<String> _getLines(String s) {
		List<String> lines = new ArrayList<>();

		int x = 0;

		while (true) {
			int y = s.indexOf(CharPool.NEW_LINE, x);

			if (y == -1) {
				lines.add(s.substring(x));

				return lines;
			}

			lines.add(s.substring(x, y));

			x = y + 1;
		}
	}

	private List<MethodCall> _getMethodCalls(
		String content, List<JavaTermRange> javaTermRanges, JavaTerm javaTerm) {

		String name = javaTerm.getName();

		if (content.contains("::" + name)) {
			return null;
		}

		JavaTermRange declarationJavaTermRange = null;

		for (JavaTermRange javaTermRange : javaTermRanges) {
			JavaTerm curJavaTerm = javaTermRange._javaTerm;

			if (curJavaTerm == javaTerm) {
				declarationJavaTermRange = javaTermRange;
			}
			else if (curJavaTerm.isJavaMethod() &&
					 name.equals(curJavaTerm.getName())) {

				return null;
			}
		}

		if (declarationJavaTermRange == null) {
			return null;
		}

		List<MethodCall> methodCalls = new ArrayList<>();

		JavaSignature javaSignature = javaTerm.getSignature();

		List<JavaParameter> javaParameters = javaSignature.getParameters();

		Pattern pattern = Pattern.compile(
			"(?<![\\w.])(this\\.)?" + Pattern.quote(name) + "\\(");

		Matcher matcher = pattern.matcher(content);

		while (matcher.find()) {
			int x = matcher.end() - name.length() - 1;

			if (ToolsUtil.isInsideQuotes(content, x) ||
				((x >= declarationJavaTermRange._start) &&
				 (x <
					 (declarationJavaTermRange._start +
						 _getBodyStart(javaTerm, javaTerm.getContent()))))) {

				continue;
			}

			String methodCall = JavaSourceUtil.getMethodCall(content, x);

			List<String> parameters = JavaSourceUtil.splitParameters(
				JavaSourceUtil.getParameters(methodCall));

			JavaTermRange callerJavaTermRange = null;

			for (JavaTermRange javaTermRange : javaTermRanges) {
				if ((x < javaTermRange._start) || (x >= javaTermRange._end)) {
					continue;
				}

				callerJavaTermRange = javaTermRange;
			}

			methodCalls.add(
				new MethodCall(
					callerJavaTermRange, methodCall, parameters, x,
					parameters.size() == javaParameters.size()));
		}

		return methodCalls;
	}

	private int _getParameterIndex(JavaTerm javaTerm, String name) {
		JavaSignature javaSignature = javaTerm.getSignature();

		List<JavaParameter> javaParameters = javaSignature.getParameters();

		for (int i = 0; i < javaParameters.size(); i++) {
			JavaParameter javaParameter = javaParameters.get(i);

			if (name.equals(javaParameter.getParameterName())) {
				return i;
			}
		}

		return -1;
	}

	private String _getReceiver(String s, int end) {
		int x = end - 1;

		while (x >= 0) {
			char c = s.charAt(x);

			if (c == CharPool.CLOSE_PARENTHESIS) {
				int level = 0;

				while (x >= 0) {
					c = s.charAt(x);

					if (c == CharPool.CLOSE_PARENTHESIS) {
						level++;
					}
					else if (c == CharPool.OPEN_PARENTHESIS) {
						level--;

						if (level == 0) {
							break;
						}
					}

					x--;
				}

				x--;

				continue;
			}

			if (!Character.isLetterOrDigit(c) && (c != CharPool.PERIOD) &&
				(c != CharPool.UNDERLINE)) {

				break;
			}

			x--;
		}

		return s.substring(x + 1, end);
	}

	private int[] _getRemovalRange(String s, int start, int end) {
		if (s.startsWith("\n", end)) {
			return new int[] {start, end + 1};
		}

		if ((start > 1) && (s.charAt(start - 2) == CharPool.NEW_LINE)) {
			return new int[] {start - 1, end};
		}

		return new int[] {start, end};
	}

	private List<String> _getVariableNames(String s) {
		List<String> variableNames = new ArrayList<>();

		Matcher matcher = _variableNamePattern.matcher(s);

		while (matcher.find()) {
			String variableName = matcher.group(1);

			if (variableNames.contains(variableName)) {
				continue;
			}

			variableNames.add(variableName);
		}

		return variableNames;
	}

	private String _getVariableType(
		String content, String javaTermContent, String name) {

		Pattern pattern = Pattern.compile(
			"(?<![\\w.])([A-Z][\\w.]*)(<[^;=()]*>)?\\s+" + Pattern.quote(name) +
				"\\s*[=;,)]");

		Matcher matcher = pattern.matcher(javaTermContent);

		if (matcher.find()) {
			return matcher.group(1);
		}

		matcher = pattern.matcher(content);

		if (matcher.find()) {
			return matcher.group(1);
		}

		return null;
	}

	private boolean _hasParameter(JavaTerm javaTerm, String name, String type) {
		JavaSignature javaSignature = javaTerm.getSignature();

		if (javaSignature == null) {
			return false;
		}

		for (JavaParameter javaParameter : javaSignature.getParameters()) {
			if (name.equals(javaParameter.getParameterName()) &&
				((type == null) ||
				 type.equals(javaParameter.getParameterType()))) {

				return true;
			}
		}

		return false;
	}

	private String _inline(
		String javaTermContent, String name, String initializer, int bodyStart,
		int declarationStart, int declarationEnd) {

		String normalizedInitializer = _normalize(initializer);

		if (!normalizedInitializer.endsWith(
				".get" + StringUtil.upperCaseFirstLetter(name) + "()")) {

			return null;
		}

		Pattern pattern = Pattern.compile(
			"(?<![\\w.])" + Pattern.quote(name) + "(?!\\w)");

		Matcher matcher = pattern.matcher(javaTermContent);

		int x = -1;

		while (matcher.find()) {
			if ((matcher.start() >= bodyStart) &&
				((matcher.start() < declarationStart) ||
				 (matcher.start() >= declarationEnd))) {

				x = matcher.start();

				break;
			}
		}

		if (x == -1) {
			return null;
		}

		int lineEnd = javaTermContent.indexOf(CharPool.NEW_LINE, x);
		int lineStart = javaTermContent.lastIndexOf(CharPool.NEW_LINE, x) + 1;

		String line = javaTermContent.substring(lineStart, lineEnd);

		String trimmedLine = StringUtil.trim(line);

		if (trimmedLine.startsWith("for (") || trimmedLine.startsWith("if (") ||
			trimmedLine.startsWith("while (") ||
			trimmedLine.startsWith("} else if (")) {

			return null;
		}

		String prefix = javaTermContent.substring(lineStart, x);
		String suffix = javaTermContent.substring(x + name.length(), lineEnd);

		if (!(prefix.endsWith("(") || prefix.endsWith(", ")) ||
			!(suffix.startsWith(")") || suffix.startsWith(","))) {

			return null;
		}

		String newLine = prefix + normalizedInitializer + suffix;

		if (_getLineLength(newLine) > getMaxLineLength()) {
			if (!prefix.endsWith("(")) {
				return null;
			}

			String wrappedLine = StringBundler.concat(
				SourceUtil.getIndent(line), "\t", normalizedInitializer,
				suffix);

			if (_getLineLength(wrappedLine) > getMaxLineLength()) {
				return null;
			}

			newLine = prefix + "\n" + wrappedLine;
		}

		String newJavaTermContent = StringBundler.concat(
			javaTermContent.substring(0, lineStart), newLine,
			javaTermContent.substring(lineEnd));

		int[] range = _getRemovalRange(
			newJavaTermContent, declarationStart, declarationEnd);

		return newJavaTermContent.substring(0, range[0]) +
			newJavaTermContent.substring(range[1]);
	}

	private boolean _isJSPRequestCompany(
		String content, String receiver, String parameter) {

		if (parameter.equals(receiver + ".getCompanyId()") ||
			parameter.equals(receiver + ".getUser().getCompanyId()")) {

			return true;
		}

		Matcher matcher = _jspRequestCompanyPattern.matcher(parameter);

		if (!matcher.matches()) {
			return false;
		}

		String variableName = matcher.group(1);

		if ((variableName == null) || variableName.equals("themeDisplay")) {
			return true;
		}

		Pattern pattern = Pattern.compile(
			"\\b[A-Z]\\w*\\s+" + variableName + "\\s*[=;]");

		matcher = pattern.matcher(content);

		return !matcher.find();
	}

	private boolean _isPermissionChecker(
		String content, String javaTermContent, String receiver) {

		if (receiver.endsWith(".getPermissionChecker()")) {
			return true;
		}

		if (!receiver.matches("\\w+")) {
			return false;
		}

		return Objects.equals(
			_getVariableType(content, javaTermContent, receiver),
			"PermissionChecker");
	}

	private boolean _isPortal(
		String content, String javaTermContent, String name) {

		if (name.equals("PortalUtil")) {
			return true;
		}

		return Objects.equals(
			_getVariableType(content, javaTermContent, name), "Portal");
	}

	private boolean _isPrivateMethodParameterRequestCompany(
			String content, List<JavaTermRange> javaTermRanges,
			JavaTerm javaTerm, String name, int depth)
		throws Exception {

		if (!javaTerm.isJavaMethod() || !javaTerm.isPrivate() ||
			!_hasParameter(javaTerm, name, "long")) {

			return false;
		}

		int index = _getParameterIndex(javaTerm, name);

		List<MethodCall> methodCalls = _getMethodCalls(
			content, javaTermRanges, javaTerm);

		if (ListUtil.isEmpty(methodCalls)) {
			return false;
		}

		for (MethodCall methodCall : methodCalls) {
			JavaTermRange callerJavaTermRange = methodCall._javaTermRange;

			if ((callerJavaTermRange == null) ||
				!_isRequestCompany(
					content, javaTermRanges, callerJavaTermRange._javaTerm,
					callerJavaTermRange._javaTerm.getContent(), null,
					_normalize(methodCall._parameters.get(index)), depth + 1)) {

				return false;
			}
		}

		return true;
	}

	private boolean _isRequestCompany(
			String content, List<JavaTermRange> javaTermRanges,
			JavaTerm javaTerm, String javaTermContent, String receiver,
			String parameter, int depth)
		throws Exception {

		if (depth > _MAX_DEPTH) {
			return false;
		}

		Matcher matcher = _getCompanyIdPattern.matcher(parameter);

		if (matcher.matches()) {
			String getter = matcher.group(2);
			String variableName = matcher.group(1);

			if (variableName.equals(receiver) &&
				((getter == null) || getter.equals("getUser()."))) {

				return true;
			}

			return Objects.equals(
				_getVariableType(content, javaTermContent, variableName),
				"ThemeDisplay");
		}

		matcher = _portalRequestCompanyPattern.matcher(parameter);

		if (matcher.matches()) {
			String methodName = matcher.group(2);

			if (methodName.equals("getCompanyId") !=
					(matcher.group(4) == null)) {

				return false;
			}

			return _isPortal(content, javaTermContent, matcher.group(1));
		}

		if (!parameter.matches("\\w+")) {
			return false;
		}

		int bodyStart = _getBodyStart(javaTerm, javaTermContent);

		if (bodyStart == -1) {
			return false;
		}

		Pattern pattern = Pattern.compile(
			"\n\t+(final )?(long|Long) " + Pattern.quote(parameter) +
				" =\\s*([^;]+);\n");

		matcher = pattern.matcher(javaTermContent);

		if (matcher.find(bodyStart - 1)) {
			Pattern assignmentPattern = Pattern.compile(
				"(?<![\\w.])" + Pattern.quote(parameter) +
					"\\s*(=[^=]|\\+=|-=|\\+\\+|--)");

			Matcher assignmentMatcher = assignmentPattern.matcher(
				javaTermContent);

			int count = 0;

			while (assignmentMatcher.find()) {
				count++;
			}

			if (count != 1) {
				return false;
			}

			return _isRequestCompany(
				content, javaTermRanges, javaTerm, javaTermContent, receiver,
				_normalize(matcher.group(3)), depth + 1);
		}

		return _isPrivateMethodParameterRequestCompany(
			content, javaTermRanges, javaTerm, parameter, depth);
	}

	private String _moveAfterIfStatement(
		String javaTermContent, String name, String indent,
		int declarationStart, int declarationEnd, int anchor) {

		int ifStart = _getIfStatementStart(javaTermContent, anchor);

		if ((ifStart == -1) || (ifStart < declarationEnd) ||
			!javaTermContent.startsWith(indent + "if (", ifStart)) {

			return javaTermContent;
		}

		int ifEnd = _getIfStatementEnd(javaTermContent, ifStart, indent);

		if ((ifEnd == -1) || !javaTermContent.startsWith("\n", ifEnd)) {
			return javaTermContent;
		}

		String following = javaTermContent.substring(declarationEnd, ifEnd);

		if (_countReferences(following, name, 0) > 0) {
			return javaTermContent;
		}

		for (String line :
				_getLines(javaTermContent.substring(declarationEnd, ifStart))) {

			if (!line.isEmpty() && !line.startsWith(indent)) {
				return javaTermContent;
			}
		}

		String declaration = javaTermContent.substring(
			declarationStart, declarationEnd);

		for (String variableName :
				_getVariableNames(
					declaration.substring(declaration.indexOf(" = ") + 3))) {

			if (_countReferences(following, variableName, 0) > 0) {
				return javaTermContent;
			}
		}

		int[] range = _getRemovalRange(
			javaTermContent, declarationStart, declarationEnd);

		String head = StringBundler.concat(
			javaTermContent.substring(0, range[0]),
			javaTermContent.substring(range[1], ifEnd + 1), declaration, "\n");

		String tail = _addEmptyLineAfterLastReference(
			javaTermContent.substring(ifEnd + 1), indent, name);

		return head + tail;
	}

	private String _normalize(String s) {
		s = StringUtil.removeChars(s, CharPool.NEW_LINE, CharPool.TAB);

		return StringUtil.trim(s);
	}

	private String _removeParameter(
		String javaTermContent, JavaTerm javaTerm, int index) {

		int x = javaTermContent.indexOf(javaTerm.getName() + "(");

		String signature = JavaSourceUtil.getMethodCall(javaTermContent, x);

		List<String> parameters = JavaSourceUtil.splitParameters(
			JavaSourceUtil.getParameters(signature));

		parameters.remove(index);

		String newSignature = StringBundler.concat(
			javaTerm.getName(), "(", StringUtil.merge(parameters, ", "), ")");

		int lineStart = javaTermContent.lastIndexOf(CharPool.NEW_LINE, x) + 1;

		int y = javaTermContent.indexOf(" {\n", x + signature.length());

		String afterSignature = _normalize(
			javaTermContent.substring(x + signature.length(), y));

		if (!afterSignature.isEmpty()) {
			afterSignature = " " + afterSignature;
		}

		String header = StringBundler.concat(
			javaTermContent.substring(lineStart, x), newSignature,
			afterSignature, " {");

		if (_getLineLength(header) > getMaxLineLength()) {
			return StringBundler.concat(
				javaTermContent.substring(0, x), newSignature,
				javaTermContent.substring(x + signature.length()));
		}

		y += 3;

		if (javaTermContent.startsWith("\n", y)) {
			y++;
		}

		return StringBundler.concat(
			javaTermContent.substring(0, lineStart), header, "\n",
			javaTermContent.substring(y));
	}

	private String _removeParameter(
		String content, MethodCall methodCall, int index,
		Map<String, String> unusedParameterNames) {

		List<String> parameters = new ArrayList<>(methodCall._parameters);

		String removedParameter = _normalize(parameters.remove(index));

		String name = methodCall._methodCall.substring(
			0, methodCall._methodCall.indexOf(CharPool.OPEN_PARENTHESIS));

		String newMethodCall = StringBundler.concat(
			name, "(", StringUtil.merge(parameters, ", "), ")");

		JavaTermRange callerJavaTermRange = methodCall._javaTermRange;

		int start = methodCall._start;

		if (callerJavaTermRange == null) {
			return StringBundler.concat(
				content.substring(0, start), newMethodCall,
				content.substring(start + methodCall._methodCall.length()));
		}

		JavaTerm callerJavaTerm = callerJavaTermRange._javaTerm;

		String callerJavaTermContent = callerJavaTerm.getContent();

		int x = start - callerJavaTermRange._start;

		String newCallerJavaTermContent = StringBundler.concat(
			callerJavaTermContent.substring(0, x), newMethodCall,
			callerJavaTermContent.substring(
				x + methodCall._methodCall.length()));

		for (String variableName : _getVariableNames(removedParameter)) {
			newCallerJavaTermContent = _cleanUpVariable(
				callerJavaTerm, newCallerJavaTermContent, variableName, x,
				false, unusedParameterNames, 0);
		}

		return StringBundler.concat(
			content.substring(0, callerJavaTermRange._start),
			newCallerJavaTermContent,
			content.substring(callerJavaTermRange._end));
	}

	private String _removeUnusedParameter(
			String fileName, String content,
			Map<String, String> unusedParameterNames)
		throws Exception {

		if (unusedParameterNames.isEmpty()) {
			return null;
		}

		JavaClass javaClass = JavaClassParser.parseJavaClass(fileName, content);

		List<JavaTermRange> javaTermRanges = new ArrayList<>();

		_addJavaTermRanges(content, javaClass, javaTermRanges);

		for (Map.Entry<String, String> entry :
				unusedParameterNames.entrySet()) {

			String parameterName = entry.getValue();

			for (JavaTermRange javaTermRange : javaTermRanges) {
				JavaTerm javaTerm = javaTermRange._javaTerm;

				if (!javaTerm.isJavaMethod() || !javaTerm.isPrivate() ||
					!Objects.equals(entry.getKey(), javaTerm.getName()) ||
					!_hasParameter(javaTerm, parameterName, null)) {

					continue;
				}

				String javaTermContent = javaTerm.getContent();

				int bodyStart = _getBodyStart(javaTerm, javaTermContent);

				List<MethodCall> methodCalls = _getMethodCalls(
					content, javaTermRanges, javaTerm);

				int count = 0;

				if (bodyStart != -1) {
					count = _countReferences(
						javaTermContent, parameterName, bodyStart);
				}

				if ((bodyStart == -1) || (methodCalls == null) || (count > 0)) {
					unusedParameterNames.remove(entry.getKey());

					return content;
				}

				int index = _getParameterIndex(javaTerm, parameterName);

				for (MethodCall methodCall : methodCalls) {
					if (!methodCall._matchesSignature) {
						continue;
					}

					return _removeParameter(
						content, methodCall, index, unusedParameterNames);
				}

				String newJavaTermContent = _removeParameter(
					javaTermContent, javaTerm, index);

				return StringBundler.concat(
					content.substring(0, javaTermRange._start),
					newJavaTermContent, content.substring(javaTermRange._end));
			}

			unusedParameterNames.remove(entry.getKey());

			return content;
		}

		return null;
	}

	private static final int _MAX_DEPTH = 3;

	private static final int _MAX_ITERATIONS = 50;

	private static final Pattern _getCompanyIdPattern = Pattern.compile(
		"(\\w+)\\.(getCompany\\(\\)\\.|getUser\\(\\)\\.)?getCompanyId\\(\\)");
	private static final Pattern _jspRequestCompanyPattern = Pattern.compile(
		"(company|themeDisplay|user)(\\.getCompany\\(\\)|\\.getUser\\(\\))?" +
			"\\.getCompanyId\\(\\)|(PortalUtil)\\.(getCompanyId\\(\\w+\\)|" +
				"(getCompany|getUser)\\(\\w+\\)\\.getCompanyId\\(\\))");
	private static final Pattern _portalRequestCompanyPattern = Pattern.compile(
		"(\\w+)\\.(getCompanyId|getCompany|getUser)\\(" +
			"([\\w.]+(?:\\(\\w*\\))?)\\)(\\.getCompanyId\\(\\))?");
	private static final Pattern _variableNamePattern = Pattern.compile(
		"(?<![\\w.])([a-z_]\\w*)(?![\\w(])");

	private static class JavaTermRange {

		private JavaTermRange(JavaTerm javaTerm, int start, int end) {
			_javaTerm = javaTerm;
			_start = start;
			_end = end;
		}

		private final int _end;
		private final JavaTerm _javaTerm;
		private final int _start;

	}

	private static class MethodCall {

		private MethodCall(
			JavaTermRange javaTermRange, String methodCall,
			List<String> parameters, int start, boolean matchesSignature) {

			_javaTermRange = javaTermRange;
			_methodCall = methodCall;
			_parameters = parameters;
			_start = start;
			_matchesSignature = matchesSignature;
		}

		private final JavaTermRange _javaTermRange;
		private final boolean _matchesSignature;
		private final String _methodCall;
		private final List<String> _parameters;
		private final int _start;

	}

}