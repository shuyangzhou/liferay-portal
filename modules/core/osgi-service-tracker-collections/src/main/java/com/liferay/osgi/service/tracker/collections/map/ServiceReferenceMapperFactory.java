/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osgi.service.tracker.collections.map;

import java.util.function.Function;

import org.osgi.framework.BundleContext;

/**
 * @author Carlos Sierra Andrés
 */
public final class ServiceReferenceMapperFactory {

	public static <K, S> ServiceReferenceMapper<K, S> create(
		BundleContext bundleContext, ServiceMapper<K, S> serviceMapper) {

		return (serviceReference, emitter) -> {
			S service = bundleContext.getService(serviceReference);

			try {
				serviceMapper.map(service, emitter);
			}
			finally {
				bundleContext.ungetService(serviceReference);
			}
		};
	}

	public static <K, S> ServiceReferenceMapper<K, S> createFromFunction(
		BundleContext bundleContext, Function<S, K> function) {

		return (serviceReference, emitter) -> {
			S service = bundleContext.getService(serviceReference);

			try {
				emitter.emit(function.apply(service));
			}
			finally {
				bundleContext.ungetService(serviceReference);
			}
		};
	}

}