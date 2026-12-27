/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osgi.service.tracker.collections.internal.map;

import com.liferay.osgi.service.tracker.collections.EagerServiceTrackerCustomizer;
import com.liferay.osgi.service.tracker.collections.LazyServiceTrackerCustomizer;
import com.liferay.osgi.service.tracker.collections.internal.ServiceTrackerManager;
import com.liferay.osgi.service.tracker.collections.internal.ServiceTrackerUtil;
import com.liferay.osgi.service.tracker.collections.map.KeyedServiceReferenceServiceTuple;
import com.liferay.osgi.service.tracker.collections.map.ServiceReferenceMapper;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerBucket;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerBucketFactory;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapListener;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.util.tracker.ServiceTrackerCustomizer;

/**
 * @author Carlos Sierra Andrés
 */
public class ServiceTrackerMapImpl<K, SR, TS, R>
	implements ServiceTrackerMap<K, R> {

	public ServiceTrackerMapImpl(
		BundleContext bundleContext, Class<?> clazz, String filterString,
		ServiceReferenceMapper<K, ? super SR> serviceReferenceMapper,
		ServiceTrackerCustomizer<SR, TS> serviceTrackerCustomizer,
		ServiceTrackerBucketFactory<SR, TS, R> serviceTrackerMapBucketFactory,
		ServiceTrackerMapListener<K, TS, R> serviceTrackerMapListener) {

		if ((serviceTrackerCustomizer instanceof
				LazyServiceTrackerCustomizer) &&
			(serviceTrackerMapListener != null)) {

			throw new IllegalArgumentException(
				"A lazy service tracker customizer cannot be used with a " +
					"service tracker map listener");
		}

		_serviceReferenceMapper = serviceReferenceMapper;
		_serviceTrackerCustomizer = serviceTrackerCustomizer;
		_serviceTrackerMapBucketFactory = serviceTrackerMapBucketFactory;
		_serviceTrackerMapListener = serviceTrackerMapListener;

		boolean trackAllServices = false;

		if (clazz == null) {
			trackAllServices = true;
		}

		_serviceTrackerManager = new ServiceTrackerManager(
			ServiceTrackerUtil.createServiceTracker(
				bundleContext, clazz, filterString,
				new ServiceReferenceServiceTrackerCustomizer()),
			trackAllServices);

		if (_serviceTrackerCustomizer instanceof
				EagerServiceTrackerCustomizer) {

			_serviceTrackerManager.open();
		}
	}

	@Override
	public void close() {
		_serviceTrackerManager.close();
	}

	@Override
	public boolean containsKey(K key) {
		_serviceTrackerManager.open();

		return _serviceTrackerBuckets.containsKey(key);
	}

	@Override
	public R getService(K key) {
		_serviceTrackerManager.open();

		ServiceTrackerBucket<SR, TS, R> serviceTrackerBucket =
			_serviceTrackerBuckets.get(key);

		if (serviceTrackerBucket == null) {
			return null;
		}

		return serviceTrackerBucket.getContent();
	}

	@Override
	public Set<K> keySet() {
		_serviceTrackerManager.open();

		return Collections.unmodifiableSet(_serviceTrackerBuckets.keySet());
	}

	@Override
	public Collection<R> values() {
		_serviceTrackerManager.open();

		return Collections.unmodifiableCollection(_getServices());
	}

	private void _addEmittedKey(
		K key,
		KeyedServiceReferenceServiceTuple<SR, TS, K>
			keyedServiceReferenceServiceTuple) {

		keyedServiceReferenceServiceTuple.addEmittedKey(key);

		if (_serviceTrackerMapListener == null) {
			return;
		}

		ServiceTrackerBucket<SR, TS, R> serviceTrackerBucket =
			_serviceTrackerBuckets.get(key);

		_serviceTrackerMapListener.keyEmitted(
			ServiceTrackerMapImpl.this, key,
			keyedServiceReferenceServiceTuple.getService(),
			serviceTrackerBucket.getContent());
	}

	private Collection<R> _getServices() {
		Collection<R> services = new ArrayList<>();

		for (ServiceTrackerBucket<SR, TS, R> serviceTrackerBucket :
				_serviceTrackerBuckets.values()) {

			R content = serviceTrackerBucket.getContent();

			if (content == null) {
				continue;
			}

			services.add(content);
		}

		return services;
	}

	private void _removeKeys(
		List<K> keptKeys,
		KeyedServiceReferenceServiceTuple<SR, TS, K>
			keyedServiceReferenceServiceTuple) {

		List<K> emittedKeys =
			keyedServiceReferenceServiceTuple.getEmittedKeys();

		for (K emittedKey : emittedKeys) {
			ServiceTrackerBucket<SR, TS, R> serviceTrackerBucket =
				_serviceTrackerBuckets.get(emittedKey);

			if (serviceTrackerBucket == null) {
				continue;
			}

			if (!keptKeys.contains(emittedKey)) {
				_serviceTrackerBuckets.computeIfPresent(
					emittedKey,
					(key, currentServiceTrackerBucket) -> {
						currentServiceTrackerBucket.remove(
							keyedServiceReferenceServiceTuple);

						if (currentServiceTrackerBucket.isDisposable()) {
							return null;
						}

						return currentServiceTrackerBucket;
					});
			}

			if (_serviceTrackerMapListener == null) {
				continue;
			}

			_serviceTrackerMapListener.keyRemoved(
				ServiceTrackerMapImpl.this, emittedKey,
				keyedServiceReferenceServiceTuple.getService(),
				serviceTrackerBucket.getContent());
		}

		emittedKeys.clear();
	}

	private void _storeKey(
		K key,
		KeyedServiceReferenceServiceTuple<SR, TS, K>
			keyedServiceReferenceServiceTuple) {

		_serviceTrackerBuckets.compute(
			key,
			(currentKey, serviceTrackerBucket) -> {
				if (serviceTrackerBucket == null) {
					serviceTrackerBucket =
						_serviceTrackerMapBucketFactory.create();
				}

				serviceTrackerBucket.store(keyedServiceReferenceServiceTuple);

				return serviceTrackerBucket;
			});
	}

	private final ServiceReferenceMapper<K, ? super SR> _serviceReferenceMapper;
	private final ConcurrentMap<K, ServiceTrackerBucket<SR, TS, R>>
		_serviceTrackerBuckets = new ConcurrentHashMap<>();
	private final ServiceTrackerCustomizer<SR, TS> _serviceTrackerCustomizer;
	private final ServiceTrackerManager _serviceTrackerManager;
	private final ServiceTrackerBucketFactory<SR, TS, R>
		_serviceTrackerMapBucketFactory;
	private final ServiceTrackerMapListener<K, TS, R>
		_serviceTrackerMapListener;

	private class DefaultEmitter implements ServiceReferenceMapper.Emitter<K> {

		public DefaultEmitter(ServiceReference<SR> serviceReference) {
			_serviceReference = serviceReference;
		}

		@Override
		public void emit(K key) {
			if (_keyedServiceReferenceServiceTuple == null) {
				if (_serviceTrackerCustomizer instanceof
						LazyServiceTrackerCustomizer) {

					_keyedServiceReferenceServiceTuple =
						new LazyKeyedServiceReferenceServiceTuple<>(
							_serviceReference, _serviceTrackerCustomizer);
				}
				else if (!_invokedServiceTrackerCustomizer) {
					TS service = _serviceTrackerCustomizer.addingService(
						_serviceReference);

					_invokedServiceTrackerCustomizer = true;

					if (service == null) {
						return;
					}

					_keyedServiceReferenceServiceTuple =
						new KeyedServiceReferenceServiceTuple<>(
							_serviceReference, service);
				}
				else {
					return;
				}
			}

			_storeKey(key, _keyedServiceReferenceServiceTuple);

			_addEmittedKey(key, _keyedServiceReferenceServiceTuple);
		}

		public KeyedServiceReferenceServiceTuple<SR, TS, K>
			getServiceReferenceServiceTuple() {

			return _keyedServiceReferenceServiceTuple;
		}

		private boolean _invokedServiceTrackerCustomizer;
		private KeyedServiceReferenceServiceTuple<SR, TS, K>
			_keyedServiceReferenceServiceTuple;
		private final ServiceReference<SR> _serviceReference;

	}

	private class ServiceReferenceServiceTrackerCustomizer
		implements ServiceTrackerCustomizer
			<SR, KeyedServiceReferenceServiceTuple<SR, TS, K>> {

		@Override
		@SuppressWarnings({"rawtypes", "unchecked"})
		public KeyedServiceReferenceServiceTuple<SR, TS, K> addingService(
			ServiceReference<SR> serviceReference) {

			DefaultEmitter defaultEmitter = new DefaultEmitter(
				serviceReference);

			_serviceReferenceMapper.map(
				(ServiceReference)serviceReference, defaultEmitter);

			return defaultEmitter.getServiceReferenceServiceTuple();
		}

		@Override
		@SuppressWarnings({"rawtypes", "unchecked"})
		public void modifiedService(
			ServiceReference<SR> serviceReference,
			KeyedServiceReferenceServiceTuple<SR, TS, K>
				keyedServiceReferenceServiceTuple) {

			TS service = keyedServiceReferenceServiceTuple.getService();

			if (service != null) {
				_serviceTrackerCustomizer.modifiedService(
					serviceReference, service);
			}

			List<K> keys = new ArrayList<>();

			_serviceReferenceMapper.map(
				(ServiceReference)serviceReference, keys::add);

			for (K key : keys) {
				_storeKey(key, keyedServiceReferenceServiceTuple);
			}

			_removeKeys(keys, keyedServiceReferenceServiceTuple);

			for (K key : keys) {
				_addEmittedKey(key, keyedServiceReferenceServiceTuple);
			}
		}

		@Override
		public void removedService(
			ServiceReference<SR> serviceReference,
			KeyedServiceReferenceServiceTuple<SR, TS, K>
				keyedServiceReferenceServiceTuple) {

			_removeKeys(
				Collections.emptyList(), keyedServiceReferenceServiceTuple);

			if (keyedServiceReferenceServiceTuple instanceof
					LazyKeyedServiceReferenceServiceTuple<SR, TS, K>
						lazyKeyedServiceReferenceServiceTuple) {

				TS service = lazyKeyedServiceReferenceServiceTuple.close();

				if (service != null) {
					_serviceTrackerCustomizer.removedService(
						serviceReference, service);
				}

				return;
			}

			_serviceTrackerCustomizer.removedService(
				serviceReference,
				keyedServiceReferenceServiceTuple.getService());
		}

	}

}