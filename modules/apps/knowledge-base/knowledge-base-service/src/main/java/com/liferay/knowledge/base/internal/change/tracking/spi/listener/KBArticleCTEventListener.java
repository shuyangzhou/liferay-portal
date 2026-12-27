/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.knowledge.base.internal.change.tracking.spi.listener;

import com.liferay.change.tracking.model.CTEntry;
import com.liferay.change.tracking.service.CTEntryLocalService;
import com.liferay.change.tracking.spi.listener.CTEventListener;
import com.liferay.change.tracking.util.CTPreviewURLUtil;
import com.liferay.knowledge.base.model.KBArticle;
import com.liferay.knowledge.base.service.KBArticleLocalService;
import com.liferay.portal.kernel.util.Portal;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = CTEventListener.class)
public class KBArticleCTEventListener implements CTEventListener {

	@Override
	public void onAfterPublish(long ctCollectionId) {
		for (CTEntry ctEntry :
				_ctEntryLocalService.getCTEntries(
					ctCollectionId,
					_portal.getClassNameId(KBArticle.class.getName()))) {

			KBArticle kbArticle = _kbArticleLocalService.fetchKBArticle(
				ctEntry.getModelClassPK());

			if (kbArticle == null) {
				continue;
			}

			String content = CTPreviewURLUtil.removePreviewCTCollectionId(
				ctCollectionId, kbArticle.getContent());

			if (content.equals(kbArticle.getContent())) {
				continue;
			}

			kbArticle.setModifiedDate(kbArticle.getModifiedDate());
			kbArticle.setContent(content);

			_kbArticleLocalService.updateKBArticle(kbArticle);
		}
	}

	@Reference
	private CTEntryLocalService _ctEntryLocalService;

	@Reference
	private KBArticleLocalService _kbArticleLocalService;

	@Reference
	private Portal _portal;

}