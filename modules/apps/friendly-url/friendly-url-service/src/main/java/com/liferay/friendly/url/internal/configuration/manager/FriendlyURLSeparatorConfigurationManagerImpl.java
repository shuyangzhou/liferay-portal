/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.friendly.url.internal.configuration.manager;

import com.liferay.friendly.url.configuration.FriendlyURLSeparatorCompanyConfiguration;
import com.liferay.friendly.url.configuration.manager.FriendlyURLSeparatorConfigurationManager;
import com.liferay.friendly.url.provider.FriendlyURLSeparatorProvider;
import com.liferay.portal.configuration.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.cache.MultiVMPool;
import com.liferay.portal.kernel.cache.PortalCache;
import com.liferay.portal.kernel.cache.PortalCacheHelperUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;

import java.util.Dictionary;

import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.cm.ManagedServiceFactory;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Mikel Lorza
 */
@Component(service = FriendlyURLSeparatorConfigurationManager.class)
public class FriendlyURLSeparatorConfigurationManagerImpl
	implements FriendlyURLSeparatorConfigurationManager {

	@Override
	public JSONObject getFriendlyURLSeparatorsJSONObject(long companyId)
		throws PortalException {

		JSONObject jsonObject = _portalCache.get(companyId);

		if (jsonObject != null) {
			return jsonObject;
		}

		FriendlyURLSeparatorCompanyConfiguration
			friendlyURLSeparatorCompanyConfiguration =
				_configurationProvider.getCompanyConfiguration(
					FriendlyURLSeparatorCompanyConfiguration.class, companyId);

		JSONObject friendlyURLSeparatorsJSONObject =
			_jsonFactory.createJSONObject(
				friendlyURLSeparatorCompanyConfiguration.
					friendlyURLSeparatorsJSON());

		_portalCache.put(companyId, friendlyURLSeparatorsJSONObject);

		return friendlyURLSeparatorsJSONObject;
	}

	@Override
	public void updateFriendlyURLSeparatorCompanyConfiguration(
			long companyId, String friendlyURLSeparatorsJSON)
		throws PortalException {

		_configurationProvider.saveCompanyConfiguration(
			FriendlyURLSeparatorCompanyConfiguration.class, companyId,
			HashMapDictionaryBuilder.<String, Object>put(
				"friendlyURLSeparatorsJSON", friendlyURLSeparatorsJSON
			).build());

		_waitForPropagation(companyId, friendlyURLSeparatorsJSON);

		_portalCache.remove(companyId);
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_portalCache =
			(PortalCache<Long, JSONObject>)_multiVMPool.getPortalCache(
				FriendlyURLSeparatorProvider.class.getName());

		_serviceRegistration = bundleContext.registerService(
			ManagedServiceFactory.class,
			new FriendlyURLSeparatorManagedServiceFactory(),
			HashMapDictionaryBuilder.<String, Object>put(
				Constants.SERVICE_PID,
				FriendlyURLSeparatorCompanyConfiguration.class.getName() +
					".scoped"
			).put(
				Constants.SERVICE_RANKING, -1
			).build());
	}

	@Deactivate
	protected void deactivate() {
		_serviceRegistration.unregister();

		_multiVMPool.removePortalCache(
			FriendlyURLSeparatorProvider.class.getName());
	}

	private void _waitForPropagation(
			long companyId, String expectedFriendlyURLSeparatorsJSON)
		throws PortalException {

		long time = System.currentTimeMillis() + _PROPAGATION_TIMEOUT;

		while (true) {
			FriendlyURLSeparatorCompanyConfiguration
				friendlyURLSeparatorCompanyConfiguration =
					_configurationProvider.getCompanyConfiguration(
						FriendlyURLSeparatorCompanyConfiguration.class,
						companyId);

			if (expectedFriendlyURLSeparatorsJSON.equals(
					friendlyURLSeparatorCompanyConfiguration.
						friendlyURLSeparatorsJSON())) {

				return;
			}

			if (System.currentTimeMillis() > time) {
				if (_log.isWarnEnabled()) {
					_log.warn(
						"Timed out waiting for the friendly URL separator " +
							"configuration to propagate for company ID " +
								companyId);
				}

				return;
			}

			try {
				Thread.sleep(_PROPAGATION_POLL_INTERVAL);
			}
			catch (InterruptedException interruptedException) {
				if (_log.isDebugEnabled()) {
					_log.debug(interruptedException);
				}

				return;
			}
		}
	}

	private static final long _PROPAGATION_POLL_INTERVAL = 20;

	private static final long _PROPAGATION_TIMEOUT = 10000;

	private static final Log _log = LogFactoryUtil.getLog(
		FriendlyURLSeparatorConfigurationManagerImpl.class);

	@Reference
	private ConfigurationProvider _configurationProvider;

	@Reference
	private JSONFactory _jsonFactory;

	@Reference
	private MultiVMPool _multiVMPool;

	private PortalCache<Long, JSONObject> _portalCache;
	private ServiceRegistration<ManagedServiceFactory> _serviceRegistration;

	private class FriendlyURLSeparatorManagedServiceFactory
		implements ManagedServiceFactory {

		@Override
		public void deleted(String pid) {
			PortalCacheHelperUtil.removeAllWithoutReplicator(_portalCache);
		}

		@Override
		public String getName() {
			return FriendlyURLSeparatorCompanyConfiguration.class.getName();
		}

		@Override
		public void updated(String pid, Dictionary<String, ?> dictionary) {
			PortalCacheHelperUtil.removeAllWithoutReplicator(_portalCache);
		}

	}

}