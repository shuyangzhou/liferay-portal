/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.search.internal.buffer;

import com.liferay.portal.kernel.search.Indexer;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class IndexerRequestTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testExecuteWithStrictAdd() throws Exception {
		ServiceContext serviceContext1 = new ServiceContext();

		serviceContext1.setStrictAdd(true);

		ServiceContextThreadLocal.pushServiceContext(serviceContext1);

		IndexerRequest indexerRequest1 = null;

		try {
			indexerRequest1 = _createIndexerRequest();
		}
		finally {
			ServiceContextThreadLocal.popServiceContext();
		}

		IndexerRequest indexerRequest2 = _createIndexerRequest();

		ServiceContext serviceContext2 = new ServiceContext();

		ServiceContextThreadLocal.pushServiceContext(serviceContext2);

		try {
			indexerRequest1.execute();

			Assert.assertFalse(serviceContext2.isStrictAdd());

			indexerRequest2.execute();

			Assert.assertFalse(serviceContext2.isStrictAdd());
		}
		finally {
			ServiceContextThreadLocal.popServiceContext();
		}

		Assert.assertEquals(Arrays.asList(true, false), _strictAdds);
	}

	private IndexerRequest _createIndexerRequest() throws Exception {
		return new IndexerRequest(
			Indexer.class.getMethod("reindex", String.class, long.class),
			new NoAutoCommitIndexer<Object>(null) {

				@Override
				public void reindex(String className, long classPK) {
					ServiceContext serviceContext =
						ServiceContextThreadLocal.getServiceContext();

					_strictAdds.add(serviceContext.isStrictAdd());
				}

			},
			RandomTestUtil.randomString(), RandomTestUtil.randomLong());
	}

	private final List<Boolean> _strictAdds = new ArrayList<>();

}