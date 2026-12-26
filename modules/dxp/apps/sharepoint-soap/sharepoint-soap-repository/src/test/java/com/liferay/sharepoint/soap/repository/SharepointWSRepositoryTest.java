/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.sharepoint.soap.repository;

import com.liferay.document.library.repository.external.ExtRepositoryFileEntry;
import com.liferay.document.library.repository.external.ExtRepositoryFolder;
import com.liferay.document.library.repository.external.ExtRepositoryObjectType;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.sharepoint.soap.repository.connector.SharepointConnection;
import com.liferay.sharepoint.soap.repository.connector.SharepointObject;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class SharepointWSRepositoryTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetSubfolderKeys() throws Exception {
		Mockito.when(
			_sharepointConnection.getSharepointObject(1)
		).thenReturn(
			_createSharepointObject(true, "/a", 1)
		);

		Mockito.when(
			_sharepointConnection.getSharepointObjects(
				"/a", SharepointConnection.ObjectTypeFilter.FOLDERS)
		).thenReturn(
			Arrays.asList(_createSharepointObject(true, "/a/b", 2))
		);

		Mockito.when(
			_sharepointConnection.getSharepointObjects(
				"/a/b", SharepointConnection.ObjectTypeFilter.FOLDERS)
		).thenReturn(
			Arrays.asList(_createSharepointObject(true, "/a/b/c", 3))
		);

		Assert.assertEquals(
			Arrays.asList("2"),
			_sharepointWSRepository.getSubfolderKeys("1", false));
		Assert.assertEquals(
			Arrays.asList("2", "3"),
			_sharepointWSRepository.getSubfolderKeys("1", true));
	}

	@Test
	public void testMoveExtRepositoryObject() throws Exception {
		Mockito.when(
			_sharepointConnection.getSharepointObject(4)
		).thenReturn(
			_createSharepointObject(true, "/2023.Q1", 4)
		);

		Mockito.when(
			_sharepointConnection.getSharepointObject(5)
		).thenReturn(
			_createSharepointObject(true, "/", 5)
		);

		Mockito.when(
			_sharepointConnection.getSharepointObject("/2023.Q2")
		).thenReturn(
			_createSharepointObject(true, "/2023.Q2", 4)
		);

		ExtRepositoryFolder extRepositoryFolder =
			_sharepointWSRepository.moveExtRepositoryObject(
				ExtRepositoryObjectType.FOLDER, "4", "5", "2023.Q2");

		Assert.assertEquals(
			"4", extRepositoryFolder.getExtRepositoryModelKey());

		Mockito.when(
			_sharepointConnection.getSharepointObject(6)
		).thenReturn(
			_createSharepointObject(false, "/v1.0/readme", 6)
		);

		Mockito.when(
			_sharepointConnection.getSharepointObject(7)
		).thenReturn(
			_createSharepointObject(true, "/other", 7)
		);

		Mockito.when(
			_sharepointConnection.getSharepointObject("/other/readme")
		).thenReturn(
			_createSharepointObject(false, "/other/readme", 6)
		);

		ExtRepositoryFileEntry extRepositoryFileEntry =
			_sharepointWSRepository.moveExtRepositoryObject(
				ExtRepositoryObjectType.FILE, "6", "7", "readme");

		Assert.assertEquals(
			"6", extRepositoryFileEntry.getExtRepositoryModelKey());
	}

	private SharepointObject _createSharepointObject(
		boolean folder, String path, long sharepointObjectId) {

		return new SharepointObject(
			null, null, null, folder, null, path, Collections.emptySet(),
			sharepointObjectId, 0, null);
	}

	private final SharepointConnection _sharepointConnection = Mockito.mock(
		SharepointConnection.class);

	private final SharepointWSRepository _sharepointWSRepository =
		new SharepointWSRepository() {

			@Override
			public SharepointConnection getSharepointConnection() {
				return _sharepointConnection;
			}

		};

}