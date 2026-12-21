/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.osgi.web.http.servlet.internal.registration;

import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.ServletRequestListener;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.Bundle;
import org.osgi.framework.wiring.BundleWiring;
import org.osgi.service.http.runtime.dto.ListenerDTO;

/**
 * @author Shuyang Zhou
 */
public class EventListenersTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetWhileRemoving() {
		EventListeners eventListeners = new EventListeners();

		EventListenerRegistration eventListenerRegistration1 =
			_createEventListenerRegistration();

		eventListeners.put(
			ServletRequestListener.class, eventListenerRegistration1);

		EventListenerRegistration eventListenerRegistration2 =
			_createEventListenerRegistration();

		eventListeners.put(
			ServletRequestListener.class, eventListenerRegistration2);

		List<ServletRequestListener> servletRequestListeners =
			eventListeners.get(ServletRequestListener.class);

		Iterator<ServletRequestListener> iterator =
			servletRequestListeners.iterator();

		Assert.assertSame(
			eventListenerRegistration1.getService(), iterator.next());

		eventListeners.remove(
			ServletRequestListener.class, eventListenerRegistration1);

		Assert.assertTrue(iterator.hasNext());
		Assert.assertSame(
			eventListenerRegistration2.getService(), iterator.next());
		Assert.assertFalse(iterator.hasNext());
	}

	private EventListenerRegistration _createEventListenerRegistration() {
		return new EventListenerRegistration(
			Collections.singletonList(ServletRequestListener.class), null,
			new ListenerDTO(),
			new ServiceHolder<>(
				_bundle,
				new ServletRequestListener() {
				},
				0, 0),
			null);
	}

	private static final Bundle _bundle;

	static {
		ClassLoader classLoader = EventListenersTest.class.getClassLoader();

		BundleWiring bundleWiring = (BundleWiring)ProxyUtil.newProxyInstance(
			classLoader, new Class<?>[] {BundleWiring.class},
			(proxy, method, args) -> classLoader);

		_bundle = (Bundle)ProxyUtil.newProxyInstance(
			classLoader, new Class<?>[] {Bundle.class},
			(proxy, method, args) -> bundleWiring);
	}

}