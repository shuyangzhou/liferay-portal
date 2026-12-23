/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.bookmarks.util.comparator;

import com.liferay.bookmarks.model.BookmarksEntry;
import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.portal.kernel.util.DateUtil;

/**
 * @author Brian Wing Shun Chan
 */
public class EntryModifiedDateComparator
	extends StagedModelModifiedDateComparator<BookmarksEntry> {

	public static final String ORDER_BY_ASC =
		"BookmarksEntry.modifiedDate ASC, BookmarksEntry.entryId ASC";

	public static final String ORDER_BY_DESC =
		"BookmarksEntry.modifiedDate DESC, BookmarksEntry.entryId DESC";

	public static final String[] ORDER_BY_FIELDS = {"modifiedDate", "entryId"};

	public EntryModifiedDateComparator() {
		this(false);
	}

	public EntryModifiedDateComparator(boolean ascending) {
		super(ascending);
	}

	@Override
	public int compare(BookmarksEntry entry1, BookmarksEntry entry2) {
		int value = DateUtil.compareTo(
			entry1.getModifiedDate(), entry2.getModifiedDate());

		if (value == 0) {
			value = Long.compare(entry1.getEntryId(), entry2.getEntryId());
		}

		if (isAscending()) {
			return value;
		}

		return -value;
	}

	@Override
	public String getOrderBy() {
		if (isAscending()) {
			return ORDER_BY_ASC;
		}

		return ORDER_BY_DESC;
	}

	@Override
	public String[] getOrderByFields() {
		return ORDER_BY_FIELDS;
	}

}