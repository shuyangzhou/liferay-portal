/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.tools.ToolsUtil;
import com.liferay.source.formatter.parser.JavaTerm;

import java.io.IOException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaCeilDivCheck extends BaseJavaTermCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
			String fileName, String absolutePath, JavaTerm javaTerm,
			String fileContent)
		throws IOException {

		String content = javaTerm.getContent();

		if (!content.contains(StringPool.SLASH) ||
			(!content.contains("Math.ceil") &&
			 !content.contains("Math.floor") && !content.contains("- 1") &&
			 !content.contains(StringPool.PERCENT)) ||
			_isBelowJava18(absolutePath)) {

			return content;
		}

		List<Finding> findings = new ArrayList<>();

		_addMathFindings(content, fileContent, fileName, findings, javaTerm);
		_addAddOneFindings(content, fileContent, fileName, findings, javaTerm);
		_addRemainderFindings(
			content, fileContent, fileName, findings, javaTerm);

		if (findings.isEmpty()) {
			return content;
		}

		int lineOffset = javaTerm.getLineNumber() - 1;

		for (Finding finding : findings) {
			if (finding._replacement != null) {
				continue;
			}

			addMessage(
				fileName, finding._message,
				lineOffset + getLineNumber(content, finding._start));
		}

		for (int i = findings.size() - 1; i >= 0; i--) {
			Finding finding = findings.get(i);

			if (finding._replacement == null) {
				continue;
			}

			content = StringBundler.concat(
				content.substring(0, finding._start), finding._replacement,
				content.substring(finding._end));
		}

		return content;
	}

	@Override
	protected String[] getCheckableJavaTermNames() {
		return new String[] {
			JAVA_CONSTRUCTOR, JAVA_METHOD, JAVA_STATIC_BLOCK, JAVA_VARIABLE
		};
	}

	private void _addAddOneFindings(
		String content, String fileContent, String fileName,
		List<Finding> findings, JavaTerm javaTerm) {

		Matcher matcher = _closeDivisionPattern.matcher(content);

		while (matcher.find()) {
			int close = matcher.start();

			int open = _findOpening(close, content);

			if ((open == -1) || _isInsideQuotesOrComment(content, open) ||
				!_isDividendStart(content, open)) {

				continue;
			}

			int end = _findOperandEnd(content, matcher.end());

			if (end == -1) {
				continue;
			}

			String divisor = StringUtil.trim(
				content.substring(matcher.end(), end));

			if (!_isAddOne(
					content, content.substring(open + 1, close), divisor,
					fileContent, fileName, javaTerm)) {

				continue;
			}

			findings.add(
				new Finding(
					end,
					StringBundler.concat(
						"Use \"Math.ceilDiv\" instead of adding the divisor ",
						"minus 1 before dividing, when the divisor is never 0 ",
						"and neither the dividend nor the divisor is ever ",
						"negative"),
					null, open));
		}
	}

	private void _addMathFindings(
		String content, String fileContent, String fileName,
		List<Finding> findings, JavaTerm javaTerm) {

		Matcher matcher = _mathPattern.matcher(content);

		int lastEnd = -1;

		while (matcher.find()) {
			if ((matcher.start() < lastEnd) ||
				_isInsideQuotesOrComment(content, matcher.start())) {

				continue;
			}

			int close = _findClosing(matcher.end() - 1, content);

			if (close == -1) {
				continue;
			}

			Finding finding = _getMathFinding(
				content.substring(matcher.end(), close), matcher.group(1),
				content, close + 1, fileContent, fileName, javaTerm,
				matcher.group(2), matcher.start());

			if (finding == null) {
				continue;
			}

			findings.add(finding);

			lastEnd = close + 1;
		}
	}

	private void _addRemainderFindings(
		String content, String fileContent, String fileName,
		List<Finding> findings, JavaTerm javaTerm) {

		Matcher matcher = _remainderPattern.matcher(content);

		while (matcher.find()) {
			String dividend = matcher.group(1);
			String divisor = matcher.group(2);
			String falseValue = matcher.group(5);
			String operator = matcher.group(3);
			String trueValue = matcher.group(4);

			if ((operator.equals("==") ?
					(!trueValue.equals("0") || !falseValue.equals("1")) :
						(!trueValue.equals("1") || !falseValue.equals("0"))) ||
				_isInsideQuotesOrComment(content, matcher.start()) ||
				!_isIntegral(
					_getType(
						content, dividend, fileContent, fileName, javaTerm)) ||
				!_isIntegral(
					_getType(
						content, divisor, fileContent, fileName, javaTerm))) {

				continue;
			}

			int statementEnd = Math.max(
				Math.max(
					content.lastIndexOf(CharPool.SEMICOLON, matcher.start()),
					content.lastIndexOf(
						CharPool.OPEN_CURLY_BRACE, matcher.start())),
				content.lastIndexOf(
					CharPool.CLOSE_CURLY_BRACE, matcher.start()));

			int start = statementEnd + 1;

			int end = content.indexOf(CharPool.SEMICOLON, matcher.end());

			if (end == -1) {
				end = content.length();
			}

			Pattern divisionPattern = Pattern.compile(
				StringBundler.concat(
					"(?<![\\w$.])", Pattern.quote(dividend), "\\s*/\\s*",
					Pattern.quote(divisor), "(?![\\w$.\\[(])"));

			Matcher divisionMatcher = divisionPattern.matcher(
				content.substring(start, end));

			if (!divisionMatcher.find()) {
				continue;
			}

			int divisionStart = start + divisionMatcher.start();

			findings.add(
				new Finding(
					matcher.end(),
					StringBundler.concat(
						"Use \"Math.ceilDiv\" instead of adding 1 when the ",
						"remainder is not 0, when the divisor is never 0 and ",
						"neither the dividend nor the divisor is ever ",
						"negative"),
					null, Math.min(divisionStart, matcher.start())));
		}
	}

	private int _combine(int type1, int type2) {
		if ((type1 == _TYPE_UNKNOWN) || (type2 == _TYPE_UNKNOWN)) {
			return _TYPE_UNKNOWN;
		}

		return Math.max(type1, type2);
	}

	private int _findClosing(int open, String s) {
		int level = 0;

		for (int i = open; i < s.length(); i++) {
			char c = s.charAt(i);

			if ((c == CharPool.QUOTE) || (c == CharPool.APOSTROPHE)) {
				i = _skipQuoted(s, i);

				continue;
			}

			if (c == CharPool.OPEN_PARENTHESIS) {
				level++;
			}
			else if (c == CharPool.CLOSE_PARENTHESIS) {
				level--;

				if (level == 0) {
					return i;
				}
			}
		}

		return -1;
	}

	private int _findOpening(int close, String s) {
		int level = 0;

		for (int i = close; i >= 0; i--) {
			char c = s.charAt(i);

			if (c == CharPool.CLOSE_PARENTHESIS) {
				level++;
			}
			else if (c == CharPool.OPEN_PARENTHESIS) {
				level--;

				if (level == 0) {
					return i;
				}
			}
		}

		return -1;
	}

	private int _findOperandEnd(String s, int start) {
		int i = start;

		while ((i < s.length()) && Character.isWhitespace(s.charAt(i))) {
			i++;
		}

		if (i >= s.length()) {
			return -1;
		}

		char c = s.charAt(i);

		if (c == CharPool.OPEN_PARENTHESIS) {
			int close = _findClosing(i, s);

			if (close == -1) {
				return -1;
			}

			i = close + 1;
		}
		else if (Character.isJavaIdentifierPart(c)) {
			while ((i < s.length()) &&
				   Character.isJavaIdentifierPart(s.charAt(i))) {

				i++;
			}
		}
		else {
			return -1;
		}

		while (i < s.length()) {
			c = s.charAt(i);

			if ((c == CharPool.PERIOD) && ((i + 1) < s.length()) &&
				Character.isJavaIdentifierStart(s.charAt(i + 1))) {

				i++;

				while ((i < s.length()) &&
					   Character.isJavaIdentifierPart(s.charAt(i))) {

					i++;
				}
			}
			else if (c == CharPool.OPEN_PARENTHESIS) {
				int close = _findClosing(i, s);

				if (close == -1) {
					return -1;
				}

				i = close + 1;
			}
			else if (c == CharPool.OPEN_BRACKET) {
				int close = s.indexOf(CharPool.CLOSE_BRACKET, i);

				if (close == -1) {
					return -1;
				}

				i = close + 1;
			}
			else {
				break;
			}
		}

		return i;
	}

	private void _flatten(
		String expression, List<String> negativeTerms, boolean positive,
		List<String> positiveTerms) {

		List<Integer> positions = _getOperatorPositions(expression, "+-");

		positions.add(expression.length());

		boolean sign = positive;
		int start = 0;

		for (int position : positions) {
			String term = StringUtil.trim(
				expression.substring(start, position));
			boolean termSign = sign;

			if (term.startsWith(StringPool.MINUS)) {
				termSign = !termSign;
				term = StringUtil.trim(term.substring(1));
			}
			else if (term.startsWith(StringPool.PLUS)) {
				term = StringUtil.trim(term.substring(1));
			}

			String stripped = _stripParentheses(term);

			if (!stripped.equals(term) && _hasOperator(stripped, "+-")) {
				_flatten(stripped, negativeTerms, termSign, positiveTerms);
			}
			else if (termSign) {
				positiveTerms.add(_normalize(term));
			}
			else {
				negativeTerms.add(_normalize(term));
			}

			if (position < expression.length()) {
				if (expression.charAt(position) == CharPool.PLUS) {
					sign = positive;
				}
				else {
					sign = !positive;
				}
			}

			start = position + 1;
		}
	}

	private int _getCastType(String typeName) {
		if (typeName.equals("long")) {
			return _TYPE_LONG;
		}

		if (typeName.equals("double") || typeName.equals("float")) {
			return _TYPE_DOUBLE;
		}

		if (typeName.equals("byte") || typeName.equals("char") ||
			typeName.equals("int") || typeName.equals("short")) {

			return _TYPE_INT;
		}

		return _TYPE_UNKNOWN;
	}

	private Finding _getMathFinding(
		String argument, String castTypeName, String content, int end,
		String fileContent, String fileName, JavaTerm javaTerm,
		String methodName, int start) {

		argument = _stripParentheses(StringUtil.trim(argument));

		if (_hasOperator(argument, "+-")) {
			return null;
		}

		List<Integer> positions = _getOperatorPositions(argument, "*/%");

		if (positions.isEmpty()) {
			return null;
		}

		int position = positions.get(positions.size() - 1);

		if (argument.charAt(position) != CharPool.FORWARD_SLASH) {
			return null;
		}

		String denominator = StringUtil.trim(argument.substring(position + 1));
		String numerator = StringUtil.trim(argument.substring(0, position));

		int denominatorType = _getType(
			content, denominator, fileContent, fileName, javaTerm);
		int numeratorType = _getType(
			content, numerator, fileContent, fileName, javaTerm);

		if (_isIntegral(numeratorType) && _isIntegral(denominatorType)) {
			return new Finding(
				end,
				StringBundler.concat(
					"The integer division inside \"Math.", methodName,
					"\" truncates before rounding, so the call has no effect. ",
					"Use \"Math.ceilDiv\", \"Math.floorDiv\", a plain \"/\" ",
					"or a double division, depending on the intent"),
				null, start);
		}

		if ((castTypeName == null) || !methodName.equals("ceil")) {
			return null;
		}

		String divisorLiteral = _getPositiveDoubleLiteral(denominator);
		String integralDenominator = _stripDoubleCast(denominator);
		String integralNumerator = _stripDoubleCast(numerator);

		if ((integralNumerator == null) && (integralDenominator == null) &&
			(divisorLiteral == null)) {

			return null;
		}

		if (integralNumerator == null) {
			integralNumerator = numerator;
		}

		if (divisorLiteral != null) {
			integralDenominator = divisorLiteral;
		}
		else if (integralDenominator == null) {
			integralDenominator = denominator;
		}

		denominatorType = _getType(
			content, integralDenominator, fileContent, fileName, javaTerm);
		numeratorType = _getType(
			content, integralNumerator, fileContent, fileName, javaTerm);

		if (!_isIntegral(numeratorType) || !_isIntegral(denominatorType)) {
			return null;
		}

		integralDenominator = _stripParentheses(
			StringUtil.trim(integralDenominator));

		Matcher matcher = _positiveIntegerLiteralPattern.matcher(
			integralDenominator);

		if (!matcher.matches()) {
			return new Finding(
				end,
				"Use \"Math.ceilDiv\" instead of rounding up a double " +
					"division, when the divisor is never 0",
				null, start);
		}

		String replacement = StringBundler.concat(
			"Math.ceilDiv(",
			_stripParentheses(
				StringUtil.trim(_normalize(" ", integralNumerator))),
			", ", integralDenominator, ")");

		int type = _combine(numeratorType, denominatorType);

		if (integralDenominator.endsWith("L") ||
			integralDenominator.endsWith("l")) {

			type = _TYPE_LONG;
		}

		if (((type == _TYPE_INT) && castTypeName.equals("int")) ||
			((type == _TYPE_LONG) && castTypeName.equals("long"))) {

			return new Finding(end, null, replacement, start);
		}

		return new Finding(
			end, null,
			StringBundler.concat("(", castTypeName, ")", replacement), start);
	}

	private List<Integer> _getOperatorPositions(
		String expression, String operators) {

		List<Integer> positions = new ArrayList<>();

		int level = 0;

		for (int i = 0; i < expression.length(); i++) {
			char c = expression.charAt(i);

			if ((c == CharPool.QUOTE) || (c == CharPool.APOSTROPHE)) {
				i = _skipQuoted(expression, i);

				continue;
			}

			if ((c == CharPool.OPEN_PARENTHESIS) ||
				(c == CharPool.OPEN_BRACKET) ||
				(c == CharPool.OPEN_CURLY_BRACE)) {

				level++;
			}
			else if ((c == CharPool.CLOSE_PARENTHESIS) ||
					 (c == CharPool.CLOSE_BRACKET) ||
					 (c == CharPool.CLOSE_CURLY_BRACE)) {

				level--;
			}
			else if ((level == 0) && (operators.indexOf(c) != -1) &&
					 _isBinary(expression, i)) {

				positions.add(i);
			}
		}

		return positions;
	}

	private String _getPositiveDoubleLiteral(String expression) {
		Matcher matcher = _positiveDoubleLiteralPattern.matcher(
			_stripParentheses(StringUtil.trim(expression)));

		if (matcher.matches()) {
			return matcher.group(1);
		}

		return null;
	}

	private int _getPrimaryType(
		String content, String expression, String fileContent, String fileName,
		JavaTerm javaTerm) {

		if (expression.startsWith(StringPool.MINUS) ||
			expression.startsWith(StringPool.PLUS)) {

			expression = StringUtil.trim(expression.substring(1));
		}

		if (expression.isEmpty()) {
			return _TYPE_UNKNOWN;
		}

		if (expression.charAt(0) == CharPool.OPEN_PARENTHESIS) {
			int close = _findClosing(0, expression);

			if (close == -1) {
				return _TYPE_UNKNOWN;
			}

			String inner = StringUtil.trim(expression.substring(1, close));

			if (close == (expression.length() - 1)) {
				return _getType(
					content, inner, fileContent, fileName, javaTerm);
			}

			String suffix = StringUtil.trim(expression.substring(close + 1));

			if (!suffix.isEmpty()) {
				return _getCastType(inner);
			}

			return _TYPE_UNKNOWN;
		}

		if (_isMatch(_integerLiteralPattern, expression)) {
			if (expression.endsWith("L") || expression.endsWith("l")) {
				return _TYPE_LONG;
			}

			return _TYPE_INT;
		}

		if (_isMatch(_doubleLiteralPattern, expression)) {
			return _TYPE_DOUBLE;
		}

		if (_isMatch(_sizeCallPattern, expression) ||
			_isMatch(_arrayLengthPattern, expression)) {

			return _TYPE_INT;
		}

		Matcher matcher = _variablePattern.matcher(expression);

		if (matcher.matches()) {
			return _getVariableType(
				content, fileContent, fileName, javaTerm, matcher.group(1));
		}

		return _TYPE_UNKNOWN;
	}

	private int _getType(
		String content, String expression, String fileContent, String fileName,
		JavaTerm javaTerm) {

		expression = StringUtil.trim(expression);

		if (expression.isEmpty() ||
			_hasMatch(_unsupportedPattern, expression)) {

			return _TYPE_UNKNOWN;
		}

		List<Integer> positions = _getOperatorPositions(expression, "+-");

		if (positions.isEmpty()) {
			positions = _getOperatorPositions(expression, "*/%");
		}

		if (positions.isEmpty()) {
			return _getPrimaryType(
				content, expression, fileContent, fileName, javaTerm);
		}

		positions.add(expression.length());

		int start = 0;
		int type = _TYPE_INT;

		for (int position : positions) {
			type = _combine(
				type,
				_getType(
					content, expression.substring(start, position), fileContent,
					fileName, javaTerm));

			start = position + 1;
		}

		return type;
	}

	private int _getVariableType(
		String content, String fileContent, String fileName, JavaTerm javaTerm,
		String variableName) {

		Pattern pattern = Pattern.compile(
			"\\W(\\w+)\\s+" + Pattern.quote(variableName) + "\\s*[;=),:]");

		Matcher matcher = pattern.matcher(content);

		int type = -1;

		while (matcher.find()) {
			String typeName = matcher.group(1);

			if (_declarationKeywords.contains(typeName)) {
				continue;
			}

			int variableType = _getVariableTypeByName(typeName);

			if ((type != -1) && (type != variableType)) {
				return _TYPE_UNKNOWN;
			}

			type = variableType;
		}

		if (type != -1) {
			return type;
		}

		String typeName = getVariableTypeName(
			content, javaTerm, fileContent, fileName, variableName);

		if (typeName == null) {
			return _TYPE_UNKNOWN;
		}

		return _getVariableTypeByName(typeName);
	}

	private int _getVariableTypeByName(String typeName) {
		if (typeName.equals("byte") || typeName.equals("int") ||
			typeName.equals("short") || typeName.equals("Byte") ||
			typeName.equals("Integer") || typeName.equals("Short")) {

			return _TYPE_INT;
		}

		if (typeName.equals("long") || typeName.equals("Long")) {
			return _TYPE_LONG;
		}

		if (typeName.equals("double") || typeName.equals("float") ||
			typeName.equals("Double") || typeName.equals("Float")) {

			return _TYPE_DOUBLE;
		}

		return _TYPE_UNKNOWN;
	}

	private boolean _hasMatch(Pattern pattern, String s) {
		Matcher matcher = pattern.matcher(s);

		return matcher.find();
	}

	private boolean _hasOperator(String expression, String operators) {
		List<Integer> positions = _getOperatorPositions(expression, operators);

		return !positions.isEmpty();
	}

	private boolean _isAddOne(
		String content, String dividend, String divisor, String fileContent,
		String fileName, JavaTerm javaTerm) {

		List<String> negativeTerms = new ArrayList<>();
		List<String> positiveTerms = new ArrayList<>();

		_flatten(dividend, negativeTerms, true, positiveTerms);

		if ((negativeTerms.size() != 1) || (positiveTerms.size() < 2)) {
			return false;
		}

		String negativeTerm = negativeTerms.get(0);

		if (!negativeTerm.equals("1")) {
			return false;
		}

		String normalizedDivisor = _normalize(_stripParentheses(divisor));

		if (!positiveTerms.remove(normalizedDivisor)) {
			return false;
		}

		for (String positiveTerm : positiveTerms) {
			if (!_isIntegral(
					_getType(
						content, positiveTerm, fileContent, fileName,
						javaTerm))) {

				return false;
			}
		}

		return _isIntegral(
			_getType(content, divisor, fileContent, fileName, javaTerm));
	}

	private boolean _isBelowJava18(String absolutePath) throws IOException {
		String buildGradleContent = getBuildGradleContent(absolutePath);

		if (buildGradleContent == null) {
			return false;
		}

		Matcher matcher = _sourceCompatibilityPattern.matcher(
			buildGradleContent);

		return matcher.find();
	}

	private boolean _isBinary(String expression, int position) {
		char c = expression.charAt(position);

		if ((c == CharPool.PLUS) || (c == CharPool.MINUS)) {
			int i = position - 1;

			while ((i >= 0) && Character.isWhitespace(expression.charAt(i))) {
				i--;
			}

			if ((i < 0) || ("+-*/%(,".indexOf(expression.charAt(i)) != -1)) {
				return false;
			}
		}

		return true;
	}

	private boolean _isDividendStart(String content, int open) {
		int i = open - 1;

		while ((i >= 0) && Character.isWhitespace(content.charAt(i))) {
			i--;
		}

		if (i < 0) {
			return true;
		}

		char c = content.charAt(i);

		if (Character.isJavaIdentifierPart(c)) {
			int end = i + 1;

			while ((i >= 0) &&
				   Character.isJavaIdentifierPart(content.charAt(i))) {

				i--;
			}

			String word = content.substring(i + 1, end);

			return word.equals("return");
		}

		if ((c != CharPool.CLOSE_PARENTHESIS) &&
			(c != CharPool.CLOSE_BRACKET) && (c != CharPool.PERIOD) &&
			("*/%".indexOf(c) == -1)) {

			return true;
		}

		return false;
	}

	private boolean _isInsideQuotesOrComment(String content, int index) {
		if (ToolsUtil.isInsideQuotes(content, index)) {
			return true;
		}

		int lineStart = content.lastIndexOf(CharPool.NEW_LINE, index) + 1;

		String linePrefix = StringUtil.trim(
			content.substring(lineStart, index));

		if (linePrefix.startsWith("*") || linePrefix.startsWith("/*") ||
			linePrefix.contains("//")) {

			return true;
		}

		return false;
	}

	private boolean _isIntegral(int type) {
		if ((type == _TYPE_INT) || (type == _TYPE_LONG)) {
			return true;
		}

		return false;
	}

	private boolean _isMatch(Pattern pattern, String s) {
		Matcher matcher = pattern.matcher(s);

		return matcher.matches();
	}

	private String _normalize(String s) {
		return _normalize(StringPool.BLANK, s);
	}

	private String _normalize(String replacement, String s) {
		return s.replaceAll("\\s+", replacement);
	}

	private int _skipQuoted(String s, int start) {
		char quote = s.charAt(start);

		for (int i = start + 1; i < s.length(); i++) {
			char c = s.charAt(i);

			if (c == CharPool.BACK_SLASH) {
				i++;
			}
			else if (c == quote) {
				return i;
			}
		}

		return s.length();
	}

	private String _stripDoubleCast(String expression) {
		Matcher matcher = _doubleCastPattern.matcher(expression);

		if (!matcher.matches() || _hasOperator(matcher.group(1), "*/%")) {
			return null;
		}

		return matcher.group(1);
	}

	private String _stripParentheses(String expression) {
		while (expression.startsWith(StringPool.OPEN_PARENTHESIS) &&
			   (_findClosing(0, expression) == (expression.length() - 1))) {

			expression = StringUtil.trim(
				expression.substring(1, expression.length() - 1));
		}

		return expression;
	}

	private static final String _OPERAND_REGEX =
		"[\\w$]+(?:\\(\\))?(?:\\.[\\w$]+(?:\\(\\))?)*";

	private static final int _TYPE_DOUBLE = 3;

	private static final int _TYPE_INT = 1;

	private static final int _TYPE_LONG = 2;

	private static final int _TYPE_UNKNOWN = 0;

	private static final Pattern _arrayLengthPattern = Pattern.compile(
		"(?:[\\w$]+(?:\\(\\))?\\.)+length");
	private static final Pattern _closeDivisionPattern = Pattern.compile(
		"\\)\\s*/(?![/*=])");
	private static final Set<String> _declarationKeywords = SetUtil.fromArray(
		"case", "else", "new", "return", "throw");
	private static final Pattern _doubleCastPattern = Pattern.compile(
		"\\(\\s*double\\s*\\)\\s*(.+)", Pattern.DOTALL);
	private static final Pattern _doubleLiteralPattern = Pattern.compile(
		"(?:\\d[\\d_]*\\.\\d*(?:[eE][+-]?\\d+)?[dDfF]?|\\.\\d+" +
			"(?:[eE][+-]?\\d+)?[dDfF]?|\\d[\\d_]*(?:[eE][+-]?\\d+)?[dDfF])");
	private static final Pattern _integerLiteralPattern = Pattern.compile(
		"(?:0[xX][\\da-fA-F_]+|\\d[\\d_]*)[lL]?");
	private static final Pattern _mathPattern = Pattern.compile(
		"(?<![\\w$.])(?:\\(\\s*(int|long)\\s*\\)\\s*)?(?:java\\.lang\\.)?" +
			"Math\\s*\\.\\s*(ceil|floor)\\s*\\(");
	private static final Pattern _positiveDoubleLiteralPattern =
		Pattern.compile("([1-9][\\d_]*)(?:\\.0*[dD]?|[dD])");
	private static final Pattern _positiveIntegerLiteralPattern =
		Pattern.compile("[1-9][\\d_]*[lL]?");
	private static final Pattern _remainderPattern = Pattern.compile(
		StringBundler.concat(
			"\\(*\\s*(?<![\\w$.])(", _OPERAND_REGEX, ")\\s*%\\s*(",
			_OPERAND_REGEX, ")\\s*\\)*\\s*(==|!=|>)\\s*0\\s*\\)*\\s*\\?\\s*",
			"([01])\\s*:\\s*([01])"));
	private static final Pattern _sizeCallPattern = Pattern.compile(
		"(?:[\\w$]+(?:\\(\\))?\\.)*(?:length|size)\\(\\)");
	private static final Pattern _sourceCompatibilityPattern = Pattern.compile(
		"sourceCompatibility\\s*=\\s*(?:[\"'](?:1\\.\\d+|9|1[0-7])[\"']|" +
			"JavaVersion\\.VERSION_(?:1_\\d+|9|1[0-7])\\b)");
	private static final Pattern _unsupportedPattern = Pattern.compile(
		"[\"'?=<>&|^!~;{}]");
	private static final Pattern _variablePattern = Pattern.compile(
		"(?:this\\.)?([A-Za-z_$][\\w$]*)");

	private static class Finding {

		private Finding(
			int end, String message, String replacement, int start) {

			_end = end;
			_message = message;
			_replacement = replacement;
			_start = start;
		}

		private final int _end;
		private final String _message;
		private final String _replacement;
		private final int _start;

	}

}