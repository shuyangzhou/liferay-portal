/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.content.dashboard.document.library.internal.item.action;

import com.liferay.content.dashboard.item.action.ContentDashboardItemVersionAction;
import com.liferay.document.library.helper.DLURLHelper;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.repository.model.FileVersion;
import com.liferay.portal.kernel.theme.ThemeDisplay;

import java.util.Locale;

/**
 * @author Jürgen Kappler
 */
public class DownloadFileVersionContentDashboardItemVersionAction
	implements ContentDashboardItemVersionAction {

	public DownloadFileVersionContentDashboardItemVersionAction(
		DLURLHelper dlURLHelper, FileEntry fileEntry, FileVersion fileVersion,
		Language language, ThemeDisplay themeDisplay) {

		_dlURLHelper = dlURLHelper;
		_fileEntry = fileEntry;
		_fileVersion = fileVersion;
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
	public String getURL() {
		return _dlURLHelper.getDownloadURL(
			_fileEntry, _fileVersion, _themeDisplay, StringPool.BLANK);
	}

	private final DLURLHelper _dlURLHelper;
	private final FileEntry _fileEntry;
	private final FileVersion _fileVersion;
	private final Language _language;
	private final ThemeDisplay _themeDisplay;

}