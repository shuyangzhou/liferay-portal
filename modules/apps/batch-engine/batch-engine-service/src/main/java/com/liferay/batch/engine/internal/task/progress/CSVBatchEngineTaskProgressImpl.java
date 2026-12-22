/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.batch.engine.internal.task.progress;

import com.liferay.batch.engine.internal.reader.CSVBatchEngineImportTaskItemReaderImpl;
import com.liferay.batch.engine.internal.util.ZipInputStreamUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import java.io.InputStream;
import java.io.Serializable;

import java.util.Map;

/**
 * @author Matija Petanjek
 */
public class CSVBatchEngineTaskProgressImpl implements BatchEngineTaskProgress {

	public CSVBatchEngineTaskProgressImpl(
		String delimiter, Map<String, Serializable> parameters) {

		_delimiter = delimiter;
		_parameters = parameters;
	}

	@Override
	public int getTotalItemsCount(InputStream inputStream) {
		try (CSVBatchEngineImportTaskItemReaderImpl
				csvBatchEngineImportTaskItemReaderImpl =
					new CSVBatchEngineImportTaskItemReaderImpl(
						_delimiter,
						ZipInputStreamUtil.asZipInputStream(inputStream),
						_parameters)) {

			return csvBatchEngineImportTaskItemReaderImpl.countRemainingItems();
		}
		catch (Exception exception) {
			_log.error("Unable to get total items count", exception);
		}

		return 0;
	}

	private static final Log _log = LogFactoryUtil.getLog(
		CSVBatchEngineTaskProgressImpl.class);

	private final String _delimiter;
	private final Map<String, Serializable> _parameters;

}