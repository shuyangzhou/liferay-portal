/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.language;

import com.liferay.portal.kernel.module.service.Snapshot;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.resource.bundle.ResourceBundleLoader;
import com.liferay.portal.kernel.resource.bundle.ResourceBundleLoaderUtil;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ResourceBundleUtil;

import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.osgi.framework.BundleContext;
import org.osgi.framework.InvalidSyntaxException;
import org.osgi.framework.ServiceEvent;
import org.osgi.framework.ServiceListener;
import org.osgi.framework.ServiceReference;

/**
 * @author Shuyang Zhou
 * @author Kamesh Sampath
 */
public class LanguageResources {

	public static ResourceBundleLoader PORTAL_RESOURCE_BUNDLE_LOADER =
		new ResourceBundleLoader() {

			@Override
			public ResourceBundle loadResourceBundle(Locale locale) {
				return LanguageResources.getResourceBundle(locale);
			}

		};

	public static void clearResourceBundles() {
		_resourceBundles.clear();
	}

	public static String getMessage(Locale locale, String key) {
		return _getMessage(CompanyThreadLocal.getCompanyId(), locale, key);
	}

	public static ResourceBundle getResourceBundle(Locale locale) {
		return _resourceBundles.computeIfAbsent(
			locale, LanguageResourcesBundle::new);
	}

	public static Locale getSuperLocale(long companyId, Locale locale) {
		return LanguageImpl.getSuperLocale(companyId, locale);
	}

	public void afterPropertiesSet() {
		ResourceBundleLoaderUtil.setPortalResourceBundleLoader(
			PORTAL_RESOURCE_BUNDLE_LOADER);
	}

	public void destroy() {
		for (MapHolder mapHolder : _mapHolders.values()) {
			mapHolder.close();
		}

		_mapHolders.clear();
	}

	private static MapHolder _getMapHolder(Locale locale) {
		MapHolder mapHolder = _mapHolders.get(locale);

		if (mapHolder == null) {
			mapHolder = new MapHolder(locale);

			MapHolder previousMapHolder = _mapHolders.putIfAbsent(
				locale, mapHolder);

			if (previousMapHolder != null) {
				mapHolder.close();

				mapHolder = previousMapHolder;
			}
		}

		return mapHolder;
	}

	private static String _getMessage(
		long companyId, Locale locale, String key) {

		if (locale == null) {
			return null;
		}

		ResourceBundle overrideResourceBundle = _getOverrideResourceBundle(
			companyId, locale);

		if (overrideResourceBundle != null) {
			String overrideValue = ResourceBundleUtil.getString(
				overrideResourceBundle, key);

			if (overrideValue != null) {
				return overrideValue;
			}
		}

		MapHolder mapHolder = _getMapHolder(locale);

		Map<String, String> languageMap = mapHolder.getMap();

		String value = languageMap.get(key);

		if (value == null) {
			return _getMessage(
				companyId, getSuperLocale(companyId, locale), key);
		}

		return value;
	}

	private static ResourceBundle _getOverrideResourceBundle(
		long companyId, Locale locale) {

		LanguageOverrideProvider languageOverrideProvider =
			_languageOverrideProviderSnapshot.get();

		if (languageOverrideProvider == null) {
			return null;
		}

		return languageOverrideProvider.getOverrideResourceBundle(
			companyId, locale);
	}

	private static final BundleContext _bundleContext =
		SystemBundleUtil.getBundleContext();
	private static final Snapshot<LanguageOverrideProvider>
		_languageOverrideProviderSnapshot = new Snapshot<>(
			LanguageResources.class, LanguageOverrideProvider.class);
	private static final Map<Locale, MapHolder> _mapHolders =
		new ConcurrentHashMap<>();
	private static final Map<Locale, ResourceBundle> _resourceBundles =
		new ConcurrentHashMap<>();

	private static class LanguageResourcesBundle extends ResourceBundle {

		@Override
		public boolean containsKey(String key) {
			if (handleGetObject(key) == null) {
				return false;
			}

			return true;
		}

		@Override
		public Enumeration<String> getKeys() {
			return Collections.enumeration(handleKeySet());
		}

		@Override
		public Locale getLocale() {
			return _locale;
		}

		@Override
		protected Object handleGetObject(String key) {
			if (key == null) {
				throw new NullPointerException();
			}

			return _getMessage(CompanyThreadLocal.getCompanyId(), _locale, key);
		}

		@Override
		protected Set<String> handleKeySet() {
			Set<String> keys = new HashSet<>();

			long companyId = CompanyThreadLocal.getCompanyId();
			Locale locale = _locale;

			while (locale != null) {
				ResourceBundle overrideResourceBundle =
					_getOverrideResourceBundle(companyId, locale);

				if (overrideResourceBundle != null) {
					keys.addAll(overrideResourceBundle.keySet());
				}

				MapHolder mapHolder = _getMapHolder(locale);

				Map<String, String> languageMap = mapHolder.getMap();

				keys.addAll(languageMap.keySet());

				locale = getSuperLocale(companyId, locale);
			}

			return keys;
		}

		private LanguageResourcesBundle(Locale locale) {
			_locale = locale;
		}

		private final Locale _locale;

	}

	private static class MapHolder {

		public void close() {
			for (ServiceReference<ResourceBundle> serviceReference :
					_serviceReferences) {

				_bundleContext.ungetService(serviceReference);
			}
		}

		public Map<String, String> getMap() {
			return _map;
		}

		private MapHolder(Locale locale) {
			try {
				_serviceReferences = _bundleContext.getServiceReferences(
					ResourceBundle.class,
					"(&(!(jakarta.portlet.name=*))(language.id=" +
						LocaleUtil.toLanguageId(locale) + "))");
			}
			catch (InvalidSyntaxException invalidSyntaxException) {
				throw new RuntimeException(invalidSyntaxException);
			}

			for (ServiceReference<ResourceBundle> serviceReference :
					_serviceReferences) {

				ResourceBundle resourceBundle = _bundleContext.getService(
					serviceReference);

				Enumeration<String> enumeration = resourceBundle.getKeys();

				while (enumeration.hasMoreElements()) {
					String key = enumeration.nextElement();

					_map.putIfAbsent(
						key, ResourceBundleUtil.getString(resourceBundle, key));
				}
			}
		}

		private final Map<String, String> _map = new HashMap<>();
		private final Collection<ServiceReference<ResourceBundle>>
			_serviceReferences;

		static {
			try {
				_bundleContext.addServiceListener(
					new ServiceListener() {

						@Override
						public void serviceChanged(ServiceEvent serviceEvent) {
							ServiceReference<?> serviceReference =
								serviceEvent.getServiceReference();

							MapHolder mapHolder = _mapHolders.remove(
								LocaleUtil.fromLanguageId(
									String.valueOf(
										serviceReference.getProperty(
											"language.id")),
									false));

							if (mapHolder != null) {
								mapHolder.close();
							}
						}

					},
					"(&(!(jakarta.portlet.name=*))(language.id=*))");
			}
			catch (InvalidSyntaxException invalidSyntaxException) {
				throw new ExceptionInInitializerError(invalidSyntaxException);
			}
		}

	}

}