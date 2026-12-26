/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.notification.internal.model.listener;

import com.liferay.notification.model.NotificationTemplateAttachment;
import com.liferay.notification.model.NotificationTemplateAttachmentTable;
import com.liferay.notification.service.NotificationTemplateAttachmentLocalService;
import com.liferay.object.constants.ObjectFieldConstants;
import com.liferay.object.model.ObjectField;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class ObjectFieldModelListener extends BaseModelListener<ObjectField> {

	@Override
	public void onBeforeRemove(ObjectField objectField)
		throws ModelListenerException {

		if (!objectField.compareBusinessType(
				ObjectFieldConstants.BUSINESS_TYPE_ATTACHMENT)) {

			return;
		}

		for (NotificationTemplateAttachment notificationTemplateAttachment :
				_notificationTemplateAttachmentLocalService.
					<List<NotificationTemplateAttachment>>dslQuery(
						DSLQueryFactoryUtil.select(
							NotificationTemplateAttachmentTable.INSTANCE
						).from(
							NotificationTemplateAttachmentTable.INSTANCE
						).where(
							NotificationTemplateAttachmentTable.INSTANCE.
								objectFieldId.eq(objectField.getObjectFieldId())
						))) {

			_notificationTemplateAttachmentLocalService.
				deleteNotificationTemplateAttachment(
					notificationTemplateAttachment);
		}
	}

	@Reference
	private NotificationTemplateAttachmentLocalService
		_notificationTemplateAttachmentLocalService;

}