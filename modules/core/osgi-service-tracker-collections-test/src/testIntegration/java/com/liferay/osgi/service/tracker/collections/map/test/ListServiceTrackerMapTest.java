/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osgi.service.tracker.collections.map.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.osgi.service.tracker.collections.LazyServiceTrackerCustomizer;
import com.liferay.osgi.service.tracker.collections.map.PropertyServiceReferenceMapper;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerCustomizerFactory;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapFactory;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapListener;
import com.liferay.petra.reflect.ReflectionUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Carlos Sierra Andrés
 */
@RunWith(Arquillian.class)
public class ListServiceTrackerMapTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() {
		Bundle bundle = FrameworkUtil.getBundle(
			ListServiceTrackerMapTest.class);

		_bundleContext = bundle.getBundleContext();
	}

	@After
	public void tearDown() {
		if (_serviceTrackerMap != null) {
			_serviceTrackerMap.close();
		}

		for (ServiceRegistration<?> serviceRegistration :
				_serviceRegistrations) {

			serviceRegistration.unregister();
		}

		_serviceRegistrations.clear();
	}

	@Test
	public void testGestServiceWithDifferentRanking() {
		_serviceTrackerMap = createServiceTrackerMap(_bundleContext);

		TrackedOne trackedOne1 = new TrackedOne();

		_serviceRegistrations.add(registerService(trackedOne1, 1));

		TrackedOne trackedOne3 = new TrackedOne();

		_serviceRegistrations.add(registerService(trackedOne3, 3));

		TrackedOne trackedOne2 = new TrackedOne();

		_serviceRegistrations.add(registerService(trackedOne2, 2));

		List<TrackedOne> trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 3, trackedOnes.size());

		Iterator<? extends TrackedOne> iterator = trackedOnes.iterator();

		Assert.assertEquals(trackedOne3, iterator.next());
		Assert.assertEquals(trackedOne2, iterator.next());
		Assert.assertEquals(trackedOne1, iterator.next());
	}

	@Test
	public void testGestServiceWithUnregistering() {
		_serviceTrackerMap = createServiceTrackerMap(_bundleContext);

		TrackedOne trackedOne1 = new TrackedOne();

		_serviceRegistrations.add(registerService(trackedOne1, 1));

		TrackedOne trackedOne3 = new TrackedOne();

		_serviceRegistrations.add(registerService(trackedOne3, 3));

		TrackedOne trackedOne2 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration2 = registerService(
			trackedOne2, 2);

		List<TrackedOne> trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 3, trackedOnes.size());

		Iterator<? extends TrackedOne> iterator = trackedOnes.iterator();

		serviceRegistration2.unregister();

		// Deregistering a service should not affect an already existing
		// collection or iterator

		Assert.assertEquals(trackedOne3, iterator.next());
		Assert.assertEquals(trackedOne2, iterator.next());
		Assert.assertEquals(trackedOne1, iterator.next());

		trackedOnes = _serviceTrackerMap.getService("aTarget");

		// Getting the list of services should return a list with the affected
		// changes

		Assert.assertEquals(trackedOnes.toString(), 2, trackedOnes.size());

		iterator = trackedOnes.iterator();

		Assert.assertEquals(trackedOne3, iterator.next());
		Assert.assertEquals(trackedOne1, iterator.next());
	}

	@Test
	public void testGestServiceWithUnregisteringAndCustomComparator() {
		_serviceTrackerMap = createServiceTrackerMap(
			_bundleContext, (serviceReference1, serviceReference2) -> 0);

		TrackedOne trackedOne1 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration1 = registerService(
			trackedOne1);

		ServiceRegistration<TrackedOne> serviceRegistration2 = registerService(
			new TrackedOne());

		TrackedOne trackedOne3 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration3 = registerService(
			trackedOne3);

		serviceRegistration2.unregister();

		List<TrackedOne> trackedOnes = _serviceTrackerMap.getService("aTarget");

		// Getting the list of services should return a list with the affected
		// changes

		Assert.assertTrue(
			trackedOnes.toString(), trackedOnes.contains(trackedOne1));
		Assert.assertTrue(
			trackedOnes.toString(), trackedOnes.contains(trackedOne3));
		Assert.assertEquals(trackedOnes.toString(), 2, trackedOnes.size());

		serviceRegistration3.unregister();

		trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertTrue(
			trackedOnes.toString(), trackedOnes.contains(trackedOne1));
		Assert.assertEquals(trackedOnes.toString(), 1, trackedOnes.size());

		serviceRegistration1.unregister();
	}

	@Test
	public void testGetServiceWithChangingServiceRanking() {
		_serviceTrackerMap = createServiceTrackerMap(_bundleContext);

		TrackedOne trackedOne1 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration1 = registerService(
			trackedOne1, -1);

		TrackedOne trackedOne2 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration2 = registerService(
			trackedOne2, 0);

		TrackedOne trackedOne3 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration3 = registerService(
			trackedOne3, 1);

		List<TrackedOne> trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 3, trackedOnes.size());

		Iterator<? extends TrackedOne> iterator = trackedOnes.iterator();

		Assert.assertEquals(trackedOne3, iterator.next());
		Assert.assertEquals(trackedOne2, iterator.next());
		Assert.assertEquals(trackedOne1, iterator.next());

		Hashtable<String, Object> properties = new Hashtable<>();

		properties.put("service.ranking", -2);
		properties.put("target", "aTarget");

		serviceRegistration3.setProperties(properties);

		trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 3, trackedOnes.size());

		iterator = trackedOnes.iterator();

		Assert.assertEquals(trackedOne2, iterator.next());
		Assert.assertEquals(trackedOne1, iterator.next());
		Assert.assertEquals(trackedOne3, iterator.next());

		properties = new Hashtable<>();

		properties.put("service.ranking", 1);
		properties.put("target", "aTarget");

		serviceRegistration3.setProperties(properties);

		trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 3, trackedOnes.size());

		iterator = trackedOnes.iterator();

		Assert.assertEquals(trackedOne3, iterator.next());
		Assert.assertEquals(trackedOne2, iterator.next());
		Assert.assertEquals(trackedOne1, iterator.next());

		properties = new Hashtable<>();

		properties.put("target", "aTarget");

		serviceRegistration2.setProperties(properties);
		serviceRegistration3.setProperties(properties);

		trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 3, trackedOnes.size());

		iterator = trackedOnes.iterator();

		Assert.assertEquals(trackedOne2, iterator.next());
		Assert.assertEquals(trackedOne3, iterator.next());
		Assert.assertEquals(trackedOne1, iterator.next());

		serviceRegistration1.unregister();
		serviceRegistration2.unregister();
		serviceRegistration3.unregister();
	}

	@Test
	public void testGetServiceWithCustomComparatorReturningZero() {
		_serviceTrackerMap = ServiceTrackerMapFactory.openMultiValueMap(
			_bundleContext, TrackedOne.class, null,
			new PropertyServiceReferenceMapper<>("target"),
			(serviceReference1, serviceReference2) -> 0);

		_serviceRegistrations.add(registerService(new TrackedOne()));
		_serviceRegistrations.add(registerService(new TrackedOne()));

		List<TrackedOne> trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 2, trackedOnes.size());
	}

	@Test
	public void testGetServiceWithLazyServiceTrackerCustomizer() {
		List<ServiceReference<?>> serviceReferences = new ArrayList<>();

		BundleContextWrapper bundleContextWrapper = _wrapContext(
			serviceReferences);

		_serviceTrackerMap = ServiceTrackerMapFactory.openMultiValueMap(
			bundleContextWrapper, TrackedOne.class, "target",
			ServiceTrackerCustomizerFactory.<TrackedOne>lazyService(
				bundleContextWrapper));

		TrackedOne trackedOne1 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration1 = registerService(
			trackedOne1, 1);

		_serviceRegistrations.add(serviceRegistration1);

		TrackedOne trackedOne3 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration3 = registerService(
			trackedOne3, 3);

		_serviceRegistrations.add(serviceRegistration3);

		TrackedOne trackedOne2 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration2 = registerService(
			trackedOne2, 2);

		_serviceRegistrations.add(serviceRegistration2);

		TrackedOne trackedOne4 = new TrackedOne();

		_serviceRegistrations.add(
			registerService(trackedOne4, "anotherTarget"));

		Assert.assertTrue(_serviceTrackerMap.containsKey("aTarget"));

		Set<String> keys = _serviceTrackerMap.keySet();

		Assert.assertEquals(keys.toString(), 2, keys.size());

		Assert.assertEquals(
			serviceReferences.toString(), 0, serviceReferences.size());

		List<TrackedOne> trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(
			Arrays.asList(trackedOne3, trackedOne2, trackedOne1), trackedOnes);

		Assert.assertEquals(
			Arrays.asList(
				serviceRegistration3.getReference(),
				serviceRegistration2.getReference(),
				serviceRegistration1.getReference()),
			serviceReferences);

		Assert.assertSame(
			trackedOnes, _serviceTrackerMap.getService("aTarget"));
		Assert.assertEquals(
			serviceReferences.toString(), 3, serviceReferences.size());

		Assert.assertEquals(
			Collections.singletonList(trackedOne4),
			_serviceTrackerMap.getService("anotherTarget"));
		Assert.assertEquals(
			serviceReferences.toString(), 4, serviceReferences.size());

		_serviceTrackerMap.close();

		Map<ServiceReference<?>, AtomicInteger> serviceReferenceCountsMap =
			bundleContextWrapper.getServiceReferenceCountsMap();

		Collection<AtomicInteger> serviceReferenceCounts =
			serviceReferenceCountsMap.values();

		Assert.assertEquals(
			serviceReferenceCounts.toString(), 4,
			serviceReferenceCounts.size());

		for (AtomicInteger serviceReferenceCount : serviceReferenceCounts) {
			Assert.assertEquals(0, serviceReferenceCount.get());
		}
	}

	@Test
	public void testGetServiceWithLazyServiceTrackerCustomizerAndChangingServiceRanking() {
		List<ServiceReference<?>> serviceReferences = new ArrayList<>();

		BundleContextWrapper bundleContextWrapper = _wrapContext(
			serviceReferences);

		_serviceTrackerMap = ServiceTrackerMapFactory.openMultiValueMap(
			bundleContextWrapper, TrackedOne.class, "target",
			ServiceTrackerCustomizerFactory.<TrackedOne>lazyService(
				bundleContextWrapper));

		TrackedOne trackedOne1 = new TrackedOne();

		_serviceRegistrations.add(registerService(trackedOne1, 1));

		TrackedOne trackedOne2 = new TrackedOne();

		_serviceRegistrations.add(registerService(trackedOne2, 2));

		TrackedOne trackedOne3 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration3 = registerService(
			trackedOne3, 3);

		_serviceRegistrations.add(serviceRegistration3);

		Assert.assertTrue(_serviceTrackerMap.containsKey("aTarget"));

		Hashtable<String, Object> properties = new Hashtable<>();

		properties.put("service.ranking", 0);
		properties.put("target", "aTarget");

		serviceRegistration3.setProperties(properties);

		Assert.assertEquals(
			serviceReferences.toString(), 0, serviceReferences.size());

		Assert.assertEquals(
			Arrays.asList(trackedOne2, trackedOne1, trackedOne3),
			_serviceTrackerMap.getService("aTarget"));
		Assert.assertEquals(
			serviceReferences.toString(), 3, serviceReferences.size());

		properties = new Hashtable<>();

		properties.put("service.ranking", 3);
		properties.put("target", "aTarget");

		serviceRegistration3.setProperties(properties);

		Assert.assertEquals(
			Arrays.asList(trackedOne3, trackedOne2, trackedOne1),
			_serviceTrackerMap.getService("aTarget"));

		TrackedOne trackedOne4 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration4 = registerService(
			trackedOne4, 4);

		_serviceRegistrations.add(serviceRegistration4);

		Assert.assertEquals(
			serviceReferences.toString(), 3, serviceReferences.size());

		Assert.assertEquals(
			Arrays.asList(trackedOne4, trackedOne3, trackedOne2, trackedOne1),
			_serviceTrackerMap.getService("aTarget"));
		Assert.assertEquals(
			serviceRegistration4.getReference(), serviceReferences.get(3));
		Assert.assertEquals(
			serviceReferences.toString(), 4, serviceReferences.size());
	}

	@Test
	public void testGetServiceWithLazyServiceTrackerCustomizerAndConcurrentReads()
		throws Exception {

		CyclicBarrier cyclicBarrier = new CyclicBarrier(2);
		List<String> methodNames = new CopyOnWriteArrayList<>();
		List<TrackedTwo> removedTrackedTwos = new CopyOnWriteArrayList<>();

		try (ServiceTrackerMap<String, List<TrackedTwo>> serviceTrackerMap =
				ServiceTrackerMapFactory.openMultiValueMap(
					_bundleContext, TrackedOne.class, "target",
					new TestLazyServiceTrackerCustomizer(methodNames) {

						@Override
						public TrackedTwo addingService(
							ServiceReference<TrackedOne> serviceReference) {

							try {
								cyclicBarrier.await(10, TimeUnit.SECONDS);
							}
							catch (Exception exception) {
								ReflectionUtil.throwException(exception);
							}

							return super.addingService(serviceReference);
						}

						@Override
						public void removedService(
							ServiceReference<TrackedOne> serviceReference,
							TrackedTwo trackedTwo) {

							removedTrackedTwos.add(trackedTwo);

							super.removedService(serviceReference, trackedTwo);
						}

					})) {

			serviceTrackerMap.keySet();

			_serviceRegistrations.add(registerService(new TrackedOne()));

			FutureTask<List<TrackedTwo>> futureTask1 = new FutureTask<>(
				() -> serviceTrackerMap.getService("aTarget"));

			Thread thread1 = new Thread(futureTask1);

			thread1.start();

			FutureTask<List<TrackedTwo>> futureTask2 = new FutureTask<>(
				() -> serviceTrackerMap.getService("aTarget"));

			Thread thread2 = new Thread(futureTask2);

			thread2.start();

			List<TrackedTwo> trackedTwos = futureTask1.get(
				10, TimeUnit.SECONDS);

			Assert.assertEquals(trackedTwos.toString(), 1, trackedTwos.size());
			Assert.assertEquals(
				trackedTwos, futureTask2.get(10, TimeUnit.SECONDS));

			Assert.assertEquals(
				Arrays.asList(
					"addingService", "addingService", "removedService"),
				methodNames);
			Assert.assertNotSame(trackedTwos.get(0), removedTrackedTwos.get(0));
			Assert.assertEquals(
				removedTrackedTwos.toString(), 1, removedTrackedTwos.size());

			Assert.assertEquals(
				trackedTwos, serviceTrackerMap.getService("aTarget"));
			Assert.assertSame(
				serviceTrackerMap.getService("aTarget"),
				serviceTrackerMap.getService("aTarget"));
			Assert.assertEquals(methodNames.toString(), 3, methodNames.size());
		}

		Assert.assertEquals(
			Arrays.asList(
				"addingService", "addingService", "removedService",
				"removedService"),
			methodNames);
	}

	@Test
	public void testGetServiceWithLazyServiceTrackerCustomizerAndModifiedService() {
		List<String> methodNames = new ArrayList<>();

		try (ServiceTrackerMap<String, List<TrackedTwo>> serviceTrackerMap =
				ServiceTrackerMapFactory.openMultiValueMap(
					_bundleContext, TrackedOne.class, "target",
					new TestLazyServiceTrackerCustomizer(methodNames))) {

			TrackedOne trackedOne = new TrackedOne();

			ServiceRegistration<TrackedOne> serviceRegistration =
				registerService(trackedOne, "one");

			_serviceRegistrations.add(serviceRegistration);

			Assert.assertTrue(serviceTrackerMap.containsKey("one"));

			Hashtable<String, Object> properties = new Hashtable<>();

			properties.put("target", "two");

			serviceRegistration.setProperties(properties);

			Assert.assertFalse(serviceTrackerMap.containsKey("one"));
			Assert.assertTrue(serviceTrackerMap.containsKey("two"));
			Assert.assertEquals(methodNames.toString(), 0, methodNames.size());

			List<TrackedTwo> trackedTwos = serviceTrackerMap.getService("two");

			TrackedTwo trackedTwo = trackedTwos.get(0);

			Assert.assertSame(trackedOne, trackedTwo.getTrackedOne());

			Assert.assertEquals(trackedTwos.toString(), 1, trackedTwos.size());

			Assert.assertEquals(
				Collections.singletonList("addingService"), methodNames);

			properties = new Hashtable<>();

			properties.put("target", "three");

			serviceRegistration.setProperties(properties);

			Assert.assertEquals(
				Arrays.asList("addingService", "modifiedService"), methodNames);
			Assert.assertNull(serviceTrackerMap.getService("two"));
			Assert.assertEquals(
				Collections.singletonList(trackedTwo),
				serviceTrackerMap.getService("three"));
			Assert.assertEquals(methodNames.toString(), 2, methodNames.size());
		}

		Assert.assertEquals(
			Arrays.asList("addingService", "modifiedService", "removedService"),
			methodNames);
	}

	@Test
	public void testGetServiceWithLazyServiceTrackerCustomizerAndReentrantRead() {
		AtomicReference<ServiceTrackerMap<String, List<TrackedTwo>>>
			atomicReference = new AtomicReference<>();
		List<String> methodNames = new ArrayList<>();
		List<List<TrackedTwo>> reentrantTrackedTwosList = new ArrayList<>();

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				_CLASS_NAME_LAZY_KEYED_SERVICE_REFERENCE_SERVICE_TUPLE,
				LoggerTestUtil.WARN);
			ServiceTrackerMap<String, List<TrackedTwo>> serviceTrackerMap =
				ServiceTrackerMapFactory.openMultiValueMap(
					_bundleContext, TrackedOne.class, "target",
					new TestLazyServiceTrackerCustomizer(methodNames) {

						@Override
						public TrackedTwo addingService(
							ServiceReference<TrackedOne> serviceReference) {

							ServiceTrackerMap<String, List<TrackedTwo>>
								reentrantServiceTrackerMap =
									atomicReference.get();

							reentrantTrackedTwosList.add(
								reentrantServiceTrackerMap.getService(
									"aTarget"));

							return super.addingService(serviceReference);
						}

					})) {

			atomicReference.set(serviceTrackerMap);

			TrackedOne trackedOne = new TrackedOne();

			ServiceRegistration<TrackedOne> serviceRegistration =
				registerService(trackedOne);

			_serviceRegistrations.add(serviceRegistration);

			List<TrackedTwo> trackedTwos = serviceTrackerMap.getService(
				"aTarget");

			TrackedTwo trackedTwo = trackedTwos.get(0);

			Assert.assertSame(trackedOne, trackedTwo.getTrackedOne());

			Assert.assertEquals(trackedTwos.toString(), 1, trackedTwos.size());

			Assert.assertEquals(
				Collections.singletonList(null), reentrantTrackedTwosList);
			Assert.assertEquals(
				Collections.singletonList("addingService"), methodNames);

			List<LogEntry> logEntries = logCapture.getLogEntries();

			LogEntry logEntry = logEntries.get(0);

			Assert.assertEquals(
				"Unable to get service " + serviceRegistration.getReference(),
				logEntry.getMessage());
			Assert.assertEquals(LoggerTestUtil.WARN, logEntry.getPriority());
			Assert.assertNull(logEntry.getThrowable());

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
		}
	}

	@Test
	public void testGetServiceWithLazyServiceTrackerCustomizerAndUnregistering() {
		List<String> methodNames = new ArrayList<>();

		try (ServiceTrackerMap<String, List<TrackedTwo>> serviceTrackerMap =
				ServiceTrackerMapFactory.openMultiValueMap(
					_bundleContext, TrackedOne.class, "target",
					new TestLazyServiceTrackerCustomizer(methodNames))) {

			ServiceRegistration<TrackedOne> serviceRegistration1 =
				registerService(new TrackedOne(), 1);

			TrackedOne trackedOne2 = new TrackedOne();

			ServiceRegistration<TrackedOne> serviceRegistration2 =
				registerService(trackedOne2, 2);

			Assert.assertTrue(serviceTrackerMap.containsKey("aTarget"));

			serviceRegistration1.unregister();

			Assert.assertEquals(methodNames.toString(), 0, methodNames.size());

			List<TrackedTwo> trackedTwos = serviceTrackerMap.getService(
				"aTarget");

			TrackedTwo trackedTwo = trackedTwos.get(0);

			Assert.assertSame(trackedOne2, trackedTwo.getTrackedOne());

			Assert.assertEquals(trackedTwos.toString(), 1, trackedTwos.size());

			Assert.assertEquals(
				Collections.singletonList("addingService"), methodNames);

			serviceRegistration2.unregister();

			Assert.assertEquals(
				Arrays.asList("addingService", "removedService"), methodNames);
			Assert.assertNull(serviceTrackerMap.getService("aTarget"));
			Assert.assertFalse(serviceTrackerMap.containsKey("aTarget"));
		}

		Assert.assertEquals(methodNames.toString(), 2, methodNames.size());
	}

	@Test
	public void testGetServiceWithLazyServiceTrackerCustomizerReturningNull() {
		AtomicBoolean atomicBoolean = new AtomicBoolean(true);
		List<String> methodNames = new ArrayList<>();

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				_CLASS_NAME_LAZY_KEYED_SERVICE_REFERENCE_SERVICE_TUPLE,
				LoggerTestUtil.WARN);
			ServiceTrackerMap<String, List<TrackedTwo>> serviceTrackerMap =
				ServiceTrackerMapFactory.openMultiValueMap(
					_bundleContext, TrackedOne.class, "target",
					new TestLazyServiceTrackerCustomizer(methodNames) {

						@Override
						public TrackedTwo addingService(
							ServiceReference<TrackedOne> serviceReference) {

							if (Objects.equals(
									serviceReference.getProperty(
										"service.ranking"),
									2) &&
								atomicBoolean.compareAndSet(true, false)) {

								return null;
							}

							return super.addingService(serviceReference);
						}

					})) {

			TrackedOne trackedOne1 = new TrackedOne();

			_serviceRegistrations.add(registerService(trackedOne1, 1));

			TrackedOne trackedOne2 = new TrackedOne();

			ServiceRegistration<TrackedOne> serviceRegistration2 =
				registerService(trackedOne2, 2);

			_serviceRegistrations.add(serviceRegistration2);

			List<TrackedTwo> trackedTwos = serviceTrackerMap.getService(
				"aTarget");

			TrackedTwo trackedTwo1 = trackedTwos.get(0);

			Assert.assertSame(trackedOne1, trackedTwo1.getTrackedOne());

			Assert.assertEquals(trackedTwos.toString(), 1, trackedTwos.size());

			List<LogEntry> logEntries = logCapture.getLogEntries();

			LogEntry logEntry = logEntries.get(0);

			Assert.assertEquals(
				"Unable to get service " + serviceRegistration2.getReference(),
				logEntry.getMessage());
			Assert.assertEquals(LoggerTestUtil.WARN, logEntry.getPriority());
			Assert.assertNull(logEntry.getThrowable());

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());

			trackedTwos = serviceTrackerMap.getService("aTarget");

			TrackedTwo trackedTwo2 = trackedTwos.get(0);

			Assert.assertSame(trackedOne2, trackedTwo2.getTrackedOne());

			Assert.assertSame(trackedTwo1, trackedTwos.get(1));
			Assert.assertEquals(trackedTwos.toString(), 2, trackedTwos.size());
			Assert.assertSame(
				trackedTwos, serviceTrackerMap.getService("aTarget"));
			Assert.assertEquals(
				Arrays.asList("addingService", "addingService"), methodNames);
			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
		}
	}

	@Test
	public void testGetServiceWithRegisteredServiceRanking() {
		_serviceTrackerMap = createServiceTrackerMap(_bundleContext);

		TrackedOne trackedOne1 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration1 = registerService(
			trackedOne1);

		TrackedOne trackedOne2 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration2 = registerService(
			trackedOne2, 0);

		List<TrackedOne> trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 2, trackedOnes.size());

		Iterator<TrackedOne> iterator = trackedOnes.iterator();

		Assert.assertEquals(trackedOne1, iterator.next());
		Assert.assertEquals(trackedOne2, iterator.next());

		serviceRegistration1.unregister();

		serviceRegistration1 = registerService(trackedOne1);

		TrackedOne trackedOne3 = new TrackedOne();

		ServiceRegistration<TrackedOne> serviceRegistration3 = registerService(
			trackedOne3, 1);

		trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 3, trackedOnes.size());

		iterator = trackedOnes.iterator();

		Assert.assertEquals(trackedOne3, iterator.next());
		Assert.assertEquals(trackedOne2, iterator.next());
		Assert.assertEquals(trackedOne1, iterator.next());

		serviceRegistration1.unregister();
		serviceRegistration2.unregister();
		serviceRegistration3.unregister();
	}

	@Test
	public void testGetServiceWithSimpleRegistration() {
		_serviceTrackerMap = createServiceTrackerMap(_bundleContext);

		_serviceRegistrations.add(registerService(new TrackedOne()));

		List<TrackedOne> trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 1, trackedOnes.size());
	}

	@Test
	public void testGetServiceWithSimpleRegistrationTwice() {
		_serviceTrackerMap = createServiceTrackerMap(_bundleContext);

		_serviceRegistrations.add(registerService(new TrackedOne()));
		_serviceRegistrations.add(registerService(new TrackedOne()));

		List<TrackedOne> trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 2, trackedOnes.size());
	}

	@Test
	public void testGetServicesIsNullAfterDeregistration() {
		_serviceTrackerMap = createServiceTrackerMap(_bundleContext);

		ServiceRegistration<TrackedOne> serviceRegistration1 = registerService(
			new TrackedOne());
		ServiceRegistration<TrackedOne> serviceRegistration2 = registerService(
			new TrackedOne());

		Assert.assertNotNull(_serviceTrackerMap.getService("aTarget"));

		serviceRegistration1.unregister();
		serviceRegistration2.unregister();

		Assert.assertNull(_serviceTrackerMap.getService("aTarget"));
	}

	@Test
	public void testGetServicesWithDifferentKeys() {
		_serviceTrackerMap = createServiceTrackerMap(_bundleContext);

		_serviceRegistrations.add(registerService(new TrackedOne(), "aTarget"));
		_serviceRegistrations.add(
			registerService(new TrackedOne(), "anotherTarget"));
		_serviceRegistrations.add(registerService(new TrackedOne(), "aTarget"));
		_serviceRegistrations.add(
			registerService(new TrackedOne(), "anotherTarget"));
		_serviceRegistrations.add(
			registerService(new TrackedOne(), "anotherTarget"));

		List<TrackedOne> aTargetList = _serviceTrackerMap.getService("aTarget");

		Assert.assertNotNull(aTargetList);
		Assert.assertEquals(aTargetList.toString(), 2, aTargetList.size());

		List<TrackedOne> anotherTargetList = _serviceTrackerMap.getService(
			"anotherTarget");

		Assert.assertNotNull(anotherTargetList);
		Assert.assertEquals(
			anotherTargetList.toString(), 3, anotherTargetList.size());
	}

	@Test
	public void testOperationBalancesOutGetServiceAndUngetService() {
		BundleContextWrapper bundleContextWrapper = wrapContext();

		_serviceTrackerMap = createServiceTrackerMap(bundleContextWrapper);

		ServiceRegistration<TrackedOne> serviceRegistration1 = registerService(
			new TrackedOne());

		ServiceRegistration<TrackedOne> serviceRegistration2 = registerService(
			new TrackedOne());

		serviceRegistration2.unregister();

		serviceRegistration2 = registerService(new TrackedOne());

		serviceRegistration2.unregister();

		serviceRegistration1.unregister();

		Map<ServiceReference<?>, AtomicInteger> serviceReferenceCountsMap =
			bundleContextWrapper.getServiceReferenceCountsMap();

		Collection<AtomicInteger> serviceReferenceCounts =
			serviceReferenceCountsMap.values();

		Assert.assertEquals(
			serviceReferenceCounts.toString(), 3,
			serviceReferenceCounts.size());

		for (AtomicInteger serviceReferenceCount : serviceReferenceCounts) {
			Assert.assertEquals(0, serviceReferenceCount.get());
		}
	}

	@Test
	public void testServiceRegistrationInvokesServiceTrackerMapListener() {
		final Collection<TrackedOne> trackedOnes = new ArrayList<>();

		ServiceTrackerMapListener<String, TrackedOne, List<TrackedOne>>
			serviceTrackerMapListener =
				new ServiceTrackerMapListener
					<String, TrackedOne, List<TrackedOne>>() {

					@Override
					public void keyEmitted(
						ServiceTrackerMap<String, List<TrackedOne>>
							serviceTrackerMap,
						String key, TrackedOne serviceTrackedOne,
						List<TrackedOne> contentTrackedOnes) {

						trackedOnes.add(serviceTrackedOne);
					}

					@Override
					public void keyRemoved(
						ServiceTrackerMap<String, List<TrackedOne>>
							serviceTrackerMap,
						String key, TrackedOne serviceTrackedOne,
						List<TrackedOne> contentTrackedOnes) {
					}

				};

		_serviceTrackerMap = createServiceTrackerMap(serviceTrackerMapListener);

		_serviceRegistrations.add(registerService(new TrackedOne()));

		Assert.assertEquals(trackedOnes.toString(), 1, trackedOnes.size());
	}

	@Test
	public void testServiceTrackerMapListenerCannotModifyContent() {
		ServiceTrackerMapListener<String, TrackedOne, List<TrackedOne>>
			serviceTrackerMapListener =
				new ServiceTrackerMapListener
					<String, TrackedOne, List<TrackedOne>>() {

					@Override
					public void keyEmitted(
						ServiceTrackerMap<String, List<TrackedOne>>
							serviceTrackerMap,
						String key, TrackedOne serviceTrackedOne,
						List<TrackedOne> contentTrackedOnes) {

						try {
							contentTrackedOnes.add(new TrackedOne("spurious"));
						}
						catch (Exception exception) {
						}
					}

					@Override
					public void keyRemoved(
						ServiceTrackerMap<String, List<TrackedOne>>
							serviceTrackerMap,
						String key, TrackedOne serviceTrackedOne,
						List<TrackedOne> contentTrackedOnes) {
					}

				};

		_serviceTrackerMap = createServiceTrackerMap(serviceTrackerMapListener);

		_serviceRegistrations.add(registerService(new TrackedOne(), "aTarget"));

		List<TrackedOne> trackedOnes = _serviceTrackerMap.getService("aTarget");

		Assert.assertEquals(trackedOnes.toString(), 1, trackedOnes.size());
	}

	@Test
	public void testServiceTrackerMapListenerKeyEmitted() throws Throwable {
		final TrackedOne trackedOne = new TrackedOne();

		final Collection<Throwable> throwables = new ArrayList<>();

		ServiceTrackerMapListener<String, TrackedOne, List<TrackedOne>>
			serviceTrackerMapListener =
				new ServiceTrackerMapListener
					<String, TrackedOne, List<TrackedOne>>() {

					@Override
					public void keyEmitted(
						ServiceTrackerMap<String, List<TrackedOne>>
							serviceTrackerMap,
						String key, TrackedOne serviceTrackedOne,
						List<TrackedOne> contentTrackedOnes) {

						try {
							Assert.assertEquals("aTarget", key);
							Assert.assertEquals(trackedOne, serviceTrackedOne);
							Assert.assertEquals(
								contentTrackedOnes, Arrays.asList(trackedOne));
						}
						catch (Throwable throwable) {
							throwables.add(throwable);
						}
					}

					@Override
					public void keyRemoved(
						ServiceTrackerMap<String, List<TrackedOne>>
							serviceTrackerMap,
						String key, TrackedOne serviceTrackedOne,
						List<TrackedOne> contentTrackedOnes) {
					}

				};

		_serviceTrackerMap = createServiceTrackerMap(serviceTrackerMapListener);

		_serviceRegistrations.add(registerService(trackedOne, "aTarget"));

		for (Throwable throwable : throwables) {
			throw throwable;
		}
	}

	@Test
	public void testServiceTrackerMapListenerWithLazyServiceTrackerCustomizer() {
		try {
			ServiceTrackerMapFactory.openMultiValueMap(
				_bundleContext, TrackedOne.class, null,
				new PropertyServiceReferenceMapper<>("target"),
				ServiceTrackerCustomizerFactory.<TrackedOne>lazyService(
					_bundleContext),
				(serviceReference1, serviceReference2) -> 0,
				new ServiceTrackerMapListener
					<String, TrackedOne, List<TrackedOne>>() {

					@Override
					public void keyEmitted(
						ServiceTrackerMap<String, List<TrackedOne>>
							serviceTrackerMap,
						String key, TrackedOne serviceTrackedOne,
						List<TrackedOne> contentTrackedOnes) {
					}

					@Override
					public void keyRemoved(
						ServiceTrackerMap<String, List<TrackedOne>>
							serviceTrackerMap,
						String key, TrackedOne serviceTrackedOne,
						List<TrackedOne> contentTrackedOnes) {
					}

				});

			Assert.fail();
		}
		catch (IllegalArgumentException illegalArgumentException) {
			Assert.assertEquals(
				"A lazy service tracker customizer cannot be used with a " +
					"service tracker map listener",
				illegalArgumentException.getMessage());
		}
	}

	@Test
	public void testUnkeyedServiceReferencesBalanceReferenceCount() {
		BundleContextWrapper bundleContextWrapper = wrapContext();

		_serviceTrackerMap = ServiceTrackerMapFactory.openMultiValueMap(
			bundleContextWrapper, TrackedOne.class, null,
			(serviceReference, emitter) -> {
			});

		ServiceRegistration<TrackedOne> serviceRegistration1 = registerService(
			new TrackedOne());
		ServiceRegistration<TrackedOne> serviceRegistration2 = registerService(
			new TrackedOne());

		Map<ServiceReference<?>, AtomicInteger> serviceReferenceCountsMap =
			bundleContextWrapper.getServiceReferenceCountsMap();

		Collection<AtomicInteger> serviceReferenceCounts =
			serviceReferenceCountsMap.values();

		Assert.assertEquals(
			serviceReferenceCounts.toString(), 0,
			serviceReferenceCounts.size());

		serviceRegistration1.unregister();
		serviceRegistration2.unregister();

		Assert.assertEquals(
			serviceReferenceCounts.toString(), 0,
			serviceReferenceCounts.size());
	}

	@Test
	public void testValuesWithLazyServiceTrackerCustomizer() {
		List<ServiceReference<?>> serviceReferences = new ArrayList<>();

		BundleContextWrapper bundleContextWrapper = _wrapContext(
			serviceReferences);

		_serviceTrackerMap = ServiceTrackerMapFactory.openMultiValueMap(
			bundleContextWrapper, TrackedOne.class, "target",
			ServiceTrackerCustomizerFactory.<TrackedOne>lazyService(
				bundleContextWrapper));

		TrackedOne trackedOne1 = new TrackedOne();

		_serviceRegistrations.add(registerService(trackedOne1, "aTarget"));

		TrackedOne trackedOne2 = new TrackedOne();

		_serviceRegistrations.add(registerService(trackedOne2, "aTarget"));

		TrackedOne trackedOne3 = new TrackedOne();

		_serviceRegistrations.add(
			registerService(trackedOne3, "anotherTarget"));

		Set<String> keys = _serviceTrackerMap.keySet();

		Assert.assertEquals(keys.toString(), 2, keys.size());

		Assert.assertEquals(
			serviceReferences.toString(), 0, serviceReferences.size());

		Collection<List<TrackedOne>> values = _serviceTrackerMap.values();

		Assert.assertTrue(
			values.contains(Arrays.asList(trackedOne1, trackedOne2)));
		Assert.assertTrue(
			values.contains(Collections.singletonList(trackedOne3)));
		Assert.assertEquals(values.toString(), 2, values.size());

		Assert.assertEquals(
			serviceReferences.toString(), 3, serviceReferences.size());
	}

	protected ServiceTrackerMap<String, List<TrackedOne>>
		createServiceTrackerMap(BundleContext bundleContext) {

		ServiceTrackerMap<String, List<TrackedOne>> serviceTrackerMap =
			ServiceTrackerMapFactory.openMultiValueMap(
				bundleContext, TrackedOne.class, "target");

		serviceTrackerMap.keySet();

		return serviceTrackerMap;
	}

	protected ServiceTrackerMap<String, List<TrackedOne>>
		createServiceTrackerMap(
			BundleContext bundleContext,
			Comparator<ServiceReference<TrackedOne>> comparator) {

		ServiceTrackerMap<String, List<TrackedOne>> serviceTrackerMap =
			ServiceTrackerMapFactory.openMultiValueMap(
				bundleContext, TrackedOne.class, null,
				new PropertyServiceReferenceMapper<>("target"), comparator);

		serviceTrackerMap.keySet();

		return serviceTrackerMap;
	}

	protected ServiceTrackerMap<String, List<TrackedOne>>
		createServiceTrackerMap(
			ServiceTrackerMapListener<String, TrackedOne, List<TrackedOne>>
				serviceTrackerMapListener) {

		ServiceTrackerMap<String, List<TrackedOne>> serviceTrackerMap =
			ServiceTrackerMapFactory.openMultiValueMap(
				_bundleContext, TrackedOne.class, null,
				new PropertyServiceReferenceMapper<>("target"),
				serviceTrackerMapListener);

		serviceTrackerMap.keySet();

		return serviceTrackerMap;
	}

	protected ServiceRegistration<TrackedOne> registerService(
		TrackedOne trackedOne) {

		return registerService(trackedOne, "aTarget");
	}

	protected ServiceRegistration<TrackedOne> registerService(
		TrackedOne trackedOne, int ranking) {

		return registerService(trackedOne, ranking, "aTarget");
	}

	protected ServiceRegistration<TrackedOne> registerService(
		TrackedOne trackedOne, int ranking, String target) {

		Dictionary<String, Object> properties = new Hashtable<>();

		properties.put("service.ranking", ranking);
		properties.put("target", target);

		return _bundleContext.registerService(
			TrackedOne.class, trackedOne, properties);
	}

	protected ServiceRegistration<TrackedOne> registerService(
		TrackedOne trackedOne, String target) {

		Dictionary<String, Object> properties = new Hashtable<>();

		properties.put("target", target);

		return _bundleContext.registerService(
			TrackedOne.class, trackedOne, properties);
	}

	protected BundleContextWrapper wrapContext() {
		return new BundleContextWrapper(_bundleContext);
	}

	private BundleContextWrapper _wrapContext(
		List<ServiceReference<?>> serviceReferences) {

		return new BundleContextWrapper(_bundleContext) {

			@Override
			public <S> S getService(ServiceReference<S> serviceReference) {
				serviceReferences.add(serviceReference);

				return super.getService(serviceReference);
			}

		};
	}

	private static final String
		_CLASS_NAME_LAZY_KEYED_SERVICE_REFERENCE_SERVICE_TUPLE =
			"com.liferay.osgi.service.tracker.collections.internal.map." +
				"LazyKeyedServiceReferenceServiceTuple";

	private BundleContext _bundleContext;
	private final List<ServiceRegistration<?>> _serviceRegistrations =
		new ArrayList<>();
	private ServiceTrackerMap<String, List<TrackedOne>> _serviceTrackerMap;

	private class TestLazyServiceTrackerCustomizer
		implements LazyServiceTrackerCustomizer<TrackedOne, TrackedTwo> {

		@Override
		public TrackedTwo addingService(
			ServiceReference<TrackedOne> serviceReference) {

			_methodNames.add("addingService");

			return new TrackedTwo(_bundleContext.getService(serviceReference));
		}

		@Override
		public void modifiedService(
			ServiceReference<TrackedOne> serviceReference,
			TrackedTwo trackedTwo) {

			_methodNames.add("modifiedService");
		}

		@Override
		public void removedService(
			ServiceReference<TrackedOne> serviceReference,
			TrackedTwo trackedTwo) {

			_methodNames.add("removedService");

			_bundleContext.ungetService(serviceReference);
		}

		private TestLazyServiceTrackerCustomizer(List<String> methodNames) {
			_methodNames = methodNames;
		}

		private final List<String> _methodNames;

	}

}