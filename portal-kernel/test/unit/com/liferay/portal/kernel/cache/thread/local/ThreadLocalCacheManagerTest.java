/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.cache.thread.local;

import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.transaction.TransactionAttribute;
import com.liferay.portal.kernel.transaction.TransactionStatus;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ThreadLocalCacheManagerTest {

	@Test
	public void testGetThreadLocalCacheWithNestedTransactions() {
		_testGetThreadLocalCache("value");

		_fireCreated(false);

		_testGetThreadLocalCache(null);

		_fireCreated(false);
		_fireCommitted(false);

		_testGetThreadLocalCache(null);

		_fireCreated(false);
		_fireRollbacked(false);

		_testGetThreadLocalCache(null);

		_fireCreated(true);
		_fireCommitted(true);

		_testGetThreadLocalCache(null);

		_fireCommitted(false);

		_testGetThreadLocalCache("value");
	}

	private TransactionAttribute _createTransactionAttribute(boolean readOnly) {
		TransactionAttribute.Builder builder =
			new TransactionAttribute.Builder();

		return builder.setReadOnly(
			readOnly
		).build();
	}

	private void _fireCommitted(boolean readOnly) {
		ThreadLocalCacheManager.TRANSACTION_LIFECYCLE_LISTENER.committed(
			_createTransactionAttribute(readOnly), _transactionStatus);
	}

	private void _fireCreated(boolean readOnly) {
		ThreadLocalCacheManager.TRANSACTION_LIFECYCLE_LISTENER.created(
			_createTransactionAttribute(readOnly), _transactionStatus);
	}

	private void _fireRollbacked(boolean readOnly) {
		ThreadLocalCacheManager.TRANSACTION_LIFECYCLE_LISTENER.rollbacked(
			_createTransactionAttribute(readOnly), _transactionStatus,
			new Throwable());
	}

	private void _testGetThreadLocalCache(String expectedValue) {
		String key = RandomTestUtil.randomString();

		ThreadLocalCache<String> threadLocalCache =
			ThreadLocalCacheManager.getThreadLocalCache(
				Lifecycle.REQUEST, RandomTestUtil.randomString());

		threadLocalCache.put(key, "value");

		Assert.assertEquals(expectedValue, threadLocalCache.get(key));
	}

	private final TransactionStatus _transactionStatus =
		new TransactionStatus() {

			@Override
			public boolean isCompleted() {
				return false;
			}

			@Override
			public boolean isNewTransaction() {
				return true;
			}

			@Override
			public boolean isRollbackOnly() {
				return false;
			}

			@Override
			public void suppressLifecycleListenerThrowable(
				Throwable throwable) {
			}

		};

}