/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.source.formatter.check.util.JavaSourceUtil;
import com.liferay.source.formatter.check.util.SourceUtil;
import com.liferay.source.formatter.parser.JavaClass;
import com.liferay.source.formatter.parser.JavaClassParser;
import com.liferay.source.formatter.parser.JavaParameter;
import com.liferay.source.formatter.parser.JavaSignature;
import com.liferay.source.formatter.parser.JavaTerm;

import java.io.File;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class JavaBackEndRemoteServiceCheck extends BaseFileCheck {

	@Override
	public boolean isLiferaySourceCheck() {
		return true;
	}

	@Override
	protected String doProcess(
			String fileName, String absolutePath, String content)
		throws Exception {

		if (_isExcludedFile(absolutePath)) {
			return content;
		}

		boolean backEnd = _isBackEnd(absolutePath);

		if (!backEnd && _isWebLayer(absolutePath, content)) {
			return content;
		}

		for (Map.Entry<String, Set<String>> entry :
				_passThroughMethodKeysMap.entrySet()) {

			content = _replacePassThroughServiceUtilCalls(
				backEnd, content, fileName, entry.getValue(), entry.getKey());
			content = _replacePassThroughServiceFieldCalls(
				backEnd, content, fileName, entry.getValue(), entry.getKey());
		}

		if (backEnd) {
			_checkRemoteServiceImports(absolutePath, content, fileName);
		}

		return content;
	}

	private void _checkRemoteServiceImports(
		String absolutePath, String content, String fileName) {

		Matcher matcher = _remoteServiceImportPattern.matcher(content);

		while (matcher.find()) {
			String entityName = matcher.group(2);
			String suffix = GetterUtil.getString(matcher.group(3));

			if (entityName.endsWith("Local") ||
				_isClassLiteralReferenceOnly(
					entityName + "Service" + suffix, content) ||
				!_isRemoteService(absolutePath, entityName, matcher.group(1))) {

				continue;
			}

			addMessage(
				fileName,
				StringBundler.concat(
					"Use \"", entityName, "LocalService", suffix,
					"\" instead of the remote \"", entityName, "Service",
					suffix, "\" in back-end code"),
				getLineNumber(content, matcher.start(1)));
		}
	}

	private int _getClosingCurlyBracePos(String content, int openPos) {
		int level = 0;

		for (int i = openPos; i < content.length(); i++) {
			char c = content.charAt(i);

			if (c == CharPool.OPEN_CURLY_BRACE) {
				level++;
			}
			else if (c == CharPool.CLOSE_CURLY_BRACE) {
				level--;

				if (level == 0) {
					return i;
				}
			}
		}

		return -1;
	}

	private JavaTerm _getEnclosingJavaTerm(
		JavaClass javaClass, int lineNumber) {

		for (JavaTerm javaTerm : javaClass.getChildJavaTerms()) {
			int startLineNumber = javaTerm.getLineNumber();

			int endLineNumber =
				startLineNumber +
					StringUtil.count(javaTerm.getContent(), CharPool.NEW_LINE);

			if ((lineNumber < startLineNumber) ||
				(lineNumber > endLineNumber)) {

				continue;
			}

			if (javaTerm instanceof JavaClass) {
				return _getEnclosingJavaTerm((JavaClass)javaTerm, lineNumber);
			}

			return javaTerm;
		}

		return null;
	}

	private String _getFieldName(
		String content, String serviceName, boolean staticField) {

		Pattern pattern = Pattern.compile(
			"\n\tprivate ((?:(?:final|static|volatile) )*)" + serviceName +
				"\\s+(_\\w+);");

		Matcher matcher = pattern.matcher(content);

		while (matcher.find()) {
			String modifiers = matcher.group(1);

			if (staticField == modifiers.contains("static ")) {
				return matcher.group(2);
			}
		}

		return null;
	}

	private String _getRootDirName(String absolutePath) {
		String rootDirName = SourceUtil.getRootDirName(absolutePath);

		if (Validator.isNotNull(rootDirName)) {
			return rootDirName;
		}

		File portalDir = getPortalDir();

		if (portalDir == null) {
			return StringPool.BLANK;
		}

		return StringUtil.replace(
			portalDir.getAbsolutePath(), CharPool.BACK_SLASH, CharPool.SLASH);
	}

	private String _getSimpleName(String className) {
		return className.substring(className.lastIndexOf(CharPool.PERIOD) + 1);
	}

	private boolean _hasRemainingReference(String className, String content) {
		Pattern pattern = Pattern.compile("\\b" + className + "\\b");

		Matcher matcher = pattern.matcher(content);

		while (matcher.find()) {
			int lineStartPos =
				content.lastIndexOf(CharPool.NEW_LINE, matcher.start()) + 1;

			if (!content.startsWith("import ", lineStartPos)) {
				return true;
			}
		}

		return false;
	}

	private boolean _isBackEnd(String absolutePath) {
		if (absolutePath.contains("/upgrade/")) {
			return true;
		}

		String className = JavaSourceUtil.getClassName(absolutePath);

		if (absolutePath.contains("/model/impl/") &&
			className.endsWith("Impl")) {

			return true;
		}

		for (String suffix : _BACK_END_CLASS_NAME_SUFFIXES) {
			if (className.endsWith(suffix)) {
				return true;
			}
		}

		return false;
	}

	private boolean _isClassLiteralReferenceOnly(
		String className, String content) {

		Pattern pattern = Pattern.compile(
			"\\b" + className + "\\b(\\.class\\b)?");

		Matcher matcher = pattern.matcher(content);

		while (matcher.find()) {
			int lineStartPos =
				content.lastIndexOf(CharPool.NEW_LINE, matcher.start()) + 1;

			if (!content.startsWith("import ", lineStartPos) &&
				(matcher.group(1) == null)) {

				return false;
			}
		}

		return true;
	}

	private boolean _isComment(String content, int pos) {
		int lineStartPos = content.lastIndexOf(CharPool.NEW_LINE, pos) + 1;

		String linePrefix = StringUtil.trimLeading(
			content.substring(lineStartPos, pos));

		if (linePrefix.startsWith("*") || linePrefix.startsWith("/*") ||
			linePrefix.contains("//")) {

			return true;
		}

		return false;
	}

	private boolean _isExcludedFile(String absolutePath) {
		Matcher matcher = _testPathPattern.matcher(absolutePath);

		if (matcher.find()) {
			return true;
		}

		String className = JavaSourceUtil.getClassName(absolutePath);

		for (String suffix : _GENERATED_CLASS_NAME_SUFFIXES) {
			if (className.endsWith(suffix)) {
				return true;
			}
		}

		return false;
	}

	private boolean _isImported(
		String content, String fullyQualifiedClassName) {

		if (content.contains("\nimport " + fullyQualifiedClassName + ";")) {
			return true;
		}

		String packageName = JavaSourceUtil.getPackageName(content);

		return fullyQualifiedClassName.equals(
			packageName + StringPool.PERIOD +
				_getSimpleName(fullyQualifiedClassName));
	}

	private boolean _isPassThroughCall(
		boolean backEnd, String content, String fileName,
		Set<String> methodKeys, int methodNamePos, String serviceName) {

		if (_isComment(content, methodNamePos)) {
			return false;
		}

		Matcher matcher = _methodCallStartPattern.matcher(
			content.substring(methodNamePos));

		if (!matcher.lookingAt()) {
			return false;
		}

		String methodCall = JavaSourceUtil.getMethodCall(
			content, methodNamePos);

		int x = methodCall.indexOf(CharPool.OPEN_PARENTHESIS);

		String methodName = StringUtil.trim(methodCall.substring(0, x));

		List<String> parameters = JavaSourceUtil.splitParameters(
			JavaSourceUtil.getParameters(methodCall));

		String methodKey = methodName + "#" + parameters.size();

		if (!methodKeys.contains(methodKey) ||
			(!backEnd &&
			 _isRequestBound(
				 content, fileName, getLineNumber(content, methodNamePos)))) {

			return false;
		}

		Set<String> narrowerThrowsMethodKeys = _narrowerThrowsMethodKeysMap.get(
			serviceName);

		if ((narrowerThrowsMethodKeys == null) ||
			!narrowerThrowsMethodKeys.contains(methodKey) ||
			!_isPortalExceptionCaught(content, methodNamePos)) {

			return true;
		}

		String serviceSimpleName = _getSimpleName(serviceName);

		addMessage(
			fileName,
			StringBundler.concat(
				"Use \"",
				StringUtil.replaceLast(
					serviceSimpleName, "Service", "LocalService"),
				".", methodName, "\" instead of the remote \"",
				serviceSimpleName, ".", methodName,
				"\", and remove the catch of \"PortalException\" that the ",
				"local method does not throw"),
			getLineNumber(content, methodNamePos));

		return false;
	}

	private boolean _isPortalExceptionCaught(String content, int pos) {
		int level = 0;

		for (int i = pos - 1; i >= 0; i--) {
			char c = content.charAt(i);

			if (c == CharPool.CLOSE_CURLY_BRACE) {
				level++;

				continue;
			}

			if (c != CharPool.OPEN_CURLY_BRACE) {
				continue;
			}

			if (level > 0) {
				level--;

				continue;
			}

			if (!_isTryBlock(content, i)) {
				continue;
			}

			int closePos = _getClosingCurlyBracePos(content, i);

			while (closePos != -1) {
				String followingContent = StringUtil.trimLeading(
					content.substring(closePos + 1));

				if (!followingContent.startsWith("catch")) {
					break;
				}

				int x = followingContent.indexOf(CharPool.CLOSE_PARENTHESIS);

				Matcher matcher = _portalExceptionPattern.matcher(
					followingContent.substring(0, x));

				if (matcher.find()) {
					return true;
				}

				int catchOpenPos =
					content.length() - followingContent.length() +
						followingContent.indexOf(CharPool.OPEN_CURLY_BRACE, x);

				closePos = _getClosingCurlyBracePos(content, catchOpenPos);
			}
		}

		return false;
	}

	private boolean _isRemoteService(
		String absolutePath, String entityName, String packageName) {

		String key = packageName + StringPool.PERIOD + entityName;

		Boolean remoteService = _remoteServices.get(key);

		if (remoteService != null) {
			return remoteService;
		}

		String rootDirName = _getRootDirName(absolutePath);

		Map<String, String> bundleSymbolicNamesMap = getBundleSymbolicNamesMap(
			rootDirName + "/modules");

		File localServiceFile = JavaSourceUtil.getJavaFile(
			key + "LocalService", rootDirName, bundleSymbolicNamesMap);
		File serviceWrapperFile = JavaSourceUtil.getJavaFile(
			key + "ServiceWrapper", rootDirName, bundleSymbolicNamesMap);

		remoteService =
			(localServiceFile != null) && (serviceWrapperFile != null);

		_remoteServices.put(key, remoteService);

		return remoteService;
	}

	private boolean _isRequestBound(
		String content, String fileName, int lineNumber) {

		JavaTerm javaTerm = null;

		try {
			javaTerm = _getEnclosingJavaTerm(
				JavaClassParser.parseJavaClass(fileName, content), lineNumber);
		}
		catch (Exception exception) {
			return true;
		}

		if ((javaTerm == null) ||
			(!javaTerm.isJavaConstructor() && !javaTerm.isJavaMethod())) {

			return false;
		}

		JavaSignature javaSignature = javaTerm.getSignature();

		for (JavaParameter javaParameter : javaSignature.getParameters()) {
			String parameterType = javaParameter.getParameterType();

			int x = parameterType.indexOf(CharPool.LESS_THAN);

			if (x != -1) {
				parameterType = parameterType.substring(0, x);
			}

			parameterType = StringUtil.removeSubstrings(
				parameterType, "[]", "...");

			if (_requestClassNames.contains(_getSimpleName(parameterType))) {
				return true;
			}
		}

		return false;
	}

	private boolean _isTryBlock(String content, int openPos) {
		String precedingContent = StringUtil.trimTrailing(
			content.substring(0, openPos));

		if (precedingContent.endsWith(")")) {
			int level = 0;

			for (int i = precedingContent.length() - 1; i >= 0; i--) {
				char c = precedingContent.charAt(i);

				if (c == CharPool.CLOSE_PARENTHESIS) {
					level++;
				}
				else if (c == CharPool.OPEN_PARENTHESIS) {
					level--;

					if (level == 0) {
						precedingContent = StringUtil.trimTrailing(
							precedingContent.substring(0, i));

						break;
					}
				}
			}
		}

		Matcher matcher = _tryPattern.matcher(precedingContent);

		return matcher.find();
	}

	private boolean _isWebLayer(String absolutePath, String content) {
		if (absolutePath.contains("/portal-web/") ||
			absolutePath.contains("/util-taglib/")) {

			return true;
		}

		Matcher matcher = _moduleNamePattern.matcher(absolutePath);

		if (matcher.find()) {
			String moduleName = matcher.group(1);

			if (moduleName.endsWith("-taglib") || moduleName.endsWith("-web") ||
				moduleName.startsWith("headless-")) {

				return true;
			}
		}

		String className = JavaSourceUtil.getClassName(absolutePath);

		if (!className.endsWith("Helper") && !className.endsWith("Util")) {
			return false;
		}

		for (String importName : JavaSourceUtil.getImportNames(content)) {
			if (_requestClassNames.contains(_getSimpleName(importName))) {
				return true;
			}
		}

		return false;
	}

	private String _removeFieldDeclaration(
		String content, String fieldName, String serviceName) {

		Pattern pattern = Pattern.compile(
			StringBundler.concat(
				"\n\tprivate (?:(?:final|static|volatile) )*", serviceName,
				"\\s+", fieldName, ";"));

		Matcher matcher = pattern.matcher(content);

		if (!matcher.find()) {
			return content;
		}

		int start = matcher.start();

		while (true) {
			int previousLineStartPos = content.lastIndexOf(
				CharPool.NEW_LINE, start - 1);

			String previousLine = content.substring(
				previousLineStartPos + 1, start);

			if (!previousLine.startsWith("\t@")) {
				break;
			}

			start = previousLineStartPos;
		}

		if (content.charAt(start - 1) == CharPool.NEW_LINE) {
			start--;
		}

		return content.substring(0, start) + content.substring(matcher.end());
	}

	private String _replaceImport(
		String content, String localServiceName, String serviceName) {

		String localServiceImport = "import " + localServiceName + ";\n";

		if (!_hasRemainingReference(
				_getSimpleName(localServiceName), content) ||
			_isImported(content, localServiceName)) {

			localServiceImport = StringPool.BLANK;
		}

		String serviceImport = "import " + serviceName + ";\n";

		if (!content.contains(serviceImport)) {
			if (localServiceImport.isEmpty()) {
				return content;
			}

			return JavaSourceUtil.addImports(content, localServiceName);
		}

		if (_hasRemainingReference(_getSimpleName(serviceName), content)) {
			return StringUtil.replaceFirst(
				content, serviceImport, localServiceImport + serviceImport);
		}

		return StringUtil.replaceFirst(
			content, serviceImport, localServiceImport);
	}

	private String _replacePassThroughServiceFieldCalls(
		boolean backEnd, String content, String fileName,
		Set<String> methodKeys, String serviceName) {

		if (!_isImported(content, serviceName)) {
			return content;
		}

		String serviceSimpleName = _getSimpleName(serviceName);

		Pattern pattern = Pattern.compile(
			"\n\tprivate ((?:(?:final|static|volatile) )*)" +
				serviceSimpleName + "\\s+(_\\w+Service);");

		Matcher matcher = pattern.matcher(content);

		if (!matcher.find()) {
			return content;
		}

		String fieldName = matcher.group(2);

		String modifiers = matcher.group(1);

		boolean staticField = modifiers.contains("static ");

		String localServiceSimpleName = StringUtil.replaceLast(
			serviceSimpleName, "Service", "LocalService");

		String localFieldName = _getFieldName(
			content, localServiceSimpleName, staticField);

		List<Integer> passThroughCallPositions = new ArrayList<>();

		boolean allPassThroughCalls = true;

		Pattern usagePattern = Pattern.compile(
			"\\b" + fieldName + "\\b(\\s*\\.\\s*)?");

		Matcher usageMatcher = usagePattern.matcher(content);

		while (usageMatcher.find()) {
			if (usageMatcher.start() == matcher.start(2)) {
				continue;
			}

			if ((usageMatcher.group(1) == null) ||
				!_isPassThroughCall(
					backEnd, content, fileName, methodKeys, usageMatcher.end(),
					serviceName)) {

				allPassThroughCalls = false;

				continue;
			}

			passThroughCallPositions.add(usageMatcher.start());
		}

		if (passThroughCallPositions.isEmpty()) {
			return content;
		}

		String localServiceName = StringUtil.replaceLast(
			serviceName, "Service", "LocalService");

		if (localFieldName == null) {
			if (!allPassThroughCalls) {
				return content;
			}

			localFieldName = StringUtil.replaceLast(
				fieldName, "Service", "LocalService");

			if (content.contains(localFieldName)) {
				return content;
			}

			content = _replaceUsages(
				content, fieldName, localFieldName, passThroughCallPositions);

			content = _retypeFieldDeclaration(
				content, fieldName, localFieldName, localServiceSimpleName,
				serviceSimpleName);

			return _replaceImport(content, localServiceName, serviceName);
		}

		content = _replaceUsages(
			content, fieldName, localFieldName, passThroughCallPositions);

		if (allPassThroughCalls) {
			content = _removeFieldDeclaration(
				content, fieldName, serviceSimpleName);
		}

		return _replaceImport(content, localServiceName, serviceName);
	}

	private String _replacePassThroughServiceUtilCalls(
		boolean backEnd, String content, String fileName,
		Set<String> methodKeys, String serviceName) {

		String serviceUtilName = serviceName + "Util";

		if (!_isImported(content, serviceUtilName)) {
			return content;
		}

		String serviceUtilSimpleName = _getSimpleName(serviceUtilName);

		Pattern pattern = Pattern.compile(
			"\\b" + serviceUtilSimpleName + "\\s*\\.\\s*");

		Matcher matcher = pattern.matcher(content);

		List<Integer> passThroughCallPositions = new ArrayList<>();

		while (matcher.find()) {
			if (!_isPassThroughCall(
					backEnd, content, fileName, methodKeys, matcher.end(),
					serviceName)) {

				continue;
			}

			passThroughCallPositions.add(matcher.start());
		}

		if (passThroughCallPositions.isEmpty()) {
			return content;
		}

		String localServiceUtilName = StringUtil.replaceLast(
			serviceUtilName, "ServiceUtil", "LocalServiceUtil");

		content = _replaceUsages(
			content, serviceUtilSimpleName,
			_getSimpleName(localServiceUtilName), passThroughCallPositions);

		return _replaceImport(content, localServiceUtilName, serviceUtilName);
	}

	private String _replaceUsages(
		String content, String name, String newName, List<Integer> positions) {

		StringBundler sb = new StringBundler((positions.size() * 2) + 1);

		int pos = 0;

		for (int position : positions) {
			sb.append(content.substring(pos, position));
			sb.append(newName);

			pos = position + name.length();
		}

		sb.append(content.substring(pos));

		return sb.toString();
	}

	private String _retypeFieldDeclaration(
		String content, String fieldName, String localFieldName,
		String localServiceSimpleName, String serviceSimpleName) {

		Pattern pattern = Pattern.compile(
			StringBundler.concat(
				"\n\tprivate ((?:(?:final|static|volatile) )*)",
				serviceSimpleName, "\\s+", fieldName, ";"));

		Matcher matcher = pattern.matcher(content);

		if (!matcher.find()) {
			return content;
		}

		int start = matcher.start();

		while (true) {
			int previousLineStartPos = content.lastIndexOf(
				CharPool.NEW_LINE, start - 1);

			String previousLine = content.substring(
				previousLineStartPos + 1, start);

			if (!previousLine.startsWith("\t@")) {
				break;
			}

			start = previousLineStartPos;
		}

		String annotations = StringUtil.replace(
			content.substring(start, matcher.start()),
			serviceSimpleName + ".class", localServiceSimpleName + ".class");

		String declaration = StringBundler.concat(
			"\n\tprivate ", matcher.group(1), localServiceSimpleName, " ",
			localFieldName, ";");

		if ((declaration.length() + 2) > getMaxLineLength()) {
			declaration = StringBundler.concat(
				"\n\tprivate ", matcher.group(1), localServiceSimpleName,
				"\n\t\t", localFieldName, ";");
		}

		return StringBundler.concat(
			content.substring(0, start), annotations, declaration,
			content.substring(matcher.end()));
	}

	private static final String[] _BACK_END_CLASS_NAME_SUFFIXES = {
		"BackgroundTaskExecutor", "LocalServiceImpl", "MessageListener",
		"ModelDocumentContributor", "ModelIndexerWriterContributor",
		"ModelListener", "PortalInstanceLifecycleListener",
		"PortletDataHandler", "SchedulerJobConfiguration",
		"StagedModelDataHandler", "StagedModelRepository"
	};

	private static final String[] _GENERATED_CLASS_NAME_SUFFIXES = {
		"ServiceBaseImpl", "ServiceHttp", "ServiceSoap", "ServiceUtil",
		"ServiceWrapper"
	};

	private static final Pattern _methodCallStartPattern = Pattern.compile(
		"\\w+\\s*\\(");
	private static final Pattern _moduleNamePattern = Pattern.compile(
		"/([\\w.-]+)/src/main/java/");
	private static final Map<String, Set<String>> _narrowerThrowsMethodKeysMap =
		HashMapBuilder.<String, Set<String>>put(
			"com.liferay.document.library.kernel.service.DLFileEntryService",
			SetUtil.fromArray("isFileEntryCheckedOut#1")
		).put(
			"com.liferay.fragment.service.FragmentCollectionService",
			SetUtil.fromArray("fetchFragmentCollection#1")
		).build();
	private static final Map<String, Set<String>> _passThroughMethodKeysMap =
		HashMapBuilder.<String, Set<String>>put(
			"com.liferay.commerce.inventory.service." +
				"CommerceInventoryWarehouseItemService",
			SetUtil.fromArray("getStockQuantity#3", "getStockQuantity#5")
		).put(
			"com.liferay.commerce.product.service.CommerceCatalogService",
			SetUtil.fromArray("search#5")
		).put(
			"com.liferay.commerce.product.service.CommerceChannelService",
			SetUtil.fromArray("search#1", "search#5")
		).put(
			"com.liferay.document.library.kernel.service.DLFileEntryService",
			SetUtil.fromArray("isFileEntryCheckedOut#1")
		).put(
			"com.liferay.fragment.service.FragmentCollectionService",
			SetUtil.fromArray("fetchFragmentCollection#1")
		).put(
			"com.liferay.fragment.service.FragmentCompositionService",
			SetUtil.fromArray(
				"fetchFragmentComposition#1", "fetchFragmentComposition#2")
		).put(
			"com.liferay.portal.kernel.service.CountryService",
			SetUtil.fromArray(
				"getCompanyCountries#1", "getCompanyCountries#2",
				"getCountry#1", "getCountryByA2#2")
		).put(
			"com.liferay.portal.kernel.service.ListTypeService",
			SetUtil.fromArray(
				"getListType#1", "getListType#3", "getListTypeId#3",
				"getListTypes#2")
		).put(
			"com.liferay.portal.kernel.service.RegionService",
			SetUtil.fromArray(
				"fetchRegion#1", "fetchRegion#2", "getRegion#1", "getRegion#2")
		).build();
	private static final Pattern _portalExceptionPattern = Pattern.compile(
		"\\bPortalException\\b");
	private static final Pattern _remoteServiceImportPattern = Pattern.compile(
		"\nimport ([\\w.]+\\.service)\\.(\\w+?)Service(Util)?;");
	private static final Map<String, Boolean> _remoteServices =
		new ConcurrentHashMap<>();
	private static final Set<String> _requestClassNames = SetUtil.fromArray(
		"ActionRequest", "ActionResponse", "DTOConverterContext",
		"EventRequest", "HttpServletRequest", "HttpServletResponse",
		"LiferayPortletRequest", "LiferayPortletResponse", "PageContext",
		"PortletRequest", "PortletResponse", "RenderRequest", "RenderResponse",
		"ResourceRequest", "ResourceResponse", "ThemeDisplay", "UriInfo");
	private static final Pattern _testPathPattern = Pattern.compile(
		"(/src/test(Integration)?/|/test/(integration|unit)/|-test(-util)?/)");
	private static final Pattern _tryPattern = Pattern.compile("(^|\\W)try$");

}