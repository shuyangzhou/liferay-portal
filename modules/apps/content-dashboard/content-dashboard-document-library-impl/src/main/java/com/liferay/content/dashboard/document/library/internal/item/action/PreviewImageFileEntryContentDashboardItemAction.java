/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.content.dashboard.document.library.internal.item.action;

import com.liferay.content.dashboard.item.action.ContentDashboardItemAction;
import com.liferay.document.library.helper.DLURLHelper;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.theme.ThemeDisplay;

import java.util.Locale;

/**
 * @author Cristina González
 */
public class PreviewImageFileEntryContentDashboardItemAction
	implements ContentDashboardItemAction {

	public PreviewImageFileEntryContentDashboardItemAction(
		DLURLHelper dlURLHelper, FileEntry fileEntry, Language language,
		ThemeDisplay themeDisplay) {

		_dlURLHelper = dlURLHelper;
		_fileEntry = fileEntry;
		_language = language;
		_themeDisplay = themeDisplay;
	}

	@Override
	public String getIcon() {
		return "preview-image";
	}

	@Override
	public String getLabel(Locale locale) {
		return _language.get(locale, "preview-image");
	}

	@Override
	public String getName() {
		return "preview-image";
	}

	@Override
	public Type getType() {
		return Type.PREVIEW_IMAGE;
	}

	@Override
	public String getURL() {
		if (_url != null) {
			return _url;
		}

		try {
			_url = _dlURLHelper.getImagePreviewURL(_fileEntry, _themeDisplay);
		}
		catch (Exception exception) {
			throw new RuntimeException(exception);
		}

		return _url;
	}

	@Override
	public String getURL(Locale locale) {
		return getURL();
	}

	private final DLURLHelper _dlURLHelper;
	private final FileEntry _fileEntry;
	private final Language _language;
	private final ThemeDisplay _themeDisplay;
	private String _url;

}