/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.tools.ImportsFormatter;
import com.liferay.portal.tools.JavaImportsFormatter;
import com.liferay.source.formatter.check.util.JavaSourceUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaDeleteAfterTestRunCheck extends BaseFileCheck {

	@Override
	protected String doProcess(
			String fileName, String absolutePath, String content)
		throws Exception {

		if ((!absolutePath.contains("/src/testIntegration/") &&
			 !absolutePath.contains("/test/integration/")) ||
			content.contains("@generated")) {

			return content;
		}

		String newContent = content;

		while (true) {
			String movedContent = _moveDeletes(newContent);

			if (movedContent == null) {
				break;
			}

			newContent = movedContent;
		}

		if (newContent.equals(content)) {
			return content;
		}

		newContent = JavaSourceUtil.addImports(
			newContent,
			"com.liferay.portal.kernel.test.rule.DeleteAfterTestRun");

		ImportsFormatter importsFormatter = new JavaImportsFormatter();

		return importsFormatter.format(
			newContent, JavaSourceUtil.getPackageName(newContent),
			JavaSourceUtil.getClassName(fileName));
	}

	private void _addDeleteAfterTestRun(
		List<String> lines, FieldInfo field, int bodyStartLine) {

		List<Integer> annotationLines = field.getAnnotationLines();
		List<String> annotationNames = field.getAnnotationNames();

		int insertLine = field.getFieldLine();

		for (int i = 0; i < annotationNames.size(); i++) {
			String annotationName = annotationNames.get(i);

			if (annotationName.compareToIgnoreCase("DeleteAfterTestRun") > 0) {
				insertLine = annotationLines.get(i);

				break;
			}
		}

		int startLine = field.getAnnotationStartLine();

		int nextLine = field.getEndLine() + 1;

		if ((nextLine < lines.size()) && !_isBlankOrClosing(lines, nextLine)) {
			lines.add(nextLine, "");
		}

		lines.add(insertLine, "\t@DeleteAfterTestRun");

		int previousLine = startLine - 1;

		if ((previousLine > bodyStartLine) &&
			!_isBlankOrClosing(lines, previousLine)) {

			lines.add(startLine, "");
		}
	}

	private List<Integer> _getAnnotationLines(List<String> lines, int line) {
		List<Integer> annotationLines = new ArrayList<>();

		for (int i = line - 1; i >= 0; i--) {
			String annotationLine = lines.get(i);

			if (annotationLine.startsWith("\t@")) {
				annotationLines.add(0, i);
			}
			else if (!annotationLine.startsWith("\t\t") &&
					 !annotationLine.equals("\t)")) {

				break;
			}
		}

		return annotationLines;
	}

	private List<String> _getAnnotationNames(
		List<String> lines, List<Integer> annotationLines) {

		List<String> annotationNames = new ArrayList<>();

		for (int annotationLine : annotationLines) {
			Matcher matcher = _annotationPattern.matcher(
				lines.get(annotationLine));

			matcher.find();

			annotationNames.add(matcher.group(1));
		}

		return annotationNames;
	}

	private DeleteInfo _getDelete(
		String statement, Map<String, FieldInfo> fields) {

		String normalizedStatement = statement.replaceAll("\\s+", " ");

		normalizedStatement = StringUtil.replace(
			normalizedStatement, "( ", "(");
		normalizedStatement = StringUtil.replace(
			normalizedStatement, " )", ")");
		normalizedStatement = StringUtil.replace(
			normalizedStatement, ". ", ".");

		Matcher matcher = _deletePattern.matcher(normalizedStatement);

		boolean collection = false;

		String fieldName = null;
		String modelName = null;
		String serviceName = null;

		if (matcher.matches()) {
			fieldName = matcher.group("field");
			modelName = matcher.group("model");
			serviceName = matcher.group("service");
		}
		else {
			matcher = _ifPattern.matcher(normalizedStatement);

			if (matcher.matches()) {
				fieldName = matcher.group("field");
				modelName = matcher.group("model");
				serviceName = matcher.group("service");
			}
			else {
				matcher = _forPattern.matcher(normalizedStatement);

				if (!matcher.matches()) {
					return null;
				}

				collection = true;
				fieldName = matcher.group("field");
				modelName = matcher.group("model");
				serviceName = matcher.group("service");

				String typeName = matcher.group("type");

				if (!typeName.equals(modelName)) {
					return null;
				}
			}
		}

		FieldInfo field = fields.get(fieldName);

		if ((field == null) || !field.isPrivate() ||
			(field.isCollection() != collection) ||
			!modelName.equals(field.getModelName()) ||
			modelName.equals("Company")) {

			return null;
		}

		List<String> annotationNames = field.getAnnotationNames();

		if (annotationNames.contains("DeleteAfterTestRun")) {
			return null;
		}

		return new DeleteInfo(field, serviceName);
	}

	private int _getEndLine(List<String> lines, int line) {
		for (int i = line; i < lines.size(); i++) {
			String lineContent = lines.get(i);

			if (lineContent.endsWith(";")) {
				return i;
			}
		}

		return line;
	}

	private List<FieldInfo> _getFields(List<String> lines, int startLine) {
		List<FieldInfo> fields = new ArrayList<>();

		for (int i = startLine; i < lines.size(); i++) {
			String line = lines.get(i);

			Matcher matcher = _fieldPattern.matcher(line);

			if (!matcher.matches() && ((i + 1) < lines.size())) {
				String nextLine = lines.get(i + 1);

				if (nextLine.startsWith("\t\t")) {
					matcher = _fieldPattern.matcher(
						line + " " + nextLine.trim());
				}
			}

			if (!matcher.matches()) {
				continue;
			}

			String modelName = matcher.group("model");
			boolean collection = false;

			if (matcher.group("itemModel") != null) {
				modelName = matcher.group("itemModel");
				collection = true;
			}
			else if (matcher.group("array") != null) {
				collection = true;
			}

			List<Integer> annotationLines = _getAnnotationLines(lines, i);

			List<String> annotationNames = _getAnnotationNames(
				lines, annotationLines);

			int annotationStartLine = i;

			if (!annotationLines.isEmpty()) {
				annotationStartLine = annotationLines.get(0);
			}

			String access = matcher.group("access");

			boolean isPrivate = Objects.equals(access, "private");

			fields.add(
				new FieldInfo(
					annotationLines, annotationNames, annotationStartLine,
					collection, _getEndLine(lines, i), i, modelName,
					matcher.group("name"), isPrivate, fields.size()));
		}

		return fields;
	}

	private int _getMethodEndLine(List<String> lines, int signatureLine) {
		for (int i = signatureLine + 1; i < lines.size(); i++) {
			String line = lines.get(i);

			if (line.equals("\t}")) {
				return i;
			}
		}

		return -1;
	}

	private int _getRank(String modelName) {
		for (int i = 0; i < _RANKED_MODEL_NAMES.length; i++) {
			if (modelName.equals(_RANKED_MODEL_NAMES[i])) {
				return i + 1;
			}
		}

		return 0;
	}

	private List<int[]> _getStatementRanges(String body) {
		List<int[]> ranges = new ArrayList<>();

		int length = body.length();
		int start = -1;
		int parenthesesLevel = 0;
		int braceLevel = 0;
		int i = 0;

		while (i < length) {
			char c = body.charAt(i);

			if (start == -1) {
				if (Character.isWhitespace(c)) {
					i++;

					continue;
				}

				start = i;
			}

			if ((c == '"') || (c == '\'')) {
				i = _skipLiteral(body, i);

				continue;
			}

			if ((c == '/') && ((i + 1) < length)) {
				char next = body.charAt(i + 1);

				if (next == '/') {
					i = body.indexOf('\n', i);

					if (i == -1) {
						i = length;
					}

					continue;
				}

				if (next == '*') {
					i = body.indexOf("*/", i + 2);

					if (i == -1) {
						i = length;
					}
					else {
						i += 2;
					}

					continue;
				}
			}

			if ((c == '(') || (c == '[')) {
				parenthesesLevel++;
			}
			else if ((c == ')') || (c == ']')) {
				parenthesesLevel--;
			}
			else if (c == '{') {
				braceLevel++;
			}
			else if ((c == ';') && (parenthesesLevel == 0) &&
					 (braceLevel == 0)) {

				ranges.add(new int[] {start, i + 1});

				start = -1;
			}
			else if (c == '}') {
				braceLevel--;

				if ((braceLevel == 0) && (parenthesesLevel == 0) &&
					_isStatementEnd(body, i + 1)) {

					ranges.add(new int[] {start, i + 1});

					start = -1;
				}
			}

			i++;
		}

		if (start != -1) {
			ranges.add(new int[] {start, length});
		}

		return ranges;
	}

	private boolean _isBefore(FieldInfo field1, FieldInfo field2) {
		String modelName1 = field1.getModelName();

		if (modelName1.equals(field2.getModelName())) {
			if (field1.getIndex() < field2.getIndex()) {
				return true;
			}

			return false;
		}

		int rank1 = _getRank(modelName1);
		int rank2 = _getRank(field2.getModelName());

		if ((rank1 == 0) && (rank2 == 0)) {
			return false;
		}

		if (rank1 < rank2) {
			return true;
		}

		return false;
	}

	private boolean _isBlankOrClosing(List<String> lines, int line) {
		String lineContent = lines.get(line);

		if (lineContent.isEmpty() || lineContent.equals("}")) {
			return true;
		}

		return false;
	}

	private boolean _isReferenced(
		List<String> lines, FieldInfo field, String fieldName) {

		Pattern pattern = Pattern.compile("\\b" + fieldName + "\\b");

		for (int i = 0; i < lines.size(); i++) {
			if ((i >= field.getAnnotationStartLine()) &&
				(i <= field.getEndLine())) {

				continue;
			}

			Matcher matcher = pattern.matcher(lines.get(i));

			if (matcher.find()) {
				return true;
			}
		}

		return false;
	}

	private boolean _isStatementEnd(String body, int pos) {
		while (pos < body.length()) {
			char c = body.charAt(pos);

			if (!Character.isWhitespace(c)) {
				if ((c == ';') || (c == ',') || (c == ')')) {
					return false;
				}

				return true;
			}

			pos++;
		}

		return true;
	}

	private boolean _isValidOrder(
		List<DeleteInfo> deletes, List<FieldInfo> fields) {

		Set<FieldInfo> movedFields = new HashSet<>();

		for (DeleteInfo delete : deletes) {
			movedFields.add(delete.getField());
		}

		for (int i = 0; i < deletes.size(); i++) {
			DeleteInfo delete1 = deletes.get(i);

			for (int j = i + 1; j < deletes.size(); j++) {
				DeleteInfo delete2 = deletes.get(j);

				if (!_isBefore(delete1.getField(), delete2.getField())) {
					return false;
				}
			}

			for (FieldInfo field : fields) {
				List<String> annotationNames = field.getAnnotationNames();

				if (!movedFields.contains(field) &&
					annotationNames.contains("DeleteAfterTestRun") &&
					!_isBefore(delete1.getField(), field)) {

					return false;
				}
			}
		}

		return true;
	}

	private boolean _moveDeletes(
		List<String> lines, int methodStartLine, List<String> annotationNames,
		int signatureLine, String methodName, boolean extendsClass,
		int bodyStartLine) {

		int endLine = _getMethodEndLine(lines, signatureLine);

		if (endLine == -1) {
			return false;
		}

		String body = StringUtil.merge(
			lines.subList(signatureLine + 1, endLine), "\n");

		List<FieldInfo> fields = _getFields(lines, bodyStartLine + 1);

		Map<String, FieldInfo> fieldMap = new HashMap<>();

		for (FieldInfo field : fields) {
			fieldMap.put(field.getName(), field);
		}

		List<int[]> ranges = _getStatementRanges(body);

		List<DeleteInfo> deletes = new ArrayList<>();

		int firstMovedIndex = ranges.size();

		while (firstMovedIndex > 0) {
			int[] range = ranges.get(firstMovedIndex - 1);

			DeleteInfo delete = _getDelete(
				body.substring(range[0], range[1]), fieldMap);

			if (delete == null) {
				break;
			}

			deletes.add(0, delete);

			firstMovedIndex--;
		}

		if (deletes.isEmpty()) {
			return false;
		}

		boolean override = annotationNames.contains("Override");

		if ((firstMovedIndex == 0) && override) {
			return false;
		}

		boolean superCallOnly = false;

		if (extendsClass) {
			if (firstMovedIndex == 0) {
				return false;
			}

			int[] range = ranges.get(0);

			String superCall = "super." + methodName + "();";

			if (!superCall.equals(body.substring(range[0], range[1]))) {
				return false;
			}

			superCallOnly = firstMovedIndex == 1;
		}

		for (DeleteInfo delete : deletes) {
			FieldInfo field = delete.getField();

			if (field.getFieldLine() < endLine) {
				return false;
			}
		}

		if (!_isValidOrder(deletes, fields)) {
			return false;
		}

		List<String> removableNames = new ArrayList<>();
		List<String> movedNames = new ArrayList<>();

		for (DeleteInfo delete : deletes) {
			FieldInfo field = delete.getField();

			movedNames.add(field.getName());

			String serviceName = delete.getServiceName();

			if (!serviceName.startsWith("_") ||
				removableNames.contains(serviceName)) {

				continue;
			}

			removableNames.add(serviceName);
		}

		if ((firstMovedIndex == 0) || superCallOnly) {
			_removeLines(lines, methodStartLine, endLine);
		}
		else {
			int[] range = ranges.get(firstMovedIndex - 1);

			String newBody = body.substring(0, range[1]);

			for (int i = endLine - 1; i > signatureLine; i--) {
				lines.remove(i);
			}

			lines.addAll(
				signatureLine + 1, Arrays.asList(newBody.split("\n", -1)));
		}

		_updateFields(lines, bodyStartLine, movedNames, removableNames);

		return true;
	}

	private String _moveDeletes(String content) {
		Matcher classMatcher = _classPattern.matcher(content);

		if (!classMatcher.find()) {
			return null;
		}

		int classEnd = classMatcher.end();
		String header = classMatcher.group("header");

		if (classMatcher.find()) {
			return null;
		}

		boolean extendsClass = header.contains("extends");

		int bodyStartLine = StringUtil.count(
			content.substring(0, classEnd), "\n");

		List<String> lines = new ArrayList<>(
			Arrays.asList(content.split("\n", -1)));

		for (int i = bodyStartLine + 1; i < lines.size(); i++) {
			Matcher methodMatcher = _methodPattern.matcher(lines.get(i));

			if (!methodMatcher.matches()) {
				continue;
			}

			List<Integer> annotationLines = _getAnnotationLines(lines, i);

			List<String> annotationNames = _getAnnotationNames(
				lines, annotationLines);

			if (!annotationNames.contains("After")) {
				continue;
			}

			if (_moveDeletes(
					lines, annotationLines.get(0), annotationNames, i,
					methodMatcher.group("name"), extendsClass, bodyStartLine)) {

				return StringUtil.merge(lines, "\n");
			}
		}

		return null;
	}

	private void _removeLines(List<String> lines, int startLine, int endLine) {
		int removeEndLine = endLine;

		int nextLine = endLine + 1;

		if (nextLine < lines.size()) {
			String nextLineContent = lines.get(nextLine);

			if (nextLineContent.isEmpty()) {
				removeEndLine = nextLine;
			}
		}

		for (int i = removeEndLine; i >= startLine; i--) {
			lines.remove(i);
		}
	}

	private int _skipLiteral(String s, int pos) {
		char quote = s.charAt(pos);

		if (s.startsWith("\"\"\"", pos)) {
			int end = s.indexOf("\"\"\"", pos + 3);

			if (end == -1) {
				return s.length();
			}

			return end + 3;
		}

		int i = pos + 1;

		while (i < s.length()) {
			char c = s.charAt(i);

			if (c == '\\') {
				i += 2;

				continue;
			}

			if (c == quote) {
				return i + 1;
			}

			i++;
		}

		return s.length();
	}

	private void _updateFields(
		List<String> lines, int bodyStartLine, List<String> movedNames,
		List<String> removableNames) {

		List<FieldInfo> fields = _getFields(lines, bodyStartLine + 1);

		for (int i = fields.size() - 1; i >= 0; i--) {
			FieldInfo field = fields.get(i);

			String fieldName = field.getName();

			List<String> annotationNames = field.getAnnotationNames();

			if (movedNames.contains(fieldName)) {
				_addDeleteAfterTestRun(lines, field, bodyStartLine);
			}
			else if (removableNames.contains(fieldName) && field.isPrivate() &&
					 annotationNames.contains("Inject") &&
					 !_isReferenced(lines, field, fieldName)) {

				_removeLines(
					lines, field.getAnnotationStartLine(), field.getEndLine());
			}
		}
	}

	private static final String[] _RANKED_MODEL_NAMES = {
		"User", "Organization", "Role", "UserGroup", "Group", "LayoutPrototype",
		"LayoutSetPrototype", "Company"
	};

	private static final String _SERVICE_REGEX =
		"(?<service>_\\w+LocalService|\\w+LocalServiceUtil|GroupTestUtil)";

	private static final Pattern _annotationPattern = Pattern.compile(
		"^\t@(\\w+)");
	private static final Pattern _classPattern = Pattern.compile(
		"(?m)^(?<header>(?:(?:public|abstract|final) )*class \\w+[^{;]*)\\{");
	private static final Pattern _deletePattern = Pattern.compile(
		StringBundler.concat(
			"^", _SERVICE_REGEX, "\\.delete(?<model>\\w+)\\((?<field>_\\w+)",
			"(?:\\.get\\w*Id\\(\\))?\\);$"));
	private static final Pattern _fieldPattern = Pattern.compile(
		StringBundler.concat(
			"^\t(?:(?<access>private|protected|public) )?(?:final )?",
			"(?:(?:List|Collection|Set)<(?<itemModel>[A-Z]\\w*)>|",
			"(?<model>[A-Z]\\w*)(?<array>\\[\\])?) (?<name>\\w+)(?: =.*|;)$"));
	private static final Pattern _forPattern = Pattern.compile(
		StringBundler.concat(
			"^for \\((?<type>[A-Z]\\w*) (?<variable>\\w+) : ",
			"(?<field>_\\w+)\\) \\{ ", _SERVICE_REGEX,
			"\\.delete(?<model>\\w+)\\(\\k<variable>",
			"(?:\\.get\\w*Id\\(\\))?\\); \\}$"));
	private static final Pattern _ifPattern = Pattern.compile(
		StringBundler.concat(
			"^if \\((?<field>_\\w+) != null\\) \\{ ", _SERVICE_REGEX,
			"\\.delete(?<model>\\w+)\\(\\k<field>(?:\\.get\\w*Id\\(\\))?\\); ",
			"\\}$"));
	private static final Pattern _methodPattern = Pattern.compile(
		StringBundler.concat(
			"^\tpublic void (?<name>\\w+)\\(\\)(?: throws [\\w.]+",
			"(?:, [\\w.]+)*)? \\{$"));

	private static class DeleteInfo {

		public FieldInfo getField() {
			return _field;
		}

		public String getServiceName() {
			return _serviceName;
		}

		private DeleteInfo(FieldInfo field, String serviceName) {
			_field = field;
			_serviceName = serviceName;
		}

		private final FieldInfo _field;
		private final String _serviceName;

	}

	private static class FieldInfo {

		public List<Integer> getAnnotationLines() {
			return _annotationLines;
		}

		public List<String> getAnnotationNames() {
			return _annotationNames;
		}

		public int getAnnotationStartLine() {
			return _annotationStartLine;
		}

		public int getEndLine() {
			return _endLine;
		}

		public int getFieldLine() {
			return _fieldLine;
		}

		public int getIndex() {
			return _index;
		}

		public String getModelName() {
			return _modelName;
		}

		public String getName() {
			return _name;
		}

		public boolean isCollection() {
			return _collection;
		}

		public boolean isPrivate() {
			return _private;
		}

		private FieldInfo(
			List<Integer> annotationLines, List<String> annotationNames,
			int annotationStartLine, boolean collection, int endLine,
			int fieldLine, String modelName, String name, boolean isPrivate,
			int index) {

			_annotationLines = annotationLines;
			_annotationNames = annotationNames;
			_annotationStartLine = annotationStartLine;
			_collection = collection;
			_endLine = endLine;
			_fieldLine = fieldLine;
			_modelName = modelName;
			_name = name;
			_index = index;

			_private = isPrivate;
		}

		private final List<Integer> _annotationLines;
		private final List<String> _annotationNames;
		private final int _annotationStartLine;
		private final boolean _collection;
		private final int _endLine;
		private final int _fieldLine;
		private final int _index;
		private final String _modelName;
		private final String _name;
		private final boolean _private;

	}

}