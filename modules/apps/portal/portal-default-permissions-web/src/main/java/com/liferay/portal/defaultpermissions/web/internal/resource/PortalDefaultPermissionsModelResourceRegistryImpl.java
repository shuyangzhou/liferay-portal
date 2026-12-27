/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.defaultpermissions.web.internal.resource;

import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapFactory;
import com.liferay.portal.kernel.defaultpermissions.resource.PortalDefaultPermissionsModelResource;
import com.liferay.portal.kernel.defaultpermissions.resource.PortalDefaultPermissionsModelResourceRegistry;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.ListUtil;

import java.util.List;

import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;

/**
 * @author Stefano Motta
 */
@Component(service = PortalDefaultPermissionsModelResourceRegistry.class)
public class PortalDefaultPermissionsModelResourceRegistryImpl
	implements PortalDefaultPermissionsModelResourceRegistry {

	@Override
	public PortalDefaultPermissionsModelResource
		getPortalDefaultPermissionsModelResource(String key) {

		PortalDefaultPermissionsModelResource
			portalDefaultPermissionsModelResource =
				_serviceTrackerMap.getService(key);

		if ((portalDefaultPermissionsModelResource == null) &&
			_log.isDebugEnabled()) {

			_log.debug(
				"No portal default permissions model resource is registered " +
					"with key " + key);
		}

		return portalDefaultPermissionsModelResource;
	}

	@Override
	public List<PortalDefaultPermissionsModelResource>
		getPortalDefaultPermissionsModelResources() {

		return ListUtil.fromCollection(_serviceTrackerMap.values());
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_serviceTrackerMap = ServiceTrackerMapFactory.openSingleValueMap(
			bundleContext, PortalDefaultPermissionsModelResource.class,
			"portal.default.permissions.model.resource.key");
	}

	@Deactivate
	protected void deactivate() {
		_serviceTrackerMap.close();
	}

	private static final Log _log = LogFactoryUtil.getLog(
		PortalDefaultPermissionsModelResourceRegistryImpl.class);

	private ServiceTrackerMap<String, PortalDefaultPermissionsModelResource>
		_serviceTrackerMap;

}