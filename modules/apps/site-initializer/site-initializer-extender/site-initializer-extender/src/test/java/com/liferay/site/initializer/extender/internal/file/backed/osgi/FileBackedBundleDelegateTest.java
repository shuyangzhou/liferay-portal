/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.initializer.extender.internal.file.backed.osgi;

import com.liferay.portal.json.JSONFactoryImpl;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.File;

import java.net.URI;
import java.net.URL;

import java.util.Collections;
import java.util.Enumeration;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * @author Shuyang Zhou
 */
public class FileBackedBundleDelegateTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testFindEntries() throws Exception {
		File rootFolder = temporaryFolder.getRoot();

		File rootFile = new File(
			rootFolder, RandomTestUtil.randomString() + ".txt");

		Assert.assertTrue(rootFile.createNewFile());

		String childFolderName = RandomTestUtil.randomString();

		File childFolder = temporaryFolder.newFolder(childFolderName);

		File childFile = new File(
			childFolder, RandomTestUtil.randomString() + ".txt");

		Assert.assertTrue(childFile.createNewFile());

		FileBackedBundleDelegate fileBackedBundleDelegate =
			new FileBackedBundleDelegate(
				null, rootFolder, new JSONFactoryImpl(),
				RandomTestUtil.randomString());

		Enumeration<URL> enumeration = fileBackedBundleDelegate.findEntries(
			"/site-initializer/" + childFolderName, "*.txt", false);

		URI uri = childFile.toURI();

		Assert.assertEquals(
			Collections.singletonList(uri.toURL()),
			Collections.list(enumeration));
	}

	@Rule
	public final TemporaryFolder temporaryFolder = new TemporaryFolder();

}