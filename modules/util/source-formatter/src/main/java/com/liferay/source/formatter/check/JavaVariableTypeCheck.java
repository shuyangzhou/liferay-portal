/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.source.formatter.check.util.SourceUtil;
import com.liferay.source.formatter.parser.JavaClass;
import com.liferay.source.formatter.parser.JavaTerm;
import com.liferay.source.formatter.parser.JavaVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Hugo Huijser
 */
public class JavaVariableTypeCheck extends BaseJavaTermCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
		String fileName, String absolutePath, JavaTerm javaTerm,
		String fileContent) {

		JavaClass javaClass = (JavaClass)javaTerm;

		String classContent = javaClass.getContent();

		for (JavaTerm childJavaTerm : javaClass.getChildJavaTerms()) {
			if (!childJavaTerm.isJavaVariable()) {
				continue;
			}

			classContent = _checkFieldType(
				absolutePath, javaClass, classContent,
				(JavaVariable)childJavaTerm);
		}

		return classContent;
	}

	@Override
	protected String[] getCheckableJavaTermNames() {
		return new String[] {JAVA_CLASS};
	}

	private String _checkFieldType(
		String absolutePath, JavaClass javaClass, String classContent,
		JavaVariable javaVariable) {

		if (javaVariable.isPublic()) {
			return classContent;
		}

		String fieldType = _getFieldType(javaVariable);
		boolean isFinal = _containsNonaccessModifier(javaVariable, "final");

		if (!isFinal) {
			classContent = _formatDefaultValue(
				classContent, javaVariable, fieldType);
		}

		if (!javaVariable.isPrivate()) {
			return classContent;
		}

		if (isFinal) {
			if (javaClass.isAnonymous() || javaVariable.isStatic()) {
				return classContent;
			}

			JavaClass parentJavaClass = javaClass.getParentJavaClass();

			if (parentJavaClass != null) {
				return classContent;
			}

			if (_isImmutableField(fieldType, absolutePath) ||
				absolutePath.endsWith("ResourceImpl.java") ||
				fieldType.matches("Pattern(\\[\\])*") ||
				(fieldType.equals("Log") &&
				 !isExcludedPath(_STATIC_LOG_EXCLUDES, absolutePath))) {

				return _formatStaticableFieldType(
					classContent, javaVariable.getContent(), fieldType);
			}
		}
		else if (!_containsNonaccessModifier(javaVariable, "volatile")) {
			if (isAttributeValue(_CHECK_VOLATILE_FIELDS_KEY, absolutePath) &&
				_isVolatileField(javaClass, javaVariable)) {

				String javaVariableContent = javaVariable.getContent();

				String newJavaVariableContent = StringUtil.replaceFirst(
					javaVariableContent, fieldType, "volatile " + fieldType);

				return StringUtil.replace(
					classContent, javaVariableContent, newJavaVariableContent);
			}

			return _formatFinalableFieldType(
				classContent, javaClass, javaVariable, fieldType);
		}

		return classContent;
	}

	private boolean _containsNonaccessModifier(
		JavaVariable javaVariable, String modifier) {

		Pattern pattern = Pattern.compile(
			javaVariable.getAccessModifier() +
				" (((final|static|synchronized|transient|volatile)(\n| ))*)");

		Matcher matcher = pattern.matcher(javaVariable.getContent());

		if (matcher.find()) {
			String nonaccessModifiers = matcher.group(1);

			if (nonaccessModifiers.contains(modifier)) {
				return true;
			}
		}

		return false;
	}

	private String _formatDefaultValue(
		String classContent, JavaVariable javaVariable, String fieldType) {

		String defaultValue = null;

		if (StringUtil.isLowerCase(fieldType)) {
			Map<String, String> defaultPrimitiveValues =
				_getDefaultPrimitiveValues();

			defaultValue = defaultPrimitiveValues.get(fieldType);
		}
		else {
			defaultValue = StringPool.NULL;
		}

		Pattern isDefaultValuePattern = Pattern.compile(
			" =\\s+" + defaultValue + ";(\\s+)$");

		Matcher matcher = isDefaultValuePattern.matcher(
			javaVariable.getContent());

		if (matcher.find()) {
			return StringUtil.replace(
				classContent, javaVariable.getContent(),
				matcher.replaceFirst(";$1"));
		}

		return classContent;
	}

	private String _formatFinalableFieldType(
		String classContent, JavaClass javaClass, JavaVariable javaVariable,
		String fieldType) {

		if (javaVariable.hasAnnotation() ||
			!_isFinalableField(
				javaClass, javaVariable,
				_getAllChildJavaTerms(_getTopLevelJavaClass(javaClass)))) {

			return classContent;
		}

		String javaVariableContent = javaVariable.getContent();

		String newJavaVariableContent = StringUtil.replaceFirst(
			javaVariableContent, fieldType, "final " + fieldType);

		return StringUtil.replace(
			classContent, "\n" + javaVariableContent,
			"\n" + newJavaVariableContent);
	}

	private String _formatStaticableFieldType(
		String classContent, String javaVariableContent, String fieldType) {

		if (!javaVariableContent.contains(StringPool.EQUAL) ||
			(fieldType.endsWith("[]") &&
			 (javaVariableContent.contains(" new ") ||
			  javaVariableContent.contains("\tnew ")))) {

			return classContent;
		}

		String newJavaVariableContent = StringUtil.replaceFirst(
			javaVariableContent, "private final", "private static final");

		return StringUtil.replace(
			classContent, javaVariableContent, newJavaVariableContent);
	}

	private List<JavaTerm> _getAllChildJavaTerms(JavaClass javaClass) {
		List<JavaTerm> childJavaTerms = new ArrayList<>();

		for (JavaTerm childJavaTerm : javaClass.getChildJavaTerms()) {
			childJavaTerms.add(childJavaTerm);

			if (!childJavaTerm.isJavaClass()) {
				continue;
			}

			JavaClass childJavaClass = (JavaClass)childJavaTerm;

			childJavaTerms.addAll(_getAllChildJavaTerms(childJavaClass));
		}

		return childJavaTerms;
	}

	private Pattern _getAssignPattern(String fieldName) {
		StringBundler sb = new StringBundler(6);

		sb.append("(((\\+\\+( ?))|(--( ?)))");
		sb.append(fieldName);
		sb.append(")|((\\b|\\.)");
		sb.append(fieldName);
		sb.append("((( )((=(?!=))|(\\+=)|(-=)|(\\*=)|(/=)|(%=)))");
		sb.append("|(\\+\\+)|(--)|(( )((\\|=)|(&=)|(^=)))))");

		return Pattern.compile(sb.toString());
	}

	private synchronized Map<String, String> _getDefaultPrimitiveValues() {
		if (_defaultPrimitiveValues == null) {
			_defaultPrimitiveValues = MapUtil.fromArray(
				new String[] {
					"boolean", "false", "char", "'\\\\0'", "byte", "0",
					"double", "0\\.0", "float", "0\\.0", "int", "0", "long",
					"0", "short", "0"
				});
		}

		return _defaultPrimitiveValues;
	}

	private String _getFieldType(JavaVariable javaVariable) {
		StringBundler sb = new StringBundler(4);

		sb.append(javaVariable.getAccessModifier());
		sb.append(" (((final|static|synchronized|transient|volatile)(\n| ))*)");
		sb.append("([\\s\\S]*?)");
		sb.append(javaVariable.getName());

		Pattern pattern = Pattern.compile(sb.toString());

		Matcher matcher = pattern.matcher(javaVariable.getContent());

		if (matcher.find()) {
			return StringUtil.trim(matcher.group(5));
		}

		return null;
	}

	private JavaClass _getTopLevelJavaClass(JavaClass javaClass) {
		JavaClass parentJavaClass = javaClass;

		while (true) {
			if (parentJavaClass.getParentJavaClass() == null) {
				break;
			}

			parentJavaClass = parentJavaClass.getParentJavaClass();
		}

		return parentJavaClass;
	}

	private boolean _hasAssign(
		JavaClass javaClass, JavaTerm javaTerm, String fieldName,
		Pattern assignPattern) {

		String content = javaTerm.getContent();

		Matcher matcher = assignPattern.matcher(content);

		if (!_isShadowed(javaClass, javaTerm, fieldName)) {
			return matcher.find();
		}

		while (matcher.find()) {
			String prefix = StringUtil.trimTrailing(
				content.substring(
					0, content.indexOf(fieldName, matcher.start())));

			if (!prefix.endsWith(StringPool.PERIOD)) {
				continue;
			}

			String qualifier = StringUtil.trimTrailing(
				prefix.substring(0, prefix.length() - 1));

			if (!qualifier.endsWith("this")) {
				return true;
			}

			int x = qualifier.length() - 5;

			if ((x >= 0) &&
				((qualifier.charAt(x) == CharPool.PERIOD) ||
				 Character.isJavaIdentifierPart(qualifier.charAt(x)))) {

				return true;
			}
		}

		return false;
	}

	private boolean _hasSingleTopLevelAssign(
		String constructorContent, String fieldName, Pattern assignPattern) {

		Matcher matcher = assignPattern.matcher(constructorContent);

		int count = 0;

		while (matcher.find()) {
			count++;
		}

		if (count != 1) {
			return false;
		}

		Pattern topLevelAssignPattern = Pattern.compile(
			StringBundler.concat(
				"\n", SourceUtil.getIndent(constructorContent), "\t(this\\.)?",
				fieldName, " =[^=]"));

		Matcher topLevelAssignMatcher = topLevelAssignPattern.matcher(
			constructorContent);

		return topLevelAssignMatcher.find();
	}

	private boolean _isDelegatingConstructor(String constructorContent) {
		Matcher matcher = _delegatingConstructorPattern.matcher(
			constructorContent);

		return matcher.find();
	}

	private boolean _isEnclosingJavaClass(
		JavaClass javaClass, JavaTerm javaTerm) {

		JavaClass parentJavaClass = javaClass;

		while (parentJavaClass != null) {
			if (parentJavaClass.equals(javaTerm)) {
				return true;
			}

			parentJavaClass = parentJavaClass.getParentJavaClass();
		}

		return false;
	}

	private boolean _isFinalableField(
		JavaClass javaClass, JavaVariable javaVariable,
		List<JavaTerm> allChildJavaTerms) {

		String javaVariableContent = javaVariable.getContent();

		boolean hasInitialAssign = javaVariableContent.contains(" =");

		Pattern pattern = _getAssignPattern(javaVariable.getName());

		boolean hasInitializerAssign = false;

		for (JavaTerm childJavaTerm : allChildJavaTerms) {
			if (childJavaTerm.equals(javaVariable) ||
				_isEnclosingJavaClass(javaClass, childJavaTerm)) {

				continue;
			}

			boolean found = _hasAssign(
				javaClass, childJavaTerm, javaVariable.getName(), pattern);

			if (hasInitialAssign ||
				!_isInitializer(javaClass, childJavaTerm, javaVariable)) {

				if (found) {
					return false;
				}

				continue;
			}

			String content = childJavaTerm.getContent();

			if (childJavaTerm.isJavaStaticBlock()) {
				if (found) {
					if (hasInitializerAssign ||
						!_hasSingleTopLevelAssign(
							content, javaVariable.getName(), pattern)) {

						return false;
					}

					hasInitializerAssign = true;
				}
			}
			else if (_isDelegatingConstructor(content)) {
				if (found) {
					return false;
				}
			}
			else if (_hasSingleTopLevelAssign(
						content, javaVariable.getName(), pattern)) {

				hasInitializerAssign = true;
			}
			else {
				return false;
			}
		}

		if (hasInitialAssign || hasInitializerAssign) {
			return true;
		}

		return false;
	}

	private boolean _isImmutableField(String fieldType, String absolutePath) {
		List<String> immutableFieldTypes = getAttributeValues(
			_IMMUTABLE_FIELD_TYPES_KEY, absolutePath);

		for (String immutableFieldType : immutableFieldTypes) {
			if (fieldType.equals(immutableFieldType) ||
				fieldType.startsWith(immutableFieldType + "[]")) {

				return true;
			}
		}

		return false;
	}

	private boolean _isInitializer(
		JavaClass javaClass, JavaTerm javaTerm, JavaVariable javaVariable) {

		if (!javaClass.equals(javaTerm.getParentJavaClass())) {
			return false;
		}

		if (javaVariable.isStatic()) {
			return javaTerm.isJavaStaticBlock();
		}

		return javaTerm.isJavaConstructor();
	}

	private boolean _isShadowed(
		JavaClass javaClass, JavaTerm javaTerm, String fieldName) {

		JavaClass termJavaClass = javaTerm.getParentJavaClass();

		if (javaTerm.isJavaClass()) {
			termJavaClass = (JavaClass)javaTerm;
		}

		while ((termJavaClass != null) && !termJavaClass.equals(javaClass)) {
			for (JavaTerm childJavaTerm : termJavaClass.getChildJavaTerms()) {
				if (childJavaTerm.isJavaVariable() &&
					fieldName.equals(childJavaTerm.getName())) {

					return true;
				}
			}

			termJavaClass = termJavaClass.getParentJavaClass();
		}

		return false;
	}

	private boolean _isVolatileField(
		JavaClass javaClass, JavaVariable javaVariable) {

		for (JavaTerm childJavaTerm : javaClass.getChildJavaTerms()) {
			if (!childJavaTerm.isJavaMethod() ||
				!childJavaTerm.hasAnnotation("Modified")) {

				continue;
			}

			String methodContent = childJavaTerm.getContent();

			if (methodContent.contains("\t" + javaVariable.getName() + " =")) {
				return true;
			}
		}

		return false;
	}

	private static final String _CHECK_VOLATILE_FIELDS_KEY =
		"checkVolatileFields";

	private static final String _IMMUTABLE_FIELD_TYPES_KEY =
		"immutableFieldTypes";

	private static final String _STATIC_LOG_EXCLUDES = "static.log.excludes";

	private static final Pattern _delegatingConstructorPattern =
		Pattern.compile("\\{\n\\s*this\\(");

	private Map<String, String> _defaultPrimitiveValues;

}