/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osgi.service.tracker.collections.internal.map;

import com.liferay.osgi.service.tracker.collections.ServiceReferenceServiceTuple;
import com.liferay.osgi.service.tracker.collections.map.KeyedServiceReferenceServiceTuple;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.osgi.framework.ServiceReference;
import org.osgi.util.tracker.ServiceTrackerCustomizer;

/**
 * @author Shuyang Zhou
 */
public class LazyKeyedServiceReferenceServiceTuple<SR, TS, K>
	extends KeyedServiceReferenceServiceTuple<SR, TS, K> {

	public static <SR, TS> TS fetchService(
		ServiceReferenceServiceTuple<SR, TS> serviceReferenceServiceTuple) {

		if (serviceReferenceServiceTuple instanceof
				LazyKeyedServiceReferenceServiceTuple<SR, TS, ?>
					lazyKeyedServiceReferenceServiceTuple) {

			return lazyKeyedServiceReferenceServiceTuple.fetchService();
		}

		return serviceReferenceServiceTuple.getService();
	}

	public LazyKeyedServiceReferenceServiceTuple(
		ServiceReference<SR> serviceReference,
		ServiceTrackerCustomizer<SR, TS> serviceTrackerCustomizer) {

		super(serviceReference, null);

		_serviceTrackerCustomizer = serviceTrackerCustomizer;
	}

	public TS close() {
		return _toService(_serviceAtomicReference.getAndSet(_CLOSED));
	}

	public TS fetchService() {
		Object service = _serviceAtomicReference.get();

		if (service != null) {
			return _toService(service);
		}

		ServiceReference<SR> serviceReference = getServiceReference();
		Thread currentThread = Thread.currentThread();

		if (_fetchingThreads.addIfAbsent(currentThread)) {
			try {
				TS newService = _serviceTrackerCustomizer.addingService(
					serviceReference);

				if (newService != null) {
					if (_serviceAtomicReference.compareAndSet(
							null, newService)) {

						return newService;
					}

					_serviceTrackerCustomizer.removedService(
						serviceReference, newService);
				}
			}
			finally {
				_fetchingThreads.remove(currentThread);
			}
		}

		service = _serviceAtomicReference.get();

		if (service == null) {
			if (_logger.isWarnEnabled()) {
				_logger.warn("Unable to get service " + serviceReference);
			}

			return null;
		}

		return _toService(service);
	}

	@Override
	public TS getService() {
		return _toService(_serviceAtomicReference.get());
	}

	private TS _toService(Object service) {
		if (service == _CLOSED) {
			return null;
		}

		return (TS)service;
	}

	private static final Object _CLOSED = new Object();

	private static final Logger _logger = LogManager.getLogger(
		LazyKeyedServiceReferenceServiceTuple.class);

	private final CopyOnWriteArrayList<Thread> _fetchingThreads =
		new CopyOnWriteArrayList<>();
	private final AtomicReference<Object> _serviceAtomicReference =
		new AtomicReference<>();
	private final ServiceTrackerCustomizer<SR, TS> _serviceTrackerCustomizer;

}