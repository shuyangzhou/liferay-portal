/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.store.file.system.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.document.library.kernel.store.Store;
import com.liferay.petra.io.unsync.UnsyncByteArrayInputStream;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.configuration.test.util.ConfigurationTestUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.FileUtil;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.PropsKeys;
import com.liferay.portal.kernel.util.PropsUtil;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.store.test.util.BaseStoreTestCase;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;

/**
 * @author Vilmos Papp
 */
@RunWith(Arquillian.class)
public class AdvancedFileSystemStoreTest extends BaseStoreTestCase {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@BeforeClass
	public static void setUpClass() throws Exception {
		_rootDir =
			PropsUtil.get(PropsKeys.LIFERAY_HOME) +
				"/test/store/advanced_file_system";

		_configuration = _configurationAdmin.getConfiguration(
			"com.liferay.portal.store.file.system.configuration." +
				"AdvancedFileSystemStoreConfiguration",
			StringPool.QUESTION);

		ConfigurationTestUtil.saveConfiguration(
			_configuration,
			HashMapDictionaryBuilder.<String, Object>put(
				"rootDir", _rootDir
			).build());
	}

	@AfterClass
	public static void tearDownClass() throws Exception {
		ConfigurationTestUtil.deleteConfiguration(_configuration);

		FileUtil.deltree(_rootDir);
	}

	@Override
	@Test
	public void testGetFileNames() throws Exception {
		super.testGetFileNames();

		_testGetFileNamesWithAndWithoutExtensions();
	}

	@Override
	protected Store getStore() {
		return _store;
	}

	@Override
	protected String getStoreClassName() {
		return "com.liferay.portal.store.file.system.FileSystemStore";
	}

	private void _testGetFileNamesWithAndWithoutExtensions() throws Exception {
		Set<String> expectedFileNames = new HashSet<>();

		for (int index = 0; index < 3; index++) {
			expectedFileNames.add(RandomTestUtil.randomString());
			expectedFileNames.add(RandomTestUtil.randomString() + ".txt");
		}

		long companyId = RandomTestUtil.nextLong();
		long repositoryId = RandomTestUtil.nextLong();

		for (String fileName : expectedFileNames) {
			_store.addFile(
				companyId, repositoryId, fileName, Store.VERSION_DEFAULT,
				new UnsyncByteArrayInputStream(DATA_VERSION));
		}

		String[] fileNames = _store.getFileNames(
			companyId, repositoryId, StringPool.BLANK);

		Assert.assertEquals(expectedFileNames, SetUtil.fromArray(fileNames));
		Assert.assertEquals(Arrays.toString(fileNames), 6, fileNames.length);

		_store.deleteDirectory(companyId);
	}

	private static Configuration _configuration;

	@Inject
	private static ConfigurationAdmin _configurationAdmin;

	private static String _rootDir;

	@Inject(
		filter = "store.type=com.liferay.portal.store.file.system.AdvancedFileSystemStore",
		type = Store.class
	)
	private Store _store;

}