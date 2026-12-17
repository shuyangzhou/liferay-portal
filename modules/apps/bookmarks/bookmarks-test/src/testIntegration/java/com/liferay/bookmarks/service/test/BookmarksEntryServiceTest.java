/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.bookmarks.service.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.bookmarks.constants.BookmarksFolderConstants;
import com.liferay.bookmarks.model.BookmarksEntry;
import com.liferay.bookmarks.model.BookmarksFolder;
import com.liferay.bookmarks.service.BookmarksEntryLocalServiceUtil;
import com.liferay.bookmarks.service.BookmarksEntryServiceUtil;
import com.liferay.bookmarks.service.BookmarksFolderLocalServiceUtil;
import com.liferay.bookmarks.test.util.BookmarksTestUtil;
import com.liferay.petra.function.UnsafeRunnable;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.exception.NoSuchModelException;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupConstants;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionCheckerFactoryUtil;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.CompanyTestUtil;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.RoleTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.test.util.UserTestUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.util.Collections;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Brian Wing Shun Chan
 */
@RunWith(Arquillian.class)
public class BookmarksEntryServiceTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() throws Exception {
		UserTestUtil.setUser(TestPropsValues.getUser());

		_group1 = GroupTestUtil.addGroup();
	}

	@Test
	public void testAddEntry() throws Exception {
		BookmarksTestUtil.addEntry(_group1.getGroupId(), true);

		_testAddEntryWithFolderInDifferentCompany();
		_testAddEntryWithFolderInDifferentGroup();
		_testAddEntryWithGroupIdZero();
	}

	@Test
	public void testDeleteEntry() throws Exception {
		BookmarksEntry entry = BookmarksTestUtil.addEntry(
			_group1.getGroupId(), true);

		BookmarksEntryServiceUtil.deleteEntry(entry.getEntryId());
	}

	@Test
	public void testGetEntry() throws Exception {
		BookmarksEntry entry = BookmarksTestUtil.addEntry(
			_group1.getGroupId(), true);

		BookmarksEntryServiceUtil.getEntry(entry.getEntryId());
	}

	@Test
	public void testGetFoldersEntriesCountWithEmptyFolderIds()
		throws Exception {

		BookmarksTestUtil.addEntry(_group1.getGroupId(), true);

		Assert.assertEquals(
			0,
			BookmarksEntryServiceUtil.getFoldersEntriesCount(
				_group1.getGroupId(), Collections.emptyList()));
	}

	@Test
	@TestInfo("LPD-116210")
	public void testMoveEntry() throws Exception {
		BookmarksEntry entry = BookmarksTestUtil.addEntry(
			_group1.getGroupId(), true);
		BookmarksFolder folder = BookmarksTestUtil.addFolder(
			_group1.getGroupId(), RandomTestUtil.randomString());

		User user = _addUser(entry);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			_assertMustHavePermission(
				ActionKeys.ADD_ENTRY,
				() -> BookmarksEntryServiceUtil.moveEntry(
					entry.getEntryId(), folder.getFolderId()));
		}

		_testMoveEntryWithFolderInDifferentGroup();
	}

	@Test
	@TestInfo("LPD-116210")
	public void testMoveEntryFromTrash() throws Exception {
		BookmarksEntry entry = BookmarksTestUtil.addEntry(
			_group1.getGroupId(), true);

		BookmarksEntryLocalServiceUtil.moveEntryToTrash(
			TestPropsValues.getUserId(), entry.getEntryId());

		BookmarksFolder folder = BookmarksTestUtil.addFolder(
			_group1.getGroupId(), RandomTestUtil.randomString());

		User user = _addUser(entry);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			_assertMustHavePermission(
				ActionKeys.ADD_ENTRY,
				() -> BookmarksEntryServiceUtil.moveEntryFromTrash(
					entry.getEntryId(), folder.getFolderId()));
		}
	}

	@Test
	@TestInfo("LPD-117356")
	public void testUpdateEntry() throws Exception {
		BookmarksEntry entry = BookmarksTestUtil.addEntry(
			_group1.getGroupId(), true);

		BookmarksFolder folder = BookmarksTestUtil.addFolder(
			_group1.getGroupId(), RandomTestUtil.randomString());

		User user = _addUser(entry);

		try (ContextUserReplace contextUserReplace = new ContextUserReplace(
				user, PermissionCheckerFactoryUtil.create(user))) {

			_assertMustHavePermission(
				ActionKeys.ADD_ENTRY,
				() -> BookmarksEntryServiceUtil.updateEntry(
					entry.getEntryId(), _group1.getGroupId(),
					folder.getFolderId(), entry.getName(), entry.getUrl(),
					entry.getDescription(),
					ServiceContextTestUtil.getServiceContext(
						_group1.getGroupId(), user.getUserId())));
		}

		_testUpdateEntryWithFolderInDifferentGroup();
	}

	private BookmarksFolder _addFolder(Company company) throws Exception {
		User user = UserTestUtil.addCompanyAdminUser(company);

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					company.getCompanyId())) {

			Group group = GroupTestUtil.addGroup(
				company.getCompanyId(), user.getUserId(),
				GroupConstants.DEFAULT_PARENT_GROUP_ID);

			return BookmarksFolderLocalServiceUtil.addFolder(
				user.getUserId(),
				BookmarksFolderConstants.DEFAULT_PARENT_FOLDER_ID,
				RandomTestUtil.randomString(), RandomTestUtil.randomString(),
				ServiceContextTestUtil.getServiceContext(
					company.getCompanyId(), group.getGroupId(),
					user.getUserId()));
		}
	}

	private User _addUser(BookmarksEntry entry) throws Exception {
		User user = UserTestUtil.addUser();

		Role role = RoleTestUtil.addRole(RoleConstants.TYPE_REGULAR);

		_resourcePermissionLocalService.setResourcePermissions(
			TestPropsValues.getCompanyId(), BookmarksEntry.class.getName(),
			ResourceConstants.SCOPE_INDIVIDUAL,
			String.valueOf(entry.getEntryId()), role.getRoleId(),
			new String[] {ActionKeys.UPDATE});

		_userLocalService.addRoleUser(role.getRoleId(), user.getUserId());

		return user;
	}

	private void _assertMustHavePermission(
			String actionId, UnsafeRunnable<Exception> unsafeRunnable)
		throws Exception {

		try {
			unsafeRunnable.run();

			Assert.fail();
		}
		catch (PrincipalException.MustHavePermission principalException) {
			String message = principalException.getMessage();

			Assert.assertTrue(message.contains(actionId));
		}
	}

	private void _testAddEntryWithFolderInDifferentCompany() throws Exception {
		_company = CompanyTestUtil.addCompany();

		BookmarksFolder folder = _addFolder(_company);

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> BookmarksEntryServiceUtil.addEntry(
				_group1.getGroupId(), folder.getFolderId(),
				RandomTestUtil.randomString(), "http://www.liferay.com",
				RandomTestUtil.randomString(),
				ServiceContextTestUtil.getServiceContext(
					_group1.getGroupId())));
	}

	private void _testAddEntryWithFolderInDifferentGroup() throws Exception {
		BookmarksFolder folder = BookmarksTestUtil.addFolder(
			_group1.getGroupId(), RandomTestUtil.randomString());

		_group2 = GroupTestUtil.addGroup();

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> BookmarksEntryServiceUtil.addEntry(
				_group2.getGroupId(), folder.getFolderId(),
				RandomTestUtil.randomString(), "http://www.liferay.com",
				RandomTestUtil.randomString(),
				ServiceContextTestUtil.getServiceContext(
					_group2.getGroupId())));
	}

	private void _testAddEntryWithGroupIdZero() throws Exception {
		BookmarksFolder folder = BookmarksTestUtil.addFolder(
			_group1.getGroupId(), RandomTestUtil.randomString());

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> BookmarksEntryServiceUtil.addEntry(
				0, folder.getFolderId(), RandomTestUtil.randomString(),
				"http://www.liferay.com", RandomTestUtil.randomString(),
				ServiceContextTestUtil.getServiceContext(
					_group1.getGroupId())));
	}

	private void _testMoveEntryWithFolderInDifferentGroup() throws Exception {
		_group2 = GroupTestUtil.addGroup();

		BookmarksEntry entry = BookmarksTestUtil.addEntry(
			_group2.getGroupId(), true);

		BookmarksFolder folder = BookmarksTestUtil.addFolder(
			_group1.getGroupId(), RandomTestUtil.randomString());

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> BookmarksEntryServiceUtil.moveEntry(
				entry.getEntryId(), folder.getFolderId()));
	}

	private void _testUpdateEntryWithFolderInDifferentGroup() throws Exception {
		_group2 = GroupTestUtil.addGroup();

		BookmarksEntry entry = BookmarksTestUtil.addEntry(
			_group2.getGroupId(), true);

		BookmarksFolder folder = BookmarksTestUtil.addFolder(
			_group1.getGroupId(), RandomTestUtil.randomString());

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> BookmarksEntryServiceUtil.updateEntry(
				entry.getEntryId(), _group2.getGroupId(), folder.getFolderId(),
				entry.getName(), entry.getUrl(), entry.getDescription(),
				ServiceContextTestUtil.getServiceContext(
					_group2.getGroupId())));
	}

	@DeleteAfterTestRun
	private Company _company;

	@DeleteAfterTestRun
	private Group _group1;

	@DeleteAfterTestRun
	private Group _group2;

	@Inject
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	@Inject
	private UserLocalService _userLocalService;

}