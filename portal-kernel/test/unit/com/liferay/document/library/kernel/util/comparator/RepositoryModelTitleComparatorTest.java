/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.kernel.util.comparator;

import com.liferay.document.library.kernel.model.DLFileEntry;
import com.liferay.document.library.kernel.model.DLFileEntryWrapper;
import com.liferay.document.library.kernel.model.DLFolder;
import com.liferay.document.library.kernel.model.DLFolderWrapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class RepositoryModelTitleComparatorTest {

	@Test
	public void testCompare() {
		DLFileEntry dlFileEntryA = _createDLFileEntry("a");
		DLFileEntry dlFileEntryB = _createDLFileEntry("B");
		DLFolder dlFolderA = _createDLFolder("A");
		DLFolder dlFolderB = _createDLFolder("b");

		List<Object> list = new ArrayList<>();

		list.add(dlFileEntryB);
		list.add(dlFolderB);
		list.add(dlFileEntryA);
		list.add(dlFolderA);

		RepositoryModelTitleComparator<Object> repositoryModelTitleComparator =
			new RepositoryModelTitleComparator<>(true, true);

		list.sort(repositoryModelTitleComparator);

		List<String> names = new ArrayList<>();

		for (Object object : list) {
			names.add(repositoryModelTitleComparator.getName(object));
		}

		Assert.assertEquals(Arrays.asList("A", "b", "a", "B"), names);
	}

	private DLFileEntry _createDLFileEntry(String title) {
		return new DLFileEntryWrapper(null) {

			@Override
			public String getTitle() {
				return title;
			}

		};
	}

	private DLFolder _createDLFolder(String name) {
		return new DLFolderWrapper(null) {

			@Override
			public String getName() {
				return name;
			}

		};
	}

}