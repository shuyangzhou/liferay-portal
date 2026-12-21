/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.extender.internal.bean;

import com.liferay.portal.kernel.util.LinkedHashMapBuilder;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.spring.extender.service.ServiceReference;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.BundleContext;

import org.springframework.context.ApplicationContext;
import org.springframework.context.event.ContextClosedEvent;

/**
 * @author Shuyang Zhou
 */
public class ServiceReferenceAnnotationBeanPostProcessorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testOnApplicationEvent() {
		Runnable runnable = () -> {
		};
		org.osgi.framework.ServiceReference<?> serviceReference =
			_createServiceReference(0);

		List<org.osgi.framework.ServiceReference<?>> ungotServiceReferences =
			new ArrayList<>();

		ServiceReferenceAnnotationBeanPostProcessor
			serviceReferenceAnnotationBeanPostProcessor =
				new ServiceReferenceAnnotationBeanPostProcessor(
					(BundleContext)ProxyUtil.newProxyInstance(
						BundleContext.class.getClassLoader(),
						new Class<?>[] {BundleContext.class},
						(proxy, method, args) -> {
							if (Objects.equals(
									method.getName(), "getService")) {

								return runnable;
							}

							if (Objects.equals(
									method.getName(), "getServiceReference")) {

								return serviceReference;
							}

							if (Objects.equals(
									method.getName(), "ungetService")) {

								ungotServiceReferences.add(
									(org.osgi.framework.ServiceReference<?>)
										args[0]);

								return true;
							}

							throw new UnsupportedOperationException(
								method.toString());
						}));

		TwoRunnablesBean twoRunnablesBean = new TwoRunnablesBean();

		serviceReferenceAnnotationBeanPostProcessor.
			postProcessBeforeInitialization(
				twoRunnablesBean, TwoRunnablesBean.class.getName());

		Assert.assertSame(runnable, twoRunnablesBean.runnable1);
		Assert.assertSame(runnable, twoRunnablesBean.runnable2);

		serviceReferenceAnnotationBeanPostProcessor.onApplicationEvent(
			new ContextClosedEvent(
				(ApplicationContext)ProxyUtil.newProxyInstance(
					ApplicationContext.class.getClassLoader(),
					new Class<?>[] {ApplicationContext.class},
					(proxy, method, args) -> {
						throw new UnsupportedOperationException(
							method.toString());
					})));

		Assert.assertEquals(
			Arrays.asList(serviceReference, serviceReference),
			ungotServiceReferences);
	}

	@Test
	public void testPostProcessBeforeInitialization() {
		Runnable runnable = () -> {
		};

		Map<org.osgi.framework.ServiceReference<?>, Runnable> runnables =
			LinkedHashMapBuilder.
				<org.osgi.framework.ServiceReference<?>, Runnable>put(
					_createServiceReference(1),
					() -> {
					}
				).put(
					_createServiceReference(2), runnable
				).put(
					_createServiceReference(0),
					() -> {
					}
				).build();

		ServiceReferenceAnnotationBeanPostProcessor
			serviceReferenceAnnotationBeanPostProcessor =
				new ServiceReferenceAnnotationBeanPostProcessor(
					(BundleContext)ProxyUtil.newProxyInstance(
						BundleContext.class.getClassLoader(),
						new Class<?>[] {BundleContext.class},
						(proxy, method, args) -> {
							if (Objects.equals(
									method.getName(), "getService")) {

								return runnables.get(args[0]);
							}

							if (Objects.equals(
									method.getName(), "getServiceReferences") &&
								Objects.equals(
									args[0], Runnable.class.getName()) &&
								Objects.equals(args[1], "(name=test)")) {

								Set<org.osgi.framework.ServiceReference<?>>
									serviceReferences = runnables.keySet();

								return serviceReferences.toArray(
									new org.osgi.framework.ServiceReference[0]);
							}

							throw new UnsupportedOperationException(
								method.toString());
						}));

		FilteredRunnableBean filteredRunnableBean = new FilteredRunnableBean();

		serviceReferenceAnnotationBeanPostProcessor.
			postProcessBeforeInitialization(
				filteredRunnableBean, FilteredRunnableBean.class.getName());

		Assert.assertSame(runnable, filteredRunnableBean.runnable);
	}

	private org.osgi.framework.ServiceReference<?> _createServiceReference(
		int ranking) {

		return (org.osgi.framework.ServiceReference<?>)
			ProxyUtil.newProxyInstance(
				org.osgi.framework.ServiceReference.class.getClassLoader(),
				new Class<?>[] {org.osgi.framework.ServiceReference.class},
				(proxy, method, args) -> {
					if (Objects.equals(method.getName(), "compareTo")) {
						org.osgi.framework.ServiceReference<?>
							serviceReference =
								(org.osgi.framework.ServiceReference<?>)args[0];

						return Integer.compare(
							ranking,
							(Integer)serviceReference.getProperty(
								"service.ranking"));
					}

					if (Objects.equals(method.getName(), "equals")) {
						return proxy == args[0];
					}

					if (Objects.equals(method.getName(), "hashCode")) {
						return System.identityHashCode(proxy);
					}

					if (Objects.equals(method.getName(), "getProperty") &&
						Objects.equals(args[0], "service.ranking")) {

						return ranking;
					}

					if (Objects.equals(method.getName(), "toString")) {
						return "serviceReference";
					}

					throw new UnsupportedOperationException(method.toString());
				});
	}

	private static class FilteredRunnableBean {

		@ServiceReference(filterString = "(name=test)", type = Runnable.class)
		protected Runnable runnable;

	}

	private static class TwoRunnablesBean {

		@ServiceReference(type = Runnable.class)
		protected Runnable runnable1;

		@ServiceReference(type = Runnable.class)
		protected Runnable runnable2;

	}

}