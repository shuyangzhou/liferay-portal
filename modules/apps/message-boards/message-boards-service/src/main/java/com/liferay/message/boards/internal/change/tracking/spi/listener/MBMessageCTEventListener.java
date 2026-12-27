/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.message.boards.internal.change.tracking.spi.listener;

import com.liferay.change.tracking.model.CTEntry;
import com.liferay.change.tracking.service.CTEntryLocalService;
import com.liferay.change.tracking.spi.listener.CTEventListener;
import com.liferay.change.tracking.util.CTPreviewURLUtil;
import com.liferay.message.boards.model.MBMessage;
import com.liferay.message.boards.service.MBMessageLocalService;
import com.liferay.portal.kernel.util.Portal;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = CTEventListener.class)
public class MBMessageCTEventListener implements CTEventListener {

	@Override
	public void onAfterPublish(long ctCollectionId) {
		for (CTEntry ctEntry :
				_ctEntryLocalService.getCTEntries(
					ctCollectionId,
					_portal.getClassNameId(MBMessage.class.getName()))) {

			MBMessage mbMessage = _mbMessageLocalService.fetchMBMessage(
				ctEntry.getModelClassPK());

			if (mbMessage == null) {
				continue;
			}

			String body = CTPreviewURLUtil.removePreviewCTCollectionId(
				ctCollectionId, mbMessage.getBody());

			if (body.equals(mbMessage.getBody())) {
				continue;
			}

			mbMessage.setModifiedDate(mbMessage.getModifiedDate());
			mbMessage.setBody(body);

			_mbMessageLocalService.updateMBMessage(mbMessage);
		}
	}

	@Reference
	private CTEntryLocalService _ctEntryLocalService;

	@Reference
	private MBMessageLocalService _mbMessageLocalService;

	@Reference
	private Portal _portal;

}