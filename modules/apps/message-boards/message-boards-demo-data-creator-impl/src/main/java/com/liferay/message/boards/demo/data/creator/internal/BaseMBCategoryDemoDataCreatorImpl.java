/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.message.boards.demo.data.creator.internal;

import com.liferay.message.boards.demo.data.creator.BaseMBCategoryDemoDataCreator;
import com.liferay.message.boards.exception.NoSuchMessageException;
import com.liferay.message.boards.model.MBCategory;
import com.liferay.message.boards.service.MBCategoryLocalService;
import com.liferay.petra.string.CharPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.security.RandomUtil;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.StringUtil;

import java.io.IOException;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.osgi.service.component.annotations.Reference;

/**
 * @author Sergio González
 */
public abstract class BaseMBCategoryDemoDataCreatorImpl
	implements BaseMBCategoryDemoDataCreator {

	public MBCategory createCategory(long userId, long groupId, long categoryId)
		throws IOException, PortalException {

		ServiceContext serviceContext = new ServiceContext();

		serviceContext.setAddGroupPermissions(true);
		serviceContext.setAddGuestPermissions(true);
		serviceContext.setScopeGroupId(groupId);

		int randomIndex = RandomUtil.nextInt(
			Math.min(_names.size(), _descriptions.size()));

		MBCategory category = mbCategoryLocalService.addCategory(
			null, userId, categoryId, _names.get(randomIndex),
			_descriptions.get(randomIndex), serviceContext);

		categoryIds.add(category.getCategoryId());

		return category;
	}

	@Override
	public void delete() throws PortalException {
		for (long categoryId : categoryIds) {
			try {
				mbCategoryLocalService.deleteCategory(categoryId);
			}
			catch (NoSuchMessageException noSuchMessageException) {
				if (_log.isWarnEnabled()) {
					_log.warn(noSuchMessageException);
				}
			}

			categoryIds.remove(categoryId);
		}
	}

	protected final List<Long> categoryIds = new CopyOnWriteArrayList<>();

	@Reference
	protected MBCategoryLocalService mbCategoryLocalService;

	private static List<String> _read(String fileName) {
		return Arrays.asList(
			StringUtil.split(
				StringUtil.read(
					BaseMBCategoryDemoDataCreatorImpl.class,
					"dependencies/liferay/" + fileName + ".txt"),
				CharPool.NEW_LINE));
	}

	private static final Log _log = LogFactoryUtil.getLog(
		BaseMBCategoryDemoDataCreatorImpl.class);

	private static final List<String> _descriptions = _read("descriptions");
	private static final List<String> _names = _read("names");

}