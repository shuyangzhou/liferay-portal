/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.osgi.web.http.servlet.internal.servlet;

import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.osgi.web.http.servlet.internal.context.LiferayContextController;
import com.liferay.portal.osgi.web.http.servlet.internal.context.ServletContextHelperDataContext;
import com.liferay.portal.osgi.web.http.servlet.internal.registration.EventListenerRegistration;
import com.liferay.portal.osgi.web.http.servlet.internal.registration.EventListeners;
import com.liferay.portal.osgi.web.http.servlet.internal.registration.ServiceHolder;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.wiring.BundleWiring;
import org.osgi.service.http.runtime.dto.ListenerDTO;
import org.osgi.service.http.whiteboard.HttpWhiteboardConstants;

/**
 * @author Shuyang Zhou
 */
public class HttpSessionTrackerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testClearHttpSessionWrappers() {
		LiferayContextController liferayContextController =
			new LiferayContextController(
				_newProxyInstance(
					BundleContext.class,
					(methodName, args) -> {
						if (methodName.equals("createFilter")) {
							return FrameworkUtil.createFilter((String)args[0]);
						}

						return null;
					}),
				_newProxyInstance(
					ServiceReference.class,
					(methodName, args) -> {
						if (methodName.equals("getProperty")) {
							return 1L;
						}

						return new String[0];
					}),
				new ServletContextHelperDataContext(
					HttpWhiteboardConstants.
						HTTP_WHITEBOARD_DEFAULT_CONTEXT_NAME,
					null, null),
				null,
				HttpWhiteboardConstants.HTTP_WHITEBOARD_DEFAULT_CONTEXT_NAME,
				"/", false);

		EventListeners eventListeners =
			liferayContextController.getEventListeners();

		List<String> removedAttributeNames = new ArrayList<>();

		eventListeners.put(
			HttpSessionAttributeListener.class,
			new EventListenerRegistration(
				Collections.singletonList(HttpSessionAttributeListener.class),
				liferayContextController, new ListenerDTO(),
				new ServiceHolder<>(
					_newProxyInstance(
						Bundle.class,
						(methodName, args) -> _newProxyInstance(
							BundleWiring.class,
							(bundleWiringMethodName, bundleWiringArgs) ->
								HttpSessionTrackerTest.class.getClassLoader())),
					new HttpSessionAttributeListener() {

						@Override
						public void attributeRemoved(
							HttpSessionBindingEvent httpSessionBindingEvent) {

							removedAttributeNames.add(
								httpSessionBindingEvent.getName());
						}

					},
					0, 0),
				null));

		String attributeName = RandomTestUtil.randomString();
		String sessionId = RandomTestUtil.randomString();

		HttpSessionWrapper.createHttpSessionWrapper(
			_newProxyInstance(
				HttpSession.class,
				(methodName, args) -> {
					if (methodName.equals("getAttributeNames")) {
						return Collections.enumeration(
							Collections.singletonList(
								"equinox.http." +
									HttpWhiteboardConstants.
										HTTP_WHITEBOARD_DEFAULT_CONTEXT_NAME +
											attributeName));
					}

					return sessionId;
				}),
			liferayContextController, null);

		HttpSessionTracker.clearHttpSessionWrappers(sessionId);

		Assert.assertEquals(
			Collections.singletonList(attributeName), removedAttributeNames);
	}

	@SuppressWarnings("unchecked")
	private <T> T _newProxyInstance(
		Class<?> clazz, ProxyInvocationHandler proxyInvocationHandler) {

		return (T)ProxyUtil.newProxyInstance(
			HttpSessionTrackerTest.class.getClassLoader(),
			new Class<?>[] {clazz},
			(proxy, method, args) -> {
				Object value = proxyInvocationHandler.invoke(
					method.getName(), args);

				if ((value == null) &&
					(method.getReturnType() == boolean.class)) {

					return false;
				}

				return value;
			});
	}

	private interface ProxyInvocationHandler {

		public Object invoke(String methodName, Object[] args) throws Exception;

	}

}