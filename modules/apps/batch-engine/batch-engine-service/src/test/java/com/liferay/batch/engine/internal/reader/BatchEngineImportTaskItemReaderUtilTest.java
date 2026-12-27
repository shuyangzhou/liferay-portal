/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.batch.engine.internal.reader;

import com.liferay.batch.engine.BatchEngineTaskContentType;
import com.liferay.batch.engine.model.BatchEngineImportTask;
import com.liferay.batch.engine.model.impl.BatchEngineImportTaskImpl;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Collections;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class BatchEngineImportTaskItemReaderUtilTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testConvertValue() throws Exception {
		_testConvertValue(BatchEngineTaskContentType.CSV);
		_testConvertValue(BatchEngineTaskContentType.XLS);
		_testConvertValue(BatchEngineTaskContentType.XLSX);
	}

	public static class Item {

		public Map<String, String> getName() {
			return _name;
		}

		public void setName(Map<String, String> name) {
			_name = name;
		}

		private Map<String, String> _name;

	}

	private void _assertConvertValue(
			BatchEngineTaskContentType batchEngineTaskContentType,
			Map<String, String> expectedMap, String value)
		throws Exception {

		BatchEngineImportTask batchEngineImportTask =
			new BatchEngineImportTaskImpl();

		batchEngineImportTask.setContentType(
			batchEngineTaskContentType.toString());

		Item item = BatchEngineImportTaskItemReaderUtil.convertValue(
			batchEngineImportTask, Item.class,
			Collections.singletonMap("name", value), Collections.emptyList());

		Assert.assertEquals(expectedMap, item.getName());
	}

	private void _testConvertValue(
			BatchEngineTaskContentType batchEngineTaskContentType)
		throws Exception {

		_assertConvertValue(
			batchEngineTaskContentType,
			HashMapBuilder.put(
				"de_DE", ""
			).put(
				"en_US", "Table: 5\" x 7\", \nblack"
			).put(
				"fr_FR", "https://liferay.com"
			).build(),
			"de_DE:, en_US:\"Table: 5\"\" x 7\"\", \nblack\", " +
				"fr_FR:https://liferay.com");
		_assertConvertValue(
			batchEngineTaskContentType,
			HashMapBuilder.put(
				"de_DE", "Tisch, 5\" x 7\""
			).put(
				"en_US", "Table, 5\" x 7\""
			).build(),
			"de_DE:Tisch, 5\" x 7\"\r\nen_US:Table, 5\" x 7\"");
		_assertConvertValue(batchEngineTaskContentType, null, null);
	}

}