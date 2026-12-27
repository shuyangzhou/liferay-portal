/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osgi.service.tracker.collections.internal.map;

import com.liferay.osgi.service.tracker.collections.ServiceReferenceServiceTuple;
import com.liferay.osgi.service.tracker.collections.internal.ServiceReferenceServiceTupleComparator;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerBucket;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerBucketFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.osgi.framework.ServiceReference;

/**
 * @author Carlos Sierra Andrés
 */
public class MultiValueServiceTrackerBucketFactory<SR, TS>
	implements ServiceTrackerBucketFactory<SR, TS, List<TS>> {

	public MultiValueServiceTrackerBucketFactory() {
		_comparator = Collections.reverseOrder();
	}

	public MultiValueServiceTrackerBucketFactory(
		Comparator<ServiceReference<SR>> comparator) {

		_comparator = comparator;
	}

	@Override
	public ServiceTrackerBucket<SR, TS, List<TS>> create() {
		return new ListServiceTrackerBucket();
	}

	private final Comparator<ServiceReference<SR>> _comparator;

	private class ListServiceTrackerBucket
		implements ServiceTrackerBucket<SR, TS, List<TS>> {

		@Override
		public List<TS> getContent() {
			List<TS> services = _services;

			if (services == null) {
				return _fetchServices();
			}

			return services;
		}

		@Override
		public synchronized boolean isDisposable() {
			return _serviceReferenceServiceTuples.isEmpty();
		}

		@Override
		public synchronized void remove(
			ServiceReferenceServiceTuple<SR, TS> serviceReferenceServiceTuple) {

			_serviceReferenceServiceTuples.remove(serviceReferenceServiceTuple);

			_rebuild();
		}

		@Override
		public synchronized void store(
			ServiceReferenceServiceTuple<SR, TS> serviceReferenceServiceTuple) {

			_serviceReferenceServiceTuples.remove(serviceReferenceServiceTuple);

			int index = Collections.binarySearch(
				_serviceReferenceServiceTuples, serviceReferenceServiceTuple,
				_serviceReferenceServiceTupleComparator);

			if (index < 0) {
				index = -index - 1;
			}

			_serviceReferenceServiceTuples.add(
				index, serviceReferenceServiceTuple);

			_rebuild();
		}

		private List<TS> _fetchServices() {
			int modificationCount = 0;
			List<ServiceReferenceServiceTuple<SR, TS>>
				serviceReferenceServiceTuples = null;

			synchronized (this) {
				modificationCount = _modificationCount;
				serviceReferenceServiceTuples = new ArrayList<>(
					_serviceReferenceServiceTuples);
			}

			List<TS> services = new ArrayList<>(
				serviceReferenceServiceTuples.size());

			for (ServiceReferenceServiceTuple<SR, TS>
					serviceReferenceServiceTuple :
						serviceReferenceServiceTuples) {

				TS service = LazyKeyedServiceReferenceServiceTuple.fetchService(
					serviceReferenceServiceTuple);

				if (service == null) {
					continue;
				}

				services.add(service);
			}

			if (services.isEmpty()) {
				return null;
			}

			services = Collections.unmodifiableList(services);

			if (services.size() == serviceReferenceServiceTuples.size()) {
				synchronized (this) {
					if (modificationCount == _modificationCount) {
						_services = services;
					}
				}
			}

			return services;
		}

		private void _rebuild() {
			_modificationCount++;

			List<TS> services = new ArrayList<>(
				_serviceReferenceServiceTuples.size());

			for (ServiceReferenceServiceTuple<SR, TS>
					serviceReferenceServiceTuple :
						_serviceReferenceServiceTuples) {

				TS service = serviceReferenceServiceTuple.getService();

				if (service == null) {
					_services = null;

					return;
				}

				services.add(service);
			}

			_services = Collections.unmodifiableList(services);
		}

		private int _modificationCount;
		private final ServiceReferenceServiceTupleComparator<SR>
			_serviceReferenceServiceTupleComparator =
				new ServiceReferenceServiceTupleComparator<>(_comparator);
		private final List<ServiceReferenceServiceTuple<SR, TS>>
			_serviceReferenceServiceTuples = new ArrayList<>();
		private volatile List<TS> _services = new ArrayList<>();

	}

}