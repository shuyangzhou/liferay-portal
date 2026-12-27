/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.wiki.internal.importer;

import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.portletfilerepository.PortletFileRepository;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.service.CompanyLocalServiceWrapper;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyFactory;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.model.impl.CompanyImpl;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.wiki.model.WikiNode;
import com.liferay.wiki.model.WikiPage;
import com.liferay.wiki.model.impl.WikiNodeImpl;
import com.liferay.wiki.model.impl.WikiPageImpl;
import com.liferay.wiki.service.WikiPageLocalServiceWrapper;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class MediaWikiImporterTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testTranslateMediaLinks() {
		_testTranslateMediaLinks(
			"[[Media:missing.png|C:\\temp for $5]]",
			"[[Media:missing.png|C:\\temp for $5]]");
		_testTranslateMediaLinks(
			"[[http://localhost:8080/image.png|C:\\temp for $5]]",
			"[[Media:image.png|C:\\temp for $5]]");
	}

	private MediaWikiImporter _createMediaWikiImporter() {
		return new MediaWikiImporter(
			null,
			new CompanyLocalServiceWrapper() {

				@Override
				public Company getCompany(long companyId) {
					return new CompanyImpl() {

						@Override
						public String getPortalURL(long groupId) {
							return "http://localhost:8080";
						}

					};
				}

			},
			null,
			(PortletFileRepository)ProxyUtil.newProxyInstance(
				PortletFileRepository.class.getClassLoader(),
				new Class<?>[] {PortletFileRepository.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("getPortletFileEntryURL")) {
						return "/image.png";
					}

					if (args[2].equals("image.png")) {
						return ProxyFactory.newDummyInstance(FileEntry.class);
					}

					return null;
				}),
			null,
			new WikiPageLocalServiceWrapper() {

				@Override
				public WikiPage getPage(long nodeId, String title) {
					return new WikiPageImpl() {

						@Override
						public long getAttachmentsFolderId() {
							return RandomTestUtil.randomLong();
						}

					};
				}

			});
	}

	private void _testTranslateMediaLinks(
		String expectedContent, String content) {

		Assert.assertEquals(
			expectedContent,
			ReflectionTestUtil.invoke(
				_createMediaWikiImporter(), "_translateMediaLinks",
				new Class<?>[] {WikiNode.class, String.class},
				new WikiNodeImpl(), content));
	}

}