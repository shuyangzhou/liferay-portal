/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.content.dashboard.document.library.internal.item.action;

import com.liferay.content.dashboard.item.action.ContentDashboardItemAction;
import com.liferay.document.library.helper.DLURLHelper;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ContentTypes;

import java.util.Locale;
import java.util.Objects;

/**
 * @author Cristina González
 */
public class DownloadFileEntryContentDashboardItemAction
	implements ContentDashboardItemAction {

	public DownloadFileEntryContentDashboardItemAction(
		DLURLHelper dlURLHelper, FileEntry fileEntry, Language language,
		ThemeDisplay themeDisplay) {

		_dlURLHelper = dlURLHelper;
		_fileEntry = fileEntry;
		_language = language;
		_themeDisplay = themeDisplay;
	}

	@Override
	public String getIcon() {
		return "download";
	}

	@Override
	public String getLabel(Locale locale) {
		return _language.get(locale, "download");
	}

	@Override
	public String getName() {
		return "download";
	}

	@Override
	public Type getType() {
		return Type.DOWNLOAD;
	}

	@Override
	public String getURL() {
		if (Objects.equals(
				_fileEntry.getMimeType(),
				ContentTypes.
					APPLICATION_VND_LIFERAY_VIDEO_EXTERNAL_SHORTCUT_HTML)) {

			return StringPool.BLANK;
		}

		if (_url != null) {
			return _url;
		}

		try {
			_url = _dlURLHelper.getDownloadURL(
				_fileEntry, _fileEntry.getFileVersion(), _themeDisplay,
				StringPool.BLANK);
		}
		catch (PortalException portalException) {
			throw new RuntimeException(portalException);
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