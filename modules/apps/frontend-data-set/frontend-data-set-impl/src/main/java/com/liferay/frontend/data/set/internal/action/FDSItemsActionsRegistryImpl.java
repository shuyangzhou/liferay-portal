/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.frontend.data.set.internal.action;

import com.liferay.frontend.data.set.action.FDSItemsActions;
import com.liferay.frontend.data.set.action.FDSItemsActionsRegistry;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapFactory;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;

/**
 * @author Daniel Sanz
 */
@Component(service = FDSItemsActionsRegistry.class)
public class FDSItemsActionsRegistryImpl implements FDSItemsActionsRegistry {

	public FDSItemsActionsRegistryImpl() {
	}

	public FDSItemsActionsRegistryImpl(
		ServiceTrackerMap<String, FDSItemsActions> serviceTrackerMap) {

		_serviceTrackerMap = serviceTrackerMap;
	}

	@Override
	public FDSItemsActions getFDSItemsActions(String fdsName) {
		FDSItemsActions fdsItemsActions = _serviceTrackerMap.getService(
			fdsName);

		if ((fdsItemsActions == null) && _log.isDebugEnabled()) {
			_log.debug(
				"No frontend data set items actions are associated with " +
					fdsName);
		}

		return fdsItemsActions;
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_serviceTrackerMap = ServiceTrackerMapFactory.openSingleValueMap(
			bundleContext, FDSItemsActions.class, "frontend.data.set.name");
	}

	@Deactivate
	protected void deactivate() {
		_serviceTrackerMap.close();
	}

	private static final Log _log = LogFactoryUtil.getLog(
		FDSItemsActionsRegistryImpl.class);

	private ServiceTrackerMap<String, FDSItemsActions> _serviceTrackerMap;

}