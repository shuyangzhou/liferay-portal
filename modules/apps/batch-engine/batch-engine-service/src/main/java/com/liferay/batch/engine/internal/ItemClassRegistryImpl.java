/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.batch.engine.internal;

import com.liferay.batch.engine.BatchEngineTaskItemDelegate;
import com.liferay.batch.engine.ItemClassRegistry;
import com.liferay.batch.engine.internal.util.BatchEngineTaskItemDelegateUtil;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapFactory;
import com.liferay.portal.vulcan.batch.engine.VulcanBatchEngineTaskItemDelegateAdaptorFactory;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.util.tracker.ServiceTrackerCustomizer;

/**
 * @author Ivica Cardic
 */
@Component(service = ItemClassRegistry.class)
public class ItemClassRegistryImpl implements ItemClassRegistry {

	@Override
	public Class<?> getItemClass(
		BatchEngineTaskItemDelegate<?> batchEngineTaskItemDelegate) {

		return BatchEngineTaskItemDelegateUtil.getItemClass(
			batchEngineTaskItemDelegate);
	}

	@Override
	public Class<?> getItemClass(String itemClassName) {
		Bundle bundle = _serviceTrackerMap.getService(itemClassName);

		if (bundle == null) {
			throw new IllegalArgumentException(
				"Unknown class name: " + itemClassName);
		}

		try {
			return bundle.loadClass(itemClassName);
		}
		catch (ClassNotFoundException classNotFoundException) {
			throw new IllegalStateException(classNotFoundException);
		}
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_serviceTrackerMap = ServiceTrackerMapFactory.openSingleValueMap(
			bundleContext, null,
			"(|(batch.engine.task.item.delegate=true)(objectClass=" +
				BatchEngineTaskItemDelegate.class.getName() + "))",
			(serviceReference, emitter) -> emitter.emit(
				BatchEngineTaskItemDelegateUtil.getItemClassName(
					bundleContext, serviceReference,
					_vulcanBatchEngineTaskItemDelegateAdaptorFactory)),
			new ServiceTrackerCustomizer<Object, Bundle>() {

				@Override
				public Bundle addingService(
					ServiceReference<Object> serviceReference) {

					return serviceReference.getBundle();
				}

				@Override
				public void modifiedService(
					ServiceReference<Object> serviceReference, Bundle bundle) {
				}

				@Override
				public void removedService(
					ServiceReference<Object> serviceReference, Bundle bundle) {
				}

			});
	}

	@Deactivate
	protected void deactivate() {
		_serviceTrackerMap.close();
	}

	private ServiceTrackerMap<String, Bundle> _serviceTrackerMap;

	@Reference
	private VulcanBatchEngineTaskItemDelegateAdaptorFactory
		_vulcanBatchEngineTaskItemDelegateAdaptorFactory;

}