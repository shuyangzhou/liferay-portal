/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.search;

import com.liferay.portal.kernel.module.service.Snapshot;
import com.liferay.portal.kernel.util.ProxyFactory;

import java.util.Collection;

/**
 * @author Michael C. Han
 */
public class IndexWriterHelperUtil {

	public static void addDocument(
			long companyId, Document document, boolean commitImmediately)
		throws SearchException {

		IndexWriterHelper indexWriterHelper = _getIndexWriterHelper();

		indexWriterHelper.addDocument(companyId, document, commitImmediately);
	}

	public static void commit() throws SearchException {
		IndexWriterHelper indexWriterHelper = _getIndexWriterHelper();

		indexWriterHelper.commit();
	}

	public static void deleteDocument(
			long companyId, String uid, boolean commitImmediately)
		throws SearchException {

		IndexWriterHelper indexWriterHelper = _getIndexWriterHelper();

		indexWriterHelper.deleteDocument(companyId, uid, commitImmediately);
	}

	public static void deleteDocuments(
			long companyId, Collection<String> uids, boolean commitImmediately)
		throws SearchException {

		IndexWriterHelper indexWriterHelper = _getIndexWriterHelper();

		indexWriterHelper.deleteDocuments(companyId, uids, commitImmediately);
	}

	public static boolean isIndexCommitImmediately() {
		IndexWriterHelper indexWriterHelper = _getIndexWriterHelper();

		return indexWriterHelper.isIndexCommitImmediately();
	}

	/**
	 * @deprecated As of Wilberforce (7.0.x), replaced by {@link
	 *             com.liferay.portal.search.index.IndexStatusManager#isIndexReadOnly}
	 */
	@Deprecated
	public static boolean isIndexReadOnly() {
		IndexWriterHelper indexWriterHelper = _getIndexWriterHelper();

		if (IndexStatusManagerThreadLocal.isIndexReadOnly() ||
			indexWriterHelper.isIndexReadOnly()) {

			return true;
		}

		return false;
	}

	/**
	 * @deprecated As of Judson (7.1.x), replaced by {@link
	 *             com.liferay.portal.search.index.IndexStatusManager#isIndexReadOnly(
	 *             String)}
	 */
	@Deprecated
	public static boolean isIndexReadOnly(String className) {
		IndexWriterHelper indexWriterHelper = _getIndexWriterHelper();

		return indexWriterHelper.isIndexReadOnly(className);
	}

	public static void updateDocument(long companyId, Document document)
		throws SearchException {

		IndexWriterHelper indexWriterHelper = _getIndexWriterHelper();

		indexWriterHelper.updateDocument(companyId, document);
	}

	public static void updatePermissionFields(String name, String primKey) {
		IndexWriterHelper indexWriterHelper = _getIndexWriterHelper();

		indexWriterHelper.updatePermissionFields(name, primKey);
	}

	private static IndexWriterHelper _getIndexWriterHelper() {
		IndexWriterHelper indexWriterHelper = _indexWriterHelperSnapshot.get();

		if (indexWriterHelper == null) {
			return DummyIndexWriterHelperHolder._dummyIndexWriterHelper;
		}

		return indexWriterHelper;
	}

	private static final Snapshot<IndexWriterHelper>
		_indexWriterHelperSnapshot = new Snapshot<>(
			IndexWriterHelperUtil.class, IndexWriterHelper.class);

	private static class DummyIndexWriterHelperHolder {

		private static final IndexWriterHelper _dummyIndexWriterHelper =
			ProxyFactory.newDummyInstance(IndexWriterHelper.class);

	}

}