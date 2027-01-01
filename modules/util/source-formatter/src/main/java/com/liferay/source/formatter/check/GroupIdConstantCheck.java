/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.source.formatter.check.util.JSPSourceUtil;
import com.liferay.source.formatter.check.util.JavaSourceUtil;
import com.liferay.source.formatter.check.util.SourceUtil;
import com.liferay.source.formatter.parser.JavaClass;
import com.liferay.source.formatter.parser.JavaClassParser;
import com.liferay.source.formatter.parser.JavaParameter;
import com.liferay.source.formatter.parser.JavaSignature;
import com.liferay.source.formatter.parser.JavaTerm;
import com.liferay.source.formatter.util.FileUtil;

import java.io.File;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class GroupIdConstantCheck extends BaseJSPTermsCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
			String fileName, String absolutePath, String content)
		throws Exception {

		if (!content.contains(_CONSTANT_COMPANY)) {
			return content;
		}

		if (fileName.endsWith(".java")) {
			return _formatJava(fileName, absolutePath, content);
		}

		return _formatJSP(fileName, absolutePath, content);
	}

	private void _addJavaClasses(
		JavaClass javaClass, List<JavaClass> javaClasses) {

		javaClasses.add(javaClass);

		for (JavaTerm javaTerm : javaClass.getChildJavaTerms()) {
			if (!javaTerm.isJavaClass()) {
				continue;
			}

			_addJavaClasses((JavaClass)javaTerm, javaClasses);
		}
	}

	private String _formatJSP(
			String fileName, String absolutePath, String content)
		throws Exception {

		List<String> importNames = _getJSPImportNames(fileName, content);

		List<Integer> positions = _getGroupIdPositions(
			absolutePath, content, importNames,
			Collections.<JavaClass>emptyList(), StringPool.BLANK);

		if (positions.isEmpty()) {
			return content;
		}

		if (importNames.contains(_CLASS_NAME_GROUP_CONSTANTS) ||
			importNames.contains(_MODEL_PACKAGE_NAME + ".*")) {

			return _replaceConstants(content, positions);
		}

		if (content.contains(_JSP_IMPORT_COMPANY_CONSTANTS)) {
			return StringUtil.replaceFirst(
				_replaceConstants(content, positions),
				_JSP_IMPORT_COMPANY_CONSTANTS,
				StringBundler.concat(
					_JSP_IMPORT_COMPANY_CONSTANTS, "<%@\npage import=\"",
					_CLASS_NAME_GROUP_CONSTANTS, "\" %>"));
		}

		for (int position : positions) {
			addMessage(
				fileName,
				StringBundler.concat(
					"Import \"GroupConstants\" and use \"", _CONSTANT_GROUP,
					"\" instead of \"", _CONSTANT_COMPANY, "\" for a group ID"),
				getLineNumber(content, position));
		}

		return content;
	}

	private String _formatJava(
			String fileName, String absolutePath, String content)
		throws Exception {

		List<JavaClass> javaClasses = new ArrayList<>();

		_addJavaClasses(
			JavaClassParser.parseJavaClass(fileName, content), javaClasses);

		String packageName = JavaSourceUtil.getPackageName(content);

		String newContent = _replaceConstants(
			content,
			_getGroupIdPositions(
				absolutePath, content, JavaSourceUtil.getImportNames(content),
				javaClasses, packageName));

		if (content.equals(newContent) ||
			packageName.equals(_MODEL_PACKAGE_NAME)) {

			return newContent;
		}

		return JavaSourceUtil.addImports(
			newContent, _CLASS_NAME_GROUP_CONSTANTS);
	}

	private int _getClosePosition(String s, int start) {
		int level = 0;

		for (int i = start; i < s.length(); i++) {
			char c = s.charAt(i);

			if ((c == CharPool.OPEN_CURLY_BRACE) ||
				(c == CharPool.OPEN_PARENTHESIS)) {

				level++;
			}
			else if ((c == CharPool.CLOSE_CURLY_BRACE) ||
					 (c == CharPool.CLOSE_PARENTHESIS)) {

				if (level == 0) {
					return i;
				}

				level--;
			}
		}

		return -1;
	}

	private List<Integer> _getGroupIdPositions(
			String absolutePath, String content, List<String> importNames,
			List<JavaClass> javaClasses, String packageName)
		throws Exception {

		List<Integer> positions = new ArrayList<>();

		String maskedContent = _maskCommentsAndStrings(content);

		Matcher matcher = _companyConstantPattern.matcher(maskedContent);

		while (matcher.find()) {
			String leadingContent = StringUtil.trimTrailing(
				maskedContent.substring(0, matcher.start()));
			String trailingContent = StringUtil.trimLeading(
				maskedContent.substring(matcher.end()));

			if (!_isGroupOperand(leadingContent, trailingContent) &&
				(!leadingContent.matches("(?s).*[({,]") ||
				 !trailingContent.matches("(?s)[)},].*") ||
				 !_isGroupElement(
					 absolutePath, content, matcher.end(), importNames,
					 javaClasses, maskedContent, packageName,
					 matcher.start()))) {

				continue;
			}

			positions.add(matcher.start());
		}

		return positions;
	}

	private List<String> _getJSPImportNames(String fileName, String content)
		throws Exception {

		List<String> importNames = new ArrayList<>();

		populateContentsMap(fileName, content);

		List<String> fileNames = new ArrayList<>();

		fileNames.add(fileName);

		Map<String, String> contentsMap = getContentsMap();

		for (String includedFileName :
				JSPSourceUtil.addIncludedAndReferencedFileNames(
					fileNames, new HashSet<String>(), contentsMap,
					StringPool.BLANK)) {

			String includedContent = contentsMap.get(
				StringUtil.replace(
					includedFileName, CharPool.BACK_SLASH, CharPool.SLASH));

			if (includedContent == null) {
				continue;
			}

			Matcher matcher = _jspImportPattern.matcher(includedContent);

			while (matcher.find()) {
				importNames.add(matcher.group(1));
			}
		}

		return importNames;
	}

	private JavaClass _getJavaClass(
			String absolutePath, String className, List<String> importNames,
			List<JavaClass> javaClasses, String packageName)
		throws Exception {

		for (JavaClass javaClass : javaClasses) {
			if (className.equals(javaClass.getName())) {
				return javaClass;
			}
		}

		File file = JavaSourceUtil.getJavaFile(
			JavaSourceUtil.getPackageName(className, packageName, importNames) +
				"." + className,
			SourceUtil.getRootDirName(absolutePath),
			getBundleSymbolicNamesMap(absolutePath));

		if (file == null) {
			return null;
		}

		return JavaClassParser.parseJavaClass(
			SourceUtil.getAbsolutePath(file), FileUtil.read(file));
	}

	private int _getOpenPosition(int end, String s) {
		int level = 0;

		for (int i = end - 1; i >= 0; i--) {
			char c = s.charAt(i);

			if ((c == CharPool.CLOSE_CURLY_BRACE) ||
				(c == CharPool.CLOSE_PARENTHESIS)) {

				level++;
			}
			else if ((c == CharPool.OPEN_CURLY_BRACE) ||
					 (c == CharPool.OPEN_PARENTHESIS)) {

				if (level == 0) {
					return i;
				}

				level--;
			}
		}

		return -1;
	}

	private String _getRightOperand(String s) {
		int level = 0;

		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);

			if (c == CharPool.OPEN_PARENTHESIS) {
				level++;
			}
			else if ((level > 0) && (c == CharPool.CLOSE_PARENTHESIS)) {
				level--;
			}
			else if ((level == 0) && ("%&),:;?|}".indexOf(c) != -1)) {
				return s.substring(0, i);
			}
		}

		return s;
	}

	private String _getVariableTypeName(
		String maskedContent, String variableName) {

		String variableTypeName = null;

		Pattern pattern = Pattern.compile(
			"\\b([A-Z]\\w*)(?:<[^;()]*>)?\\s+" + variableName + "\\s*[;=),:]");

		Matcher matcher = pattern.matcher(maskedContent);

		while (matcher.find()) {
			if ((variableTypeName != null) &&
				!variableTypeName.equals(matcher.group(1))) {

				return null;
			}

			variableTypeName = matcher.group(1);
		}

		return variableTypeName;
	}

	private boolean _hasArrayParameterForId(
		List<String> elements, List<JavaParameter> javaParameters) {

		for (int i = 0; i < elements.size(); i++) {
			String element = elements.get(i);

			JavaParameter javaParameter = javaParameters.get(i);

			String parameterType = javaParameter.getParameterType();

			if (element.matches("[\\w.]+Id(\\(\\))?") &&
				parameterType.endsWith("[]")) {

				return true;
			}
		}

		return false;
	}

	private boolean _isAnyGroupExpression(List<String> expressions) {
		for (String expression : expressions) {
			if (_isGroupExpression(expression, "groupId")) {
				return true;
			}
		}

		return false;
	}

	private boolean _isGroupElement(
			String absolutePath, String content, int end,
			List<String> importNames, List<JavaClass> javaClasses,
			String maskedContent, String packageName, int start)
		throws Exception {

		int closePosition = _getClosePosition(maskedContent, end);
		int openPosition = _getOpenPosition(start, maskedContent);

		if ((closePosition == -1) || (openPosition == -1)) {
			return false;
		}

		List<String> elements = JavaSourceUtil.splitParameters(
			content.substring(openPosition + 1, closePosition));

		String leadingContent = StringUtil.trimTrailing(
			maskedContent.substring(0, openPosition));

		if (maskedContent.charAt(openPosition) == CharPool.OPEN_CURLY_BRACE) {
			if (leadingContent.endsWith("]") || leadingContent.endsWith("=")) {
				return _isAnyGroupExpression(elements);
			}

			return false;
		}

		Matcher matcher = _methodNamePattern.matcher(leadingContent);

		if (!matcher.find()) {
			return false;
		}

		String methodName = matcher.group(1);

		if (methodName.equals("assertEquals")) {
			return _isAnyGroupExpression(elements);
		}

		List<String> leadingElements = JavaSourceUtil.splitParameters(
			content.substring(openPosition + 1, end));

		int index = leadingElements.size() - 1;

		if (index > 0) {
			String previousElement = elements.get(index - 1);

			if (previousElement.matches("\"(groupId|\\w*GroupId)\"")) {
				return true;
			}
		}

		String qualifier = StringUtil.trimTrailing(
			leadingContent.substring(0, matcher.start()));

		if (qualifier.matches("(?s).*\\bArrayUtil\\.") &&
			(methodName.equals("append") || methodName.equals("contains"))) {

			return _isGroupExpression(elements.get(0), "groupIds");
		}

		return _isGroupParameter(
			absolutePath, elements, importNames, index, javaClasses,
			maskedContent, methodName, packageName, qualifier);
	}

	private boolean _isGroupExpression(String expression, String name) {
		expression = StringUtil.trimTrailing(expression);

		boolean methodCall = expression.endsWith(")");

		if (methodCall) {
			expression = expression.substring(
				0,
				Math.max(
					0, _getOpenPosition(expression.length() - 1, expression)));
		}

		Matcher matcher = _lastNamePattern.matcher(expression);

		if (!matcher.find()) {
			return false;
		}

		String lastName = matcher.group();

		if (methodCall && !lastName.startsWith("get")) {
			return false;
		}

		return _isGroupName(name, lastName);
	}

	private boolean _isGroupName(String name, String s) {
		if (s.endsWith(StringUtil.upperCaseFirstLetter(name)) ||
			s.equals(name) || s.equals("_" + name)) {

			return true;
		}

		return false;
	}

	private boolean _isGroupOperand(
		String leadingContent, String trailingContent) {

		if (leadingContent.endsWith("==") || leadingContent.endsWith("!=")) {
			return _isGroupExpression(
				leadingContent.substring(0, leadingContent.length() - 2),
				"groupId");
		}

		if (trailingContent.startsWith("==") ||
			trailingContent.startsWith("!=")) {

			return _isGroupExpression(
				_getRightOperand(trailingContent.substring(2)), "groupId");
		}

		if (leadingContent.endsWith("=") && trailingContent.startsWith(";")) {
			return _isGroupExpression(
				leadingContent.substring(0, leadingContent.length() - 1),
				"groupId");
		}

		return false;
	}

	private boolean _isGroupParameter(
			String absolutePath, List<String> elements,
			List<String> importNames, int index, List<JavaClass> javaClasses,
			String maskedContent, String methodName, String packageName,
			String qualifier)
		throws Exception {

		List<JavaClass> declaringJavaClasses = javaClasses;

		if (qualifier.endsWith(".")) {
			Matcher matcher = _variableNamePattern.matcher(qualifier);

			if (!matcher.find()) {
				return false;
			}

			String qualifierName = matcher.group(1);

			String className = qualifierName;

			if (!Character.isUpperCase(qualifierName.charAt(0))) {
				className = _getVariableTypeName(maskedContent, qualifierName);
			}

			if (className == null) {
				return false;
			}

			declaringJavaClasses = Collections.singletonList(
				_getJavaClass(
					absolutePath, className, importNames, javaClasses,
					packageName));
		}
		else if (qualifier.matches("(?s).*\\bnew")) {
			declaringJavaClasses = Collections.singletonList(
				_getJavaClass(
					absolutePath, methodName, importNames, javaClasses,
					packageName));
		}
		else if (qualifier.endsWith(">") && !qualifier.endsWith("->")) {
			return false;
		}

		boolean groupParameter = false;

		for (JavaClass javaClass : declaringJavaClasses) {
			if (javaClass == null) {
				return false;
			}

			for (JavaTerm javaTerm : javaClass.getChildJavaTerms()) {
				if ((!javaTerm.isJavaConstructor() &&
					 !javaTerm.isJavaMethod()) ||
					!Objects.equals(javaTerm.getName(), methodName)) {

					continue;
				}

				JavaSignature javaSignature = javaTerm.getSignature();

				List<JavaParameter> javaParameters =
					javaSignature.getParameters();

				if ((javaParameters.size() != elements.size()) ||
					_hasArrayParameterForId(elements, javaParameters)) {

					continue;
				}

				JavaParameter javaParameter = javaParameters.get(index);

				String parameterName = javaParameter.getParameterName();

				if (!_isGroupName("groupId", parameterName) &&
					!_isGroupName("groupIds", parameterName)) {

					return false;
				}

				groupParameter = true;
			}
		}

		return groupParameter;
	}

	private String _maskCommentsAndStrings(String content) {
		char[] chars = content.toCharArray();
		Matcher matcher = _commentOrStringPattern.matcher(content);

		while (matcher.find()) {
			Arrays.fill(chars, matcher.start(), matcher.end(), CharPool.POUND);
		}

		return new String(chars);
	}

	private String _replaceConstants(String content, List<Integer> positions) {
		for (int i = positions.size() - 1; i >= 0; i--) {
			content = StringUtil.replaceFirst(
				content, _CONSTANT_COMPANY, _CONSTANT_GROUP, positions.get(i));
		}

		return content;
	}

	private static final String _CLASS_NAME_GROUP_CONSTANTS =
		"com.liferay.portal.kernel.model.GroupConstants";

	private static final String _CONSTANT_COMPANY = "CompanyConstants.SYSTEM";

	private static final String _CONSTANT_GROUP =
		"GroupConstants.DEFAULT_PARENT_GROUP_ID";

	private static final String _JSP_IMPORT_COMPANY_CONSTANTS =
		"page import=\"com.liferay.portal.kernel.model.CompanyConstants\" %>";

	private static final String _MODEL_PACKAGE_NAME =
		"com.liferay.portal.kernel.model";

	private static final Pattern _commentOrStringPattern = Pattern.compile(
		"(?s)/\\*.*?\\*/|//[^\n]*|\"\"\".*?\"\"\"|" +
			"(?<!%>)\"(?!<%)(?:\\\\.|[^\"\\\\\n])*\"|" +
				"(?<!%>)'(?!<%)(?:\\\\.|[^'\\\\\n])*'");
	private static final Pattern _companyConstantPattern = Pattern.compile(
		"(?<![\\w.])CompanyConstants\\.SYSTEM\\b");
	private static final Pattern _jspImportPattern = Pattern.compile(
		"(?:page|tag) import=\"([\\w.*]+)\"");
	private static final Pattern _lastNamePattern = Pattern.compile("\\w+$");
	private static final Pattern _methodNamePattern = Pattern.compile(
		"\\b(\\w+)(?:<[^()]*>)?$");
	private static final Pattern _variableNamePattern = Pattern.compile(
		"(?<![\\w.])(\\w+)\\s*\\.$");

}