/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.akismet.internal.service;

import com.liferay.akismet.client.AkismetClient;
import com.liferay.akismet.internal.configuration.AkismetServiceConfiguration;
import com.liferay.akismet.service.AkismetEntryLocalService;
import com.liferay.message.boards.model.MBMessage;
import com.liferay.message.boards.service.MBMessageLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.PropsUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class AkismetMBMessageLocalServiceWrapperTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		PropsUtil.set("feature.flag.LPD-40706", "true");
	}

	@After
	public void tearDown() {
		PropsUtil.set("feature.flag.LPD-40706", "false");
	}

	@Test
	public void testAddMessageWithExternalReferenceCode() throws Exception {
		AkismetMBMessageLocalServiceWrapper
			akismetMBMessageLocalServiceWrapper =
				new AkismetMBMessageLocalServiceWrapper();

		ReflectionTestUtil.setFieldValue(
			akismetMBMessageLocalServiceWrapper, "_akismetClient",
			ProxyUtil.newProxyInstance(
				AkismetClient.class.getClassLoader(),
				new Class<?>[] {AkismetClient.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("hasRequiredInfo") ||
						name.equals("isSpam")) {

						return true;
					}

					throw new UnsupportedOperationException(name);
				}));

		ReflectionTestUtil.setFieldValue(
			akismetMBMessageLocalServiceWrapper, "_akismetEntryLocalService",
			ProxyUtil.newProxyInstance(
				AkismetEntryLocalService.class.getClassLoader(),
				new Class<?>[] {AkismetEntryLocalService.class},
				(proxy, method, args) -> null));

		ReflectionTestUtil.setFieldValue(
			akismetMBMessageLocalServiceWrapper, "_akismetServiceConfiguration",
			ProxyUtil.newProxyInstance(
				AkismetServiceConfiguration.class.getClassLoader(),
				new Class<?>[] {AkismetServiceConfiguration.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("akismetCheckThreshold")) {
						return 0;
					}

					if (name.equals("messageBoardsEnabled")) {
						return true;
					}

					throw new UnsupportedOperationException(name);
				}));

		MBMessage mbMessage = (MBMessage)ProxyUtil.newProxyInstance(
			MBMessage.class.getClassLoader(), new Class<?>[] {MBMessage.class},
			(proxy, method, args) -> {
				String name = method.getName();

				if (name.equals("getBody") || name.equals("getSubject")) {
					return name;
				}

				if (name.equals("getCompanyId") || name.equals("getGroupId") ||
					name.equals("getMessageId") || name.equals("getUserId")) {

					return 1L;
				}

				throw new UnsupportedOperationException(name);
			});

		AtomicReference<Object> statusAtomicReference = new AtomicReference<>();

		MBMessageLocalService mbMessageLocalService =
			(MBMessageLocalService)ProxyUtil.newProxyInstance(
				MBMessageLocalService.class.getClassLoader(),
				new Class<?>[] {MBMessageLocalService.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("updateStatus")) {
						statusAtomicReference.set(args[2]);
					}

					if (name.equals("addMessage") ||
						name.equals("getMBMessage") ||
						name.equals("updateMessage") ||
						name.equals("updateStatus")) {

						return mbMessage;
					}

					throw new UnsupportedOperationException(name);
				});

		ReflectionTestUtil.setFieldValue(
			akismetMBMessageLocalServiceWrapper, "_mbMessageLocalService",
			mbMessageLocalService);

		akismetMBMessageLocalServiceWrapper.setWrappedService(
			mbMessageLocalService);

		ServiceContext serviceContext = new ServiceContext();

		serviceContext.setAttribute(
			"contentURL", RandomTestUtil.randomString());
		serviceContext.setHeaders(Collections.emptyMap());

		akismetMBMessageLocalServiceWrapper.addMessage(
			null, RandomTestUtil.randomLong(), null,
			RandomTestUtil.randomLong(), RandomTestUtil.randomLong(),
			RandomTestUtil.randomLong(), RandomTestUtil.randomLong(),
			RandomTestUtil.randomString(), RandomTestUtil.randomString(),
			RandomTestUtil.randomString(), Collections.emptyList(), false, 0,
			false, serviceContext);

		Assert.assertEquals(
			WorkflowConstants.STATUS_DENIED, statusAtomicReference.get());
	}

}