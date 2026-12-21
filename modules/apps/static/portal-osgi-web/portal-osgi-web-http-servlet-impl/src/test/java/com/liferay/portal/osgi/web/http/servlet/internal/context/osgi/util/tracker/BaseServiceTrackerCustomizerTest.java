/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.osgi.web.http.servlet.internal.context.osgi.util.tracker;

import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.osgi.web.http.servlet.internal.HttpServletEndpointController;
import com.liferay.portal.osgi.web.http.servlet.internal.context.LiferayContextController;
import com.liferay.portal.osgi.web.http.servlet.internal.context.ServletContextHelperDataContext;
import com.liferay.portal.osgi.web.http.servlet.internal.registration.EventListenerRegistration;
import com.liferay.portal.osgi.web.http.servlet.internal.registration.FilterRegistration;
import com.liferay.portal.osgi.web.http.servlet.internal.registration.ServletRegistration;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.Servlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServlet;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceObjects;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;
import org.osgi.framework.wiring.BundleWiring;
import org.osgi.service.http.context.ServletContextHelper;
import org.osgi.service.http.whiteboard.HttpWhiteboardConstants;

/**
 * @author Shuyang Zhou
 */
public class BaseServiceTrackerCustomizerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		BundleWiring bundleWiring = _newProxyInstance(
			BundleWiring.class,
			(methodName, args) -> {
				if (methodName.equals("getClassLoader")) {
					return _classLoader;
				}

				return null;
			});

		_bundle = _newProxyInstance(
			Bundle.class,
			(methodName, args) -> {
				if (methodName.equals("adapt")) {
					return bundleWiring;
				}

				if (methodName.equals("getBundleContext")) {
					return _bundleContext;
				}

				return null;
			});

		_bundleContext = _newProxyInstance(
			BundleContext.class,
			(methodName, args) -> {
				if (methodName.equals("createFilter")) {
					return FrameworkUtil.createFilter((String)args[0]);
				}

				if (methodName.equals("getService")) {
					_servletContextHelperGetCount++;

					return new ServletContextHelper() {
					};
				}

				if (methodName.equals("getServiceObjects")) {
					return _getServiceObjects((ServiceReference<?>)args[0]);
				}

				if (methodName.equals("registerService")) {
					return _newProxyInstance(
						ServiceRegistration.class,
						(registrationMethodName, registrationArgs) -> null);
				}

				if (methodName.equals("ungetService")) {
					_servletContextHelperUngetCount++;

					return true;
				}

				return null;
			});

		_httpServletEndpointController = new HttpServletEndpointController(
			Collections.emptyMap(), _bundleContext,
			_newProxyInstance(
				ServletContext.class, (methodName, args) -> null));

		_liferayContextController = new LiferayContextController(
			_bundleContext,
			_getServiceReference(
				null, Collections.singletonMap(Constants.SERVICE_ID, 1L)),
			_servletContextHelperDataContext, _httpServletEndpointController,
			HttpWhiteboardConstants.HTTP_WHITEBOARD_DEFAULT_CONTEXT_NAME, "/",
			false);
	}

	@Test
	public void testAddingServiceWithFailingContextInitialized() {
		RuntimeException runtimeException = new RuntimeException(
			RandomTestUtil.randomString());

		ServletContextListener servletContextListener =
			new ServletContextListener() {

				@Override
				public void contextInitialized(
					ServletContextEvent servletContextEvent) {

					throw runtimeException;
				}

			};

		EventListenerServiceTrackerCustomizer<ServletContextListener>
			eventListenerServiceTrackerCustomizer =
				new EventListenerServiceTrackerCustomizer<>(
					_bundleContext, _httpServletEndpointController,
					_liferayContextController, _servletContextHelperDataContext,
					1);

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				EventListenerServiceTrackerCustomizer.class.getName(),
				LoggerTestUtil.ERROR)) {

			AtomicReference<EventListenerRegistration>
				eventListenerRegistrationAtomicReference =
					eventListenerServiceTrackerCustomizer.addingService(
						_getServiceReference(
							servletContextListener,
							HashMapBuilder.<String, Object>put(
								Constants.OBJECTCLASS,
								new String[] {
									ServletContextListener.class.getName()
								}
							).put(
								Constants.SERVICE_ID, 2L
							).put(
								HttpWhiteboardConstants.
									HTTP_WHITEBOARD_LISTENER,
								"true"
							).build()));

			Assert.assertNull(eventListenerRegistrationAtomicReference.get());

			_assertLogEntries(runtimeException, logCapture);
		}

		_assertReleased();
	}

	@Test
	public void testAddingServiceWithFailingFilterInit() {
		ServletException servletException = new ServletException(
			RandomTestUtil.randomString());

		Filter filter = new Filter() {

			@Override
			public void doFilter(
				ServletRequest servletRequest, ServletResponse servletResponse,
				FilterChain filterChain) {
			}

			@Override
			public void init(FilterConfig filterConfig)
				throws ServletException {

				if (_failInit) {
					throw servletException;
				}
			}

		};

		FilterServiceTrackerCustomizer filterServiceTrackerCustomizer =
			new FilterServiceTrackerCustomizer(
				_bundleContext, _httpServletEndpointController,
				_liferayContextController, _servletContextHelperDataContext, 1);
		ServiceReference<Filter> serviceReference = _getServiceReference(
			filter,
			HashMapBuilder.<String, Object>put(
				Constants.SERVICE_ID, 2L
			).put(
				HttpWhiteboardConstants.HTTP_WHITEBOARD_FILTER_PATTERN, "/*"
			).build());

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				FilterServiceTrackerCustomizer.class.getName(),
				LoggerTestUtil.ERROR)) {

			AtomicReference<FilterRegistration>
				filterRegistrationAtomicReference =
					filterServiceTrackerCustomizer.addingService(
						serviceReference);

			Assert.assertNull(filterRegistrationAtomicReference.get());

			_assertLogEntries(servletException, logCapture);
		}

		_assertReleased();

		_failInit = false;

		AtomicReference<FilterRegistration> filterRegistrationAtomicReference =
			filterServiceTrackerCustomizer.addingService(serviceReference);

		FilterRegistration filterRegistration =
			filterRegistrationAtomicReference.get();

		Assert.assertSame(filter, filterRegistration.getService());
	}

	@Test
	public void testAddingServiceWithFailingServletInit() {
		ServletException servletException = new ServletException(
			RandomTestUtil.randomString());

		HttpServlet httpServlet = new HttpServlet() {

			@Override
			public void init(ServletConfig servletConfig)
				throws ServletException {

				if (_failInit) {
					throw servletException;
				}

				super.init(servletConfig);
			}

		};

		ServiceReference<Servlet> serviceReference = _getServiceReference(
			httpServlet,
			HashMapBuilder.<String, Object>put(
				Constants.SERVICE_ID, 2L
			).put(
				HttpWhiteboardConstants.HTTP_WHITEBOARD_SERVLET_PATTERN, "/test"
			).build());

		ServletServiceTrackerCustomizer servletServiceTrackerCustomizer =
			new ServletServiceTrackerCustomizer(
				_bundleContext, _httpServletEndpointController,
				_liferayContextController, _servletContextHelperDataContext, 1);

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				ServletServiceTrackerCustomizer.class.getName(),
				LoggerTestUtil.ERROR)) {

			AtomicReference<ServletRegistration>
				servletRegistrationAtomicReference =
					servletServiceTrackerCustomizer.addingService(
						serviceReference);

			Assert.assertNull(servletRegistrationAtomicReference.get());

			_assertLogEntries(servletException, logCapture);
		}

		_assertReleased();

		_failInit = false;

		AtomicReference<ServletRegistration>
			servletRegistrationAtomicReference =
				servletServiceTrackerCustomizer.addingService(serviceReference);

		ServletRegistration servletRegistration =
			servletRegistrationAtomicReference.get();

		Assert.assertSame(httpServlet, servletRegistration.getService());
	}

	private void _assertLogEntries(Exception exception, LogCapture logCapture) {
		List<LogEntry> logEntries = logCapture.getLogEntries();

		LogEntry logEntry = logEntries.get(0);

		Assert.assertEquals(exception.getMessage(), logEntry.getMessage());
		Assert.assertEquals(LoggerTestUtil.ERROR, logEntry.getPriority());
		Assert.assertSame(exception, logEntry.getThrowable());

		Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
	}

	private void _assertReleased() {
		Assert.assertEquals(1, _serviceObjectsUngetCount);
		Assert.assertEquals(
			_servletContextHelperGetCount, _servletContextHelperUngetCount);

		Set<Object> registeredObjects =
			_httpServletEndpointController.getRegisteredObjects();

		Assert.assertEquals(
			registeredObjects.toString(), 0, registeredObjects.size());
	}

	private <T> ServiceObjects<T> _getServiceObjects(
		ServiceReference<?> serviceReference) {

		return _newProxyInstance(
			ServiceObjects.class,
			(methodName, args) -> {
				if (methodName.equals("getService")) {
					return _services.get(serviceReference);
				}

				if (methodName.equals("getServiceReference")) {
					return serviceReference;
				}

				if (methodName.equals("ungetService")) {
					_serviceObjectsUngetCount++;
				}

				return null;
			});
	}

	private <T> ServiceReference<T> _getServiceReference(
		Object service, Map<String, Object> serviceProperties) {

		ServiceReference<T> serviceReference = _newProxyInstance(
			ServiceReference.class,
			(methodName, args) -> {
				if (methodName.equals("getBundle")) {
					return _bundle;
				}

				if (methodName.equals("getProperty")) {
					return serviceProperties.get(args[0]);
				}

				if (methodName.equals("getPropertyKeys")) {
					Set<String> keys = serviceProperties.keySet();

					return keys.toArray(new String[0]);
				}

				return null;
			});

		_services.put(serviceReference, service);

		return serviceReference;
	}

	@SuppressWarnings("unchecked")
	private <T> T _newProxyInstance(
		Class<?> clazz, ProxyInvocationHandler proxyInvocationHandler) {

		return (T)ProxyUtil.newProxyInstance(
			_classLoader, new Class<?>[] {clazz},
			(proxy, method, args) -> {
				String methodName = method.getName();

				if (methodName.equals("equals")) {
					return proxy == args[0];
				}

				if (methodName.equals("hashCode")) {
					return System.identityHashCode(proxy);
				}

				Object value = proxyInvocationHandler.invoke(methodName, args);

				if ((value == null) &&
					(method.getReturnType() == boolean.class)) {

					return false;
				}

				return value;
			});
	}

	private static final ClassLoader _classLoader =
		BaseServiceTrackerCustomizerTest.class.getClassLoader();
	private static final ServletContextHelperDataContext
		_servletContextHelperDataContext = new ServletContextHelperDataContext(
			HttpWhiteboardConstants.HTTP_WHITEBOARD_DEFAULT_CONTEXT_NAME, null,
			null);

	private Bundle _bundle;
	private BundleContext _bundleContext;
	private boolean _failInit = true;
	private HttpServletEndpointController _httpServletEndpointController;
	private LiferayContextController _liferayContextController;
	private int _serviceObjectsUngetCount;
	private final Map<ServiceReference<?>, Object> _services =
		new IdentityHashMap<>();
	private int _servletContextHelperGetCount;
	private int _servletContextHelperUngetCount;

	private interface ProxyInvocationHandler {

		public Object invoke(String methodName, Object[] args) throws Exception;

	}

}