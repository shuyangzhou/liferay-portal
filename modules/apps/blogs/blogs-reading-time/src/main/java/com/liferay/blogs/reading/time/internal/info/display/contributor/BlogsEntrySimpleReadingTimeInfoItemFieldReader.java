/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.blogs.reading.time.internal.info.display.contributor;

import com.liferay.info.item.field.reader.InfoItemFieldReader;
import com.liferay.reading.time.message.ReadingTimeMessageProvider;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Alejandro Tardín
 */
@Component(service = InfoItemFieldReader.class)
public class BlogsEntrySimpleReadingTimeInfoItemFieldReader
	extends BaseBlogsEntryReadingTimeInfoItemFieldReader {

	@Override
	protected String getLabelKey() {
		return "simple-reading-time";
	}

	@Override
	protected String getName() {
		return "simpleReadingTime";
	}

	@Override
	protected ReadingTimeMessageProvider getReadingTimeMessageProvider() {
		return _readingTimeMessageProvider;
	}

	@Reference(target = "(display.style=simple)")
	private ReadingTimeMessageProvider _readingTimeMessageProvider;

}