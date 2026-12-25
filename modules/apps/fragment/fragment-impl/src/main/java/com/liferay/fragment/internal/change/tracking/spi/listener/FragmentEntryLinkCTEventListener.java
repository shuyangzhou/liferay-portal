/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.fragment.internal.change.tracking.spi.listener;

import com.liferay.change.tracking.model.CTEntry;
import com.liferay.change.tracking.service.CTEntryLocalService;
import com.liferay.change.tracking.spi.exception.CTEventException;
import com.liferay.change.tracking.spi.listener.CTEventListener;
import com.liferay.fragment.model.FragmentEntryLink;
import com.liferay.fragment.service.FragmentEntryLinkLocalService;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.Portal;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Brooke Dalton
 */
@Component(service = CTEventListener.class)
public class FragmentEntryLinkCTEventListener implements CTEventListener {

	@Override
	public void onAfterPublish(long ctCollectionId) throws CTEventException {
		Pattern pattern = Pattern.compile(
			"(\\?|&(?:amp;)?)previewCTCollectionId=" + ctCollectionId +
				"(?!\\d)(&(?:amp;)?)?");

		for (CTEntry ctEntry :
				_ctEntryLocalService.getCTEntries(
					ctCollectionId,
					_portal.getClassNameId(
						FragmentEntryLink.class.getName()))) {

			FragmentEntryLink fragmentEntryLink =
				_fragmentEntryLinkLocalService.fetchFragmentEntryLink(
					ctEntry.getModelClassPK());

			if (fragmentEntryLink == null) {
				continue;
			}

			fragmentEntryLink.setHtml(
				_removePreviewCTCollectionId(
					pattern, fragmentEntryLink.getHtml()));
			fragmentEntryLink.setEditableValues(
				_removePreviewCTCollectionId(
					pattern, fragmentEntryLink.getEditableValues()));

			_fragmentEntryLinkLocalService.updateFragmentEntryLink(
				fragmentEntryLink);
		}
	}

	private String _removePreviewCTCollectionId(
		Pattern pattern, String string) {

		Matcher matcher = pattern.matcher(string);

		return matcher.replaceAll(
			matchResult -> {
				if (matchResult.group(2) == null) {
					return StringPool.BLANK;
				}

				return matchResult.group(1);
			});
	}

	@Reference
	private CTEntryLocalService _ctEntryLocalService;

	@Reference
	private FragmentEntryLinkLocalService _fragmentEntryLinkLocalService;

	@Reference
	private Portal _portal;

}