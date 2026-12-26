/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.frontend.js.loader.modules.extender.internal.resolution;

import com.liferay.frontend.js.loader.modules.extender.npm.JSModuleAlias;
import com.liferay.frontend.js.loader.modules.extender.npm.JSPackage;
import com.liferay.frontend.js.loader.modules.extender.npm.ModuleNameUtil;
import com.liferay.frontend.js.loader.modules.extender.npm.NPMRegistry;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.url.builder.AbsolutePortalURLBuilder;
import com.liferay.portal.url.builder.AbsolutePortalURLBuilderFactory;

import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author Rodolfo Roza Miranda
 */
public class BrowserModulesResolver {

	public BrowserModulesResolver(
		AbsolutePortalURLBuilderFactory absolutePortalURLBuilderFactory,
		JSONFactory jsonFactory, NPMRegistry npmRegistry) {

		_absolutePortalURLBuilderFactory = absolutePortalURLBuilderFactory;
		_jsonFactory = jsonFactory;
		_npmRegistry = npmRegistry;
	}

	public BrowserModulesResolution resolve(
		List<String> moduleNames, HttpServletRequest httpServletRequest,
		boolean explainResolutions) {

		BrowserModulesResolution browserModulesResolution =
			new BrowserModulesResolution(_jsonFactory, explainResolutions);

		AbsolutePortalURLBuilder absolutePortalURLBuilder =
			_absolutePortalURLBuilderFactory.getAbsolutePortalURLBuilder(
				httpServletRequest);

		BrowserModulesMap browserModulesMap = new BrowserModulesMap(
			browserModulesResolution, _npmRegistry);

		for (String moduleName : moduleNames) {
			_resolve(
				absolutePortalURLBuilder, browserModulesMap,
				browserModulesResolution, moduleName);
		}

		_populateMappedModuleNames(browserModulesResolution);

		return browserModulesResolution;
	}

	private void _populateMappedModuleNames(
		BrowserModulesResolution browserModulesResolution) {

		Set<JSPackage> jsPackages = new HashSet<>();

		for (String moduleName :
				browserModulesResolution.getResolvedModuleNames()) {

			JSPackage jsPackage = _npmRegistry.getResolvedJSPackage(
				ModuleNameUtil.getPackageName(moduleName));

			if (jsPackage == null) {
				continue;
			}

			jsPackages.add(jsPackage);
		}

		for (JSPackage jsPackage : jsPackages) {
			for (JSModuleAlias jsModuleAlias : jsPackage.getJSModuleAliases()) {
				browserModulesResolution.putMappedModuleName(
					jsPackage.getResolvedId() + StringPool.SLASH +
						jsModuleAlias.getAlias(),
					jsPackage.getResolvedId() + StringPool.SLASH +
						jsModuleAlias.getModuleName(),
					true);
			}
		}
	}

	private void _processBrowserModule(
		AbsolutePortalURLBuilder absolutePortalURLBuilder,
		BrowserModule browserModule, BrowserModulesMap browserModulesMap,
		BrowserModulesResolution browserModulesResolution) {

		String moduleName = browserModule.getName();

		if (browserModulesResolution.isProcessedModuleName(moduleName)) {
			return;
		}

		browserModulesResolution.addProcessedModuleName(moduleName);

		Map<String, String> dependenciesMap = new HashMap<>();

		browserModulesResolution.indentExplanation();

		for (String dependency : browserModule.getDependencies()) {
			if (ModuleNameUtil.isReservedModuleName(dependency)) {
				continue;
			}

			String dependencyModuleName = ModuleNameUtil.getDependencyPath(
				moduleName, dependency);

			dependencyModuleName = BrowserModuleNameMapper.mapModuleName(
				_npmRegistry, dependencyModuleName,
				browserModule.getDependenciesMap());

			dependenciesMap.put(dependency, dependencyModuleName);

			BrowserModule dependencyBrowserModule = browserModulesMap.get(
				dependencyModuleName);

			if (dependencyBrowserModule != null) {
				_processBrowserModule(
					absolutePortalURLBuilder, dependencyBrowserModule,
					browserModulesMap, browserModulesResolution);
			}
			else {
				browserModulesResolution.addError(
					StringBundler.concat(
						"Missing dependency '", dependencyModuleName, "' of '",
						moduleName, "'"));
			}
		}

		browserModulesResolution.dedentExplanation();

		browserModulesResolution.putDependenciesMap(
			moduleName, dependenciesMap);

		JSONObject flagsJSONObject = browserModule.getFlagsJSONObject();

		if (flagsJSONObject != null) {
			browserModulesResolution.putModuleFlags(
				moduleName, flagsJSONObject);
		}

		browserModulesResolution.putPath(
			moduleName,
			absolutePortalURLBuilder.forBrowserModule(
				browserModule.getPath()
			).build());

		browserModulesResolution.addResolvedModuleName(moduleName);
	}

	private void _resolve(
		AbsolutePortalURLBuilder absolutePortalURLBuilder,
		BrowserModulesMap browserModulesMap,
		BrowserModulesResolution browserModulesResolution, String moduleName) {

		String mappedModuleName = _npmRegistry.mapModuleName(moduleName);

		BrowserModule browserModule = browserModulesMap.get(mappedModuleName);

		if (browserModule == null) {
			browserModulesResolution.addError(
				StringBundler.concat(
					"Missing required module '", moduleName, "'"));

			return;
		}

		if (!moduleName.equals(mappedModuleName)) {
			browserModulesResolution.putMappedModuleName(
				moduleName, mappedModuleName, true);
		}

		_processBrowserModule(
			absolutePortalURLBuilder, browserModule, browserModulesMap,
			browserModulesResolution);
	}

	private final AbsolutePortalURLBuilderFactory
		_absolutePortalURLBuilderFactory;
	private final JSONFactory _jsonFactory;
	private final NPMRegistry _npmRegistry;

}