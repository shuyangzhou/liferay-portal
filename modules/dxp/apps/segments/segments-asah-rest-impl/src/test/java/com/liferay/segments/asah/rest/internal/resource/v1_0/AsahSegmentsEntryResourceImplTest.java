/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.segments.asah.rest.internal.resource.v1_0;

import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.segments.asah.connector.cache.AsahSegmentsEntryCache;
import com.liferay.segments.asah.rest.dto.v1_0.AsahSegmentsEntry;
import com.liferay.segments.asah.rest.dto.v1_0.Membership;
import com.liferay.segments.model.SegmentsEntry;
import com.liferay.segments.service.SegmentsEntryLocalService;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.RuntimeDelegate;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class AsahSegmentsEntryResourceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		RuntimeDelegate runtimeDelegate = Mockito.mock(RuntimeDelegate.class);

		Mockito.when(
			runtimeDelegate.createResponseBuilder()
		).thenReturn(
			Mockito.mock(Response.ResponseBuilder.class, Mockito.RETURNS_SELF)
		);

		RuntimeDelegate.setInstance(runtimeDelegate);
	}

	@After
	public void tearDown() {
		RuntimeDelegate.setInstance(null);
	}

	@Test
	public void testPostAsahSegmentsEntryWithAnonymousMembership()
		throws Exception {

		AsahSegmentsEntryResourceImpl asahSegmentsEntryResourceImpl =
			new AsahSegmentsEntryResourceImpl();

		asahSegmentsEntryResourceImpl.setContextCompany(
			_createProxy(
				Company.class,
				HashMapBuilder.<String, Object>put(
					"getCompanyId", RandomTestUtil.randomLong()
				).put(
					"getGroupId", RandomTestUtil.randomLong()
				).build()));
		asahSegmentsEntryResourceImpl.setContextUser(
			_createProxy(
				User.class,
				Collections.singletonMap(
					"getUserId", RandomTestUtil.randomLong())));

		Map<String, long[]> segmentsEntryIdsMap = new HashMap<>();

		ReflectionTestUtil.setFieldValue(
			asahSegmentsEntryResourceImpl, "_asahSegmentsEntryCache",
			new AsahSegmentsEntryCache() {

				@Override
				public long[] getSegmentsEntryIds(String userId) {
					return segmentsEntryIdsMap.get(userId);
				}

				@Override
				public void putSegmentsEntryIds(
					String userId, long[] segmentsEntryIds) {

					segmentsEntryIdsMap.put(userId, segmentsEntryIds);
				}

			});

		ReflectionTestUtil.setFieldValue(
			asahSegmentsEntryResourceImpl, "_portal",
			_createProxy(
				Portal.class,
				Collections.singletonMap(
					"getSiteDefaultLocale", LocaleUtil.US)));
		ReflectionTestUtil.setFieldValue(
			asahSegmentsEntryResourceImpl, "_roleLocalService",
			_createProxy(
				RoleLocalService.class,
				Collections.singletonMap("hasUserRole", true)));

		SegmentsEntry segmentsEntry = _createProxy(
			SegmentsEntry.class,
			HashMapBuilder.<String, Object>put(
				"getSegmentsEntryId", 4L
			).put(
				"getSegmentsEntryKey", "5"
			).put(
				"getType", 0
			).build());

		ReflectionTestUtil.setFieldValue(
			asahSegmentsEntryResourceImpl, "_segmentsEntryLocalService",
			_createProxy(
				SegmentsEntryLocalService.class,
				HashMapBuilder.<String, Object>put(
					"fetchSegmentsEntry", segmentsEntry
				).put(
					"updateSegmentsEntry", segmentsEntry
				).build()));

		AsahSegmentsEntry asahSegmentsEntry = new AsahSegmentsEntry();

		asahSegmentsEntry.setId("5");
		asahSegmentsEntry.setName(RandomTestUtil.randomString());

		Membership membership = new Membership();

		membership.setIndividualPK("individual");
		membership.setRemoved(false);

		asahSegmentsEntry.setMemberships(new Membership[] {membership});

		asahSegmentsEntryResourceImpl.postAsahSegmentsEntry(asahSegmentsEntry);

		Assert.assertArrayEquals(
			new long[] {4}, segmentsEntryIdsMap.get("individual"));
	}

	private <T> T _createProxy(Class<T> clazz, Map<String, Object> map) {
		return clazz.cast(
			ProxyUtil.newProxyInstance(
				AsahSegmentsEntryResourceImplTest.class.getClassLoader(),
				new Class<?>[] {clazz},
				(proxy, method, args) -> map.get(method.getName())));
	}

}