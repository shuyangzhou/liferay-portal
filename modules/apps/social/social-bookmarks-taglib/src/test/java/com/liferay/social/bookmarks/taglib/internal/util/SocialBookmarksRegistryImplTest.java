/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.social.bookmarks.taglib.internal.util;

import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.social.bookmarks.SocialBookmark;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Shuyang Zhou
 */
public class SocialBookmarksRegistryImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		_socialBookmarksRegistryImpl.activate(_bundleContext);
	}

	@After
	public void tearDown() {
		_socialBookmarksRegistryImpl.deactivate();

		for (ServiceRegistration<SocialBookmark> serviceRegistration :
				_serviceRegistrations) {

			serviceRegistration.unregister();
		}
	}

	@Test
	public void testGetSocialBookmarksTypes() {
		_registerSocialBookmark(1, "type1");
		_registerSocialBookmark(2, "type1");
		_registerSocialBookmark(3, "type2");

		Assert.assertEquals(
			Arrays.asList("type2", "type1"),
			_socialBookmarksRegistryImpl.getSocialBookmarksTypes());
	}

	private void _registerSocialBookmark(int priority, String type) {
		_serviceRegistrations.add(
			_bundleContext.registerService(
				SocialBookmark.class,
				new SocialBookmark() {

					@Override
					public String getName(Locale locale) {
						return type;
					}

					@Override
					public String getPostURL(String title, String url) {
						return url;
					}

					@Override
					public void render(
						String target, String title, String url,
						HttpServletRequest httpServletRequest,
						HttpServletResponse httpServletResponse) {
					}

				},
				HashMapDictionaryBuilder.<String, Object>put(
					"social.bookmarks.priority", priority
				).put(
					"social.bookmarks.type", type
				).build()));
	}

	private final BundleContext _bundleContext =
		SystemBundleUtil.getBundleContext();
	private final List<ServiceRegistration<SocialBookmark>>
		_serviceRegistrations = new ArrayList<>();
	private final SocialBookmarksRegistryImpl _socialBookmarksRegistryImpl =
		new SocialBookmarksRegistryImpl();

}