/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.wiki.internal.change.tracking.spi.listener;

import com.liferay.change.tracking.model.CTEntry;
import com.liferay.change.tracking.service.CTEntryLocalService;
import com.liferay.change.tracking.spi.listener.CTEventListener;
import com.liferay.change.tracking.util.CTPreviewURLUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.wiki.model.WikiPage;
import com.liferay.wiki.service.WikiPageLocalService;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = CTEventListener.class)
public class WikiPageCTEventListener implements CTEventListener {

	@Override
	public void onAfterPublish(long ctCollectionId) {
		for (CTEntry ctEntry :
				_ctEntryLocalService.getCTEntries(
					ctCollectionId,
					_portal.getClassNameId(WikiPage.class.getName()))) {

			WikiPage wikiPage = _wikiPageLocalService.fetchWikiPage(
				ctEntry.getModelClassPK());

			if (wikiPage == null) {
				continue;
			}

			String content = CTPreviewURLUtil.removePreviewCTCollectionId(
				ctCollectionId, wikiPage.getContent());

			if (content.equals(wikiPage.getContent())) {
				continue;
			}

			wikiPage.setModifiedDate(wikiPage.getModifiedDate());
			wikiPage.setContent(content);

			_wikiPageLocalService.updateWikiPage(wikiPage);
		}
	}

	@Reference
	private CTEntryLocalService _ctEntryLocalService;

	@Reference
	private Portal _portal;

	@Reference
	private WikiPageLocalService _wikiPageLocalService;

}