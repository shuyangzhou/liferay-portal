/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.message.boards.demo.data.creator.internal;

import com.liferay.message.boards.demo.data.creator.MBCategoryDemoDataCreator;
import com.liferay.message.boards.model.MBCategory;
import com.liferay.portal.kernel.exception.PortalException;

import java.io.IOException;

import org.osgi.service.component.annotations.Component;

/**
 * @author Sergio González
 */
@Component(
	property = "source=liferay", service = MBCategoryDemoDataCreator.class
)
public class LiferayMBCategoryDemoDataCreatorImpl
	extends BaseMBCategoryDemoDataCreatorImpl
	implements MBCategoryDemoDataCreator {

	@Override
	public MBCategory create(long userId, long parentCategoryId)
		throws IOException, PortalException {

		MBCategory category = mbCategoryLocalService.getMBCategory(
			parentCategoryId);

		return createCategory(userId, category.getGroupId(), parentCategoryId);
	}

}