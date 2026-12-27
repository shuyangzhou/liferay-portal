/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.source.formatter.check.util.BNDSourceUtil;
import com.liferay.source.formatter.check.util.JavaSourceUtil;
import com.liferay.source.formatter.check.util.SourceUtil;
import com.liferay.source.formatter.util.FileUtil;
import com.liferay.source.formatter.util.SourceFormatterUtil;

import java.io.File;
import java.io.IOException;

import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class BrokenPathCheck extends BaseFileCheck {

	@Override
	protected String doProcess(
			String fileName, String absolutePath, String content)
		throws IOException {

		if (!isPortalSource()) {
			return content;
		}

		File portalDir = getPortalDir();

		if (portalDir == null) {
			return content;
		}

		String path = _getPath(
			SourceUtil.getAbsolutePath(portalDir), absolutePath);

		if ((path == null) || _isMatch(_excludedPathPattern, path)) {
			return content;
		}

		_checkCommandNames(fileName, content);
		_checkPages(fileName, path, content);

		if (path.endsWith(".java")) {
			_checkPortletFiles(fileName, path, content);
		}
		else {
			_checkIncludeTags(fileName, content);
			_checkRelativeIncludes(fileName, path, content);
		}

		return content;
	}

	private void _checkCommandNames(String fileName, String content)
		throws IOException {

		for (Pattern pattern : _commandNamePatterns) {
			Matcher matcher = pattern.matcher(content);

			while (matcher.find()) {
				if (!_hasPortalData()) {
					return;
				}

				String commandName = _joinLiterals(matcher.group(1));

				if (_commandNames.contains(commandName)) {
					continue;
				}

				addMessage(
					fileName,
					"MVC command name \"" + commandName +
						"\" is not registered",
					getLineNumber(content, matcher.start()));
			}
		}
	}

	private void _checkIncludeTags(String fileName, String content)
		throws IOException {

		Matcher matcher = _includeTagPattern.matcher(content);

		while (matcher.find()) {
			String page = matcher.group(1);

			if (_isMatch(_excludedPagePattern, page)) {
				continue;
			}

			if (!_hasPortalData()) {
				return;
			}

			Set<String> moduleNames = _getResourceModuleNames(page);

			if (_isMissingPage(page) || moduleNames.contains("portal-web")) {
				continue;
			}

			addMessage(
				fileName,
				StringBundler.concat(
					"Page \"", page, "\" does not exist in \"portal-web\", ",
					"set \"servletContext\""),
				getLineNumber(content, matcher.start(1)));
		}
	}

	private void _checkPages(String fileName, String path, String content)
		throws IOException {

		if (path.contains("/taglib/") && path.endsWith(".java")) {
			return;
		}

		Matcher matcher = _pagePattern.matcher(content);

		while (matcher.find()) {
			String page = _joinLiterals(matcher.group(1));
			String prefix = _getPrefix(content, matcher.start());

			if (_isMatch(_excludedPagePattern, page) ||
				_isMatch(_excludedPrefixPattern, prefix)) {

				continue;
			}

			if (!_hasPortalData()) {
				return;
			}

			int lineNumber = getLineNumber(content, matcher.start());

			if (_isMissingPage(page)) {
				addMessage(
					fileName, "Page \"" + page + "\" does not exist",
					lineNumber);

				continue;
			}

			Set<String> missingModuleNames = _getMissingModuleNames(
				content, page, path, prefix);

			for (String moduleName : missingModuleNames) {
				addMessage(
					fileName,
					StringBundler.concat(
						"Page \"", page, "\" does not exist in \"", moduleName,
						"\""),
					lineNumber);
			}

			if (!missingModuleNames.isEmpty() ||
				!_isPortletPage(content, prefix)) {

				continue;
			}

			_checkTemplatePath(fileName, content, page, lineNumber);
		}
	}

	private void _checkPortletFiles(
			String fileName, String path, String content)
		throws IOException {

		Matcher matcher = _portletFilePattern.matcher(content);

		while (matcher.find()) {
			if (!_hasPortalData()) {
				return;
			}

			String moduleName = _getModuleName(path);

			String portletFileName = _joinLiterals(matcher.group(1));

			String resourceName = portletFileName;

			Matcher contextPathMatcher = _contextPathPattern.matcher(
				portletFileName);

			if (contextPathMatcher.find()) {
				moduleName = _contextPathModuleNamesMap.get(
					contextPathMatcher.group(1));
				resourceName = contextPathMatcher.group(2);
			}

			Set<String> moduleNames = _getResourceModuleNames(resourceName);

			if (moduleNames.contains(moduleName)) {
				continue;
			}

			addMessage(
				fileName,
				StringBundler.concat(
					"File \"", portletFileName, "\" does not exist in ",
					(moduleName == null) ? "any module" :
						"\"" + moduleName + "\""),
				getLineNumber(content, matcher.start()));
		}
	}

	private void _checkRelativeIncludes(
			String fileName, String path, String content)
		throws IOException {

		Matcher resourcePathMatcher = _resourcePathPattern.matcher(path);

		if (!resourcePathMatcher.find()) {
			return;
		}

		Matcher matcher = _relativeIncludePattern.matcher(content);
		Path resourcePath = Paths.get(resourcePathMatcher.group(2));

		while (matcher.find()) {
			if (!_hasPortalData()) {
				return;
			}

			Path pagePath = resourcePath.resolveSibling(matcher.group(1));

			pagePath = pagePath.normalize();

			String page = StringUtil.replace(
				pagePath.toString(), CharPool.BACK_SLASH, CharPool.SLASH);

			if (!_isMissingPage(page)) {
				continue;
			}

			addMessage(
				fileName, "Page \"" + page + "\" does not exist",
				getLineNumber(content, matcher.start()));
		}
	}

	private void _checkTemplatePath(
		String fileName, String content, String page, int lineNumber) {

		for (String portletName : _getPortletNames(content)) {
			String templatePath = _portletTemplatePathsMap.getOrDefault(
				portletName, StringPool.SLASH);

			if (page.startsWith(templatePath)) {
				continue;
			}

			addMessage(
				fileName,
				StringBundler.concat(
					"Page \"", page, "\" is not below the template path \"",
					templatePath, "\""),
				lineNumber);
		}
	}

	private Set<String> _getMissingModuleNames(
		String content, String page, String path, String prefix) {

		boolean portletPage = _isPortletPage(content, prefix);
		boolean requestDispatcherPage = _isMatch(
			_requestDispatcherPattern, prefix);

		if (!portletPage && !requestDispatcherPage &&
			!_isMatch(_includePattern, prefix)) {

			return Collections.emptySet();
		}

		String serviceNames = _getServiceNames(content);

		if (!serviceNames.contains("MVC") &&
			!_isMatch(_portletServicePattern, serviceNames)) {

			return Collections.emptySet();
		}

		Set<String> missingModuleNames = new TreeSet<>();

		if (portletPage || requestDispatcherPage) {
			for (String portletName : _getPortletNames(content)) {
				missingModuleNames.addAll(
					_portletModuleNamesMap.getOrDefault(
						portletName, Collections.emptySet()));
			}
		}

		boolean portletRegistered = !missingModuleNames.isEmpty();

		Set<String> moduleNames = _getResourceModuleNames(page);

		missingModuleNames.removeAll(moduleNames);

		if (portletPage) {
			return missingModuleNames;
		}

		if (portletRegistered && missingModuleNames.isEmpty()) {
			return Collections.emptySet();
		}

		String moduleName = _getModuleName(path);

		if (moduleNames.contains(moduleName)) {
			return Collections.emptySet();
		}

		Matcher matcher = _symbolicNamePattern.matcher(content);

		while (matcher.find()) {
			if (moduleNames.contains(
					_symbolicNameModuleNamesMap.get(
						_joinLiterals(matcher.group(1))))) {

				return Collections.emptySet();
			}
		}

		return Collections.singleton(moduleName);
	}

	private String _getModuleName(String path) {
		int index = path.indexOf("/src/main/");

		if (index == -1) {
			index = path.indexOf(CharPool.SLASH);
		}

		return path.substring(0, Math.max(index, 0));
	}

	private String _getPath(String dirName, String fileName) {
		if (fileName.startsWith(dirName + StringPool.SLASH)) {
			return fileName.substring(dirName.length() + 1);
		}

		return null;
	}

	private String _getPortletName(String content, String constantName) {
		int index = constantName.lastIndexOf(CharPool.PERIOD);

		if (index == -1) {
			Matcher matcher = _constantPattern.matcher(content);

			while (matcher.find()) {
				if (!constantName.equals(matcher.group(1))) {
					continue;
				}

				return _joinLiterals(matcher.group(2));
			}

			return constantName;
		}

		String className = constantName.substring(0, index);

		className = className.substring(
			className.lastIndexOf(CharPool.PERIOD) + 1);

		String fullyQualifiedClassName =
			JavaSourceUtil.getPackageName(content) + "." + className;

		for (String importName : JavaSourceUtil.getImportNames(content)) {
			if (!importName.endsWith("." + className)) {
				continue;
			}

			fullyQualifiedClassName = importName;

			break;
		}

		constantName = fullyQualifiedClassName + constantName.substring(index);

		return _constantsMap.getOrDefault(constantName, constantName);
	}

	private Set<String> _getPortletNames(String content) {
		Set<String> portletNames = new HashSet<>();

		Matcher matcher = _portletNamePattern.matcher(content);

		while (matcher.find()) {
			String portletName = matcher.group(2);

			if (portletName == null) {
				portletName = _getPortletName(content, matcher.group(1));
			}

			portletNames.add(portletName);
		}

		return portletNames;
	}

	private String _getPrefix(String content, int index) {
		String prefix = content.substring(Math.max(0, index - 160), index);

		return StringUtil.trim(prefix.replaceAll("\\s+", StringPool.SPACE));
	}

	private Set<String> _getResourceModuleNames(String resourceName) {
		return _resourceModuleNamesMap.getOrDefault(
			resourceName, Collections.emptySet());
	}

	private String _getServiceNames(String content) {
		if (content.contains("\"jakarta.portlet.name=")) {
			Matcher matcher = _serviceNamesPattern.matcher(content);

			if (matcher.find()) {
				return matcher.group(1);
			}
		}

		return StringPool.BLANK;
	}

	private boolean _hasPortalData() throws IOException {
		_populatePortalData();

		return !_resourceModuleNamesMap.isEmpty();
	}

	private boolean _isMatch(Pattern pattern, String s) {
		Matcher matcher = pattern.matcher(s);

		return matcher.find();
	}

	private boolean _isMissingPage(String page) {
		if (_resourceModuleNamesMap.containsKey(page) ||
			_resourceModuleNamesMap.containsKey("/html" + page)) {

			return false;
		}

		return true;
	}

	private boolean _isPortletPage(String content, String prefix) {
		if (_isMatch(_setRenderParameterPattern, prefix) ||
			(prefix.endsWith("return") &&
			 _isMatch(_mvcRenderCommandPattern, content))) {

			return true;
		}

		return false;
	}

	private String _joinLiterals(String s) {
		return s.replaceAll("\"\\s*\\+\\s*\"", StringPool.BLANK);
	}

	private void _populateCommandNames(String content) {
		Matcher matcher = _registeredCommandNamePattern.matcher(content);

		while (matcher.find()) {
			_commandNames.add(_joinLiterals(matcher.group(1)));
		}
	}

	private void _populateConstantsMap(String content, String path) {
		String className =
			JavaSourceUtil.getPackageName(content) + "." +
				JavaSourceUtil.getClassName(path);

		Matcher matcher = _constantPattern.matcher(content);

		while (matcher.find()) {
			_constantsMap.put(
				className + "." + matcher.group(1),
				_joinLiterals(matcher.group(2)));
		}
	}

	private void _populateModuleNamesMaps(String content, String moduleName) {
		String bundleSymbolicName = BNDSourceUtil.getDefinitionValue(
			content, "Bundle-SymbolicName");

		if (bundleSymbolicName != null) {
			_symbolicNameModuleNamesMap.put(bundleSymbolicName, moduleName);
		}

		String webContextPath = BNDSourceUtil.getDefinitionValue(
			content, "Web-ContextPath");

		if (webContextPath != null) {
			_contextPathModuleNamesMap.put(
				StringUtil.removeFirst(webContextPath, StringPool.SLASH),
				moduleName);
		}
	}

	private synchronized void _populatePortalData() throws IOException {
		if (_populated) {
			return;
		}

		File portalDir = getPortalDir();

		String portalDirName = portalDir.getCanonicalPath();

		Map<String, String> portletContentsMap = new HashMap<>();

		List<String> fileNames =
			SourceFormatterUtil.matchFileContentsForFileNames(
				Arrays.asList(
					"-E", "-e", "\"(jakarta\\.portlet|mvc\\.command)\\.name",
					"-e", "^(Bundle-SymbolicName|Web-ContextPath):", "-e",
					"^public (final )?(class|interface) [A-Za-z0-9]+Keys "),
				portalDirName, new String[] {"**/*.java", "**/bnd.bnd"});

		for (String fileName : fileNames) {
			String path = _getPath(portalDirName, fileName);

			if (_isMatch(_excludedPathPattern, path)) {
				continue;
			}

			String content = FileUtil.read(new File(fileName));

			if (path.endsWith("/bnd.bnd")) {
				_populateModuleNamesMaps(
					content,
					path.substring(0, path.lastIndexOf(CharPool.SLASH)));

				continue;
			}

			_populateCommandNames(content);

			if (path.endsWith("Keys.java")) {
				_populateConstantsMap(content, path);
			}

			if (!_isMatch(_portletServicePattern, _getServiceNames(content))) {
				continue;
			}

			portletContentsMap.put(path, content);
		}

		for (Map.Entry<String, String> entry : portletContentsMap.entrySet()) {
			String content = entry.getValue();
			String templatePath = StringPool.SLASH;

			Matcher matcher = _templatePathPattern.matcher(content);

			if (matcher.find()) {
				templatePath = matcher.group(1);
			}

			String moduleName = _getModuleName(entry.getKey());

			for (String portletName : _getPortletNames(content)) {
				_portletTemplatePathsMap.put(portletName, templatePath);

				_putModuleName(_portletModuleNamesMap, portletName, moduleName);
			}
		}

		_populateResourceModuleNamesMap(portalDirName);

		_populated = true;
	}

	private void _populateResourceModuleNamesMap(String portalDirName) {
		for (String fileName :
				SourceFormatterUtil.scanForFileNames(
					portalDirName,
					new String[] {
						"**/docroot/**", "**/src/main/resources/META-INF/**",
						"**/src/main/webapp/**"
					})) {

			Matcher matcher = _resourcePathPattern.matcher(
				_getPath(portalDirName, fileName));

			if (!matcher.find()) {
				continue;
			}

			String moduleName = matcher.group(1);
			String resourceName = matcher.group(2);

			_putModuleName(_resourceModuleNamesMap, resourceName, moduleName);

			if (resourceName.endsWith(".scss")) {
				resourceName = StringUtil.replaceLast(
					resourceName, ".scss", ".css");

				_putModuleName(
					_resourceModuleNamesMap, resourceName, moduleName);
				_putModuleName(
					_resourceModuleNamesMap,
					StringUtil.replace(resourceName, "/_", "/"), moduleName);
			}
			else {
				_putModuleName(
					_resourceModuleNamesMap,
					resourceName.replaceFirst("\\.(es\\.js|jsx|tsx?)$", ".js"),
					moduleName);
			}
		}
	}

	private void _putModuleName(
		Map<String, Set<String>> moduleNamesMap, String name,
		String moduleName) {

		Set<String> moduleNames = moduleNamesMap.computeIfAbsent(
			name, key -> new HashSet<>());

		moduleNames.add(moduleName);
	}

	private static final String _COMMAND_NAME_REGEX =
		"\"(/[^\"<$]+(?:\"\\s*\\+\\s*\"[^\"<$]+)*)\"(?!\\s*\\+)";

	private static final Pattern[] _commandNamePatterns = {
		Pattern.compile(
			"mvcRenderCommandName\"\\s*,?\\s*(?:value=)?\\s*" +
				_COMMAND_NAME_REGEX),
		Pattern.compile(
			"set(?:ActionName|MVCRenderCommandName|ResourceID)\\(\\s*" +
				_COMMAND_NAME_REGEX),
		Pattern.compile("ACTION_NAME\\s*,\\s*" + _COMMAND_NAME_REGEX),
		Pattern.compile(
			_COMMAND_NAME_REGEX +
				"\\s*,\\s*[\\w.]*ActionRequest\\.ACTION_NAME"),
		Pattern.compile("actionURL\\s[^>]*?name=\"(/[^\"<]+)\""),
		Pattern.compile("resourceURL\\s[^>]*?id=\"(/[^\"<]+)\"")
	};
	private static final Pattern _constantPattern = Pattern.compile(
		"String\\s+(\\w+)\\s*=\\s*\"([^\"]*(?:\"\\s*\\+\\s*\"[^\"]*)*)\";");
	private static final Pattern _contextPathPattern = Pattern.compile(
		"^/o/([^/]+)(/.+)");
	private static final Pattern _excludedPagePattern = Pattern.compile(
		"(-(ext|test)|\\.portal)\\.jsp$");
	private static final Pattern _excludedPathPattern = Pattern.compile(
		StringBundler.concat(
			"^(learn-resources|modules/(sdk|test|third-party|util",
			"/source-formatter)|portal-impl/src/com/liferay/portal/deploy|",
			"tools|workspaces)/.*\\.(java|jspf?)$|",
			"/(archetype-resources|node_modules|project-templates|samples?|",
			"src/test(Functional|Integration)?|test/(integration|unit))/.*",
			"\\.(java|jspf?)$"));
	private static final Pattern _excludedPrefixPattern = Pattern.compile(
		"(\\+|(contains|endsWith|startsWith)\\(|remoteMVCPath\",)$");
	private static final Pattern _includePattern = Pattern.compile(
		"\\binclude\\($");
	private static final Pattern _includeTagPattern = Pattern.compile(
		"<liferay-util:include(?!(?:\\s+\\w+=(?:\"[^\"]*\"|'[^']*'))*\\s+" +
			"servletContext=)(?:\\s+\\w+=(?:\"[^\"]*\"|'[^']*'))*?\\s+page=" +
				"\"(/[\\w./-]+\\.jspf?)\"");
	private static final Pattern _mvcRenderCommandPattern = Pattern.compile(
		"implements\\s+[^{]*MVCRenderCommand");
	private static final Pattern _pagePattern = Pattern.compile(
		"\"(/[\\w./-]*(?:\"\\s*\\+\\s*\"[\\w./-]*)*\\.jspf?)\"(?!\\s*\\+)");
	private static final Pattern _portletFilePattern = Pattern.compile(
		"\"com\\.liferay\\.portlet\\.(?:(?:footer|header)-" +
			"(?:portal|portlet)-(?:css|javascript)|icon)=" +
				"(/[^\"]+(?:\"\\s*\\+\\s*\"[^\"]+)*)\"(?!\\s*\\+)");
	private static final Pattern _portletNamePattern = Pattern.compile(
		"\"jakarta\\.portlet\\.name=(?:\"\\s*\\+\\s*([\\w.]+)|([\\w-]+)\")");
	private static final Pattern _portletServicePattern = Pattern.compile(
		"(^|[\\s{,])(\\w+\\.)*Portlet\\.class");
	private static final Pattern _registeredCommandNamePattern =
		Pattern.compile(
			"\"mvc\\.command\\.name(?:=|\",\\s*\")" +
				"([^\"]+(?:\"\\s*\\+\\s*\"[^\"]+)*)\"");
	private static final Pattern _relativeIncludePattern = Pattern.compile(
		"<%@\\s*include\\s+file=\"([^\"/][^\"]*)\"");
	private static final Pattern _requestDispatcherPattern = Pattern.compile(
		"equestDispatcher\\(( ?[\\w.]+,)?$");
	private static final Pattern _resourcePathPattern = Pattern.compile(
		"^(.+?)/(?:docroot|src/main/resources/META-INF/resources|" +
			"src/main/webapp)(/.+)");
	private static final Pattern _serviceNamesPattern = Pattern.compile(
		"service\\s*=\\s*(\\{[^}]*\\}|[\\w.]+\\.class)");
	private static final Pattern _setRenderParameterPattern = Pattern.compile(
		"[sS]etRenderParameter\\( ?\"(jspPage|mvcPath)\",$");
	private static final Pattern _symbolicNamePattern = Pattern.compile(
		"osgi\\.web\\.symbolicname=([\\w.]+(?:\"\\s*\\+\\s*\"[\\w.]+)*)");
	private static final Pattern _templatePathPattern = Pattern.compile(
		"\"jakarta\\.portlet\\.init-param\\.template-path=" +
			"(?:/META-INF/resources)?(/[^\"]*)\"");

	private final Set<String> _commandNames = new HashSet<>();
	private final Map<String, String> _constantsMap = new HashMap<>();
	private final Map<String, String> _contextPathModuleNamesMap =
		new HashMap<>();
	private boolean _populated;
	private final Map<String, Set<String>> _portletModuleNamesMap =
		new HashMap<>();
	private final Map<String, String> _portletTemplatePathsMap =
		new HashMap<>();
	private final Map<String, Set<String>> _resourceModuleNamesMap =
		new HashMap<>();
	private final Map<String, String> _symbolicNameModuleNamesMap =
		new HashMap<>();

}