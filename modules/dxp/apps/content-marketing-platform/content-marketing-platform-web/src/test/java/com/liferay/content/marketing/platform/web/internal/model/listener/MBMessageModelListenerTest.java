/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.content.marketing.platform.web.internal.model.listener;

import com.liferay.message.boards.model.MBMessage;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.service.ObjectDefinitionLocalService;
import com.liferay.object.service.ObjectEntryLocalService;
import com.liferay.portal.kernel.messaging.MessageBus;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class MBMessageModelListenerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testOnAfterCreate() {
		MBMessageModelListener mbMessageModelListener =
			new MBMessageModelListener();

		AtomicInteger atomicInteger = new AtomicInteger();

		ReflectionTestUtil.setFieldValue(
			mbMessageModelListener, "_messageBus",
			ProxyUtil.newProxyInstance(
				MessageBus.class.getClassLoader(),
				new Class<?>[] {MessageBus.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("sendMessage")) {
						atomicInteger.incrementAndGet();

						return null;
					}

					throw new UnsupportedOperationException(name);
				}));

		ObjectDefinition objectDefinition =
			(ObjectDefinition)ProxyUtil.newProxyInstance(
				ObjectDefinition.class.getClassLoader(),
				new Class<?>[] {ObjectDefinition.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("getExternalReferenceCode")) {
						return "L_CMP_PROJECT";
					}

					throw new UnsupportedOperationException(name);
				});

		ReflectionTestUtil.setFieldValue(
			mbMessageModelListener, "_objectDefinitionLocalService",
			ProxyUtil.newProxyInstance(
				ObjectDefinitionLocalService.class.getClassLoader(),
				new Class<?>[] {ObjectDefinitionLocalService.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("fetchObjectDefinitionByClassName")) {
						return objectDefinition;
					}

					throw new UnsupportedOperationException(name);
				}));

		ReflectionTestUtil.setFieldValue(
			mbMessageModelListener, "_objectEntryLocalService",
			ProxyUtil.newProxyInstance(
				ObjectEntryLocalService.class.getClassLoader(),
				new Class<?>[] {ObjectEntryLocalService.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("fetchObjectEntry")) {
						return ProxyUtil.newProxyInstance(
							ObjectEntry.class.getClassLoader(),
							new Class<?>[] {ObjectEntry.class},
							(objectEntryProxy, objectEntryMethod,
							 objectEntryArgs) -> null);
					}

					throw new UnsupportedOperationException(name);
				}));

		mbMessageModelListener.onAfterCreate(_getMBMessage(true));

		Assert.assertEquals(0, atomicInteger.get());

		mbMessageModelListener.onAfterCreate(_getMBMessage(false));

		Assert.assertEquals(1, atomicInteger.get());
	}

	private MBMessage _getMBMessage(boolean root) {
		return (MBMessage)ProxyUtil.newProxyInstance(
			MBMessage.class.getClassLoader(), new Class<?>[] {MBMessage.class},
			(proxy, method, args) -> {
				String name = method.getName();

				if (name.equals("getClassName")) {
					return ObjectEntry.class.getName();
				}

				if (name.equals("getClassPK") || name.equals("getCompanyId")) {
					return RandomTestUtil.randomLong();
				}

				if (name.equals("isRoot")) {
					return root;
				}

				throw new UnsupportedOperationException(name);
			});
	}

}