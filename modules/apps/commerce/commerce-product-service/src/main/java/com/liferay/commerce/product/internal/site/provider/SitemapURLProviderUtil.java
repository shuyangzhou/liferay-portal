/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.site.provider;

import com.liferay.friendly.url.model.FriendlyURLEntryUrlTitles;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.LayoutTypePortlet;
import com.liferay.portal.kernel.model.Portlet;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

/**
 * @author Brian I. Kim
 */
public class SitemapURLProviderUtil {

	protected static Map<Locale, String> getAlternateFriendlyURLs(
		Map<Locale, String> alternateSiteURLs, Collection<String> languageIds) {

		Map<Locale, String> alternateFriendlyURLs = new HashMap<>();

		if (languageIds == null) {
			return alternateFriendlyURLs;
		}

		for (String languageId : languageIds) {
			Locale locale = LocaleUtil.fromLanguageId(languageId);

			String alternateSiteURL = alternateSiteURLs.get(locale);

			if (alternateSiteURL == null) {
				continue;
			}

			alternateFriendlyURLs.put(locale, alternateSiteURL);
		}

		return alternateFriendlyURLs;
	}

	protected static String getUrlTitle(
		FriendlyURLEntryUrlTitles friendlyURLEntryUrlTitles) {

		String urlTitle = friendlyURLEntryUrlTitles.getUrlTitle(
			StringPool.BLANK);

		if (!Validator.isBlank(urlTitle)) {
			return urlTitle;
		}

		Map<String, String> languageIdToUrlTitleMap =
			friendlyURLEntryUrlTitles.getLanguageIdToUrlTitleMap();

		Collection<String> urlTitles = languageIdToUrlTitleMap.values();

		Iterator<String> iterator = urlTitles.iterator();

		if (iterator.hasNext()) {
			return iterator.next();
		}

		return StringPool.BLANK;
	}

	protected static boolean hasPortletId(Layout layout, String portletId) {
		LayoutTypePortlet layoutTypePortlet =
			(LayoutTypePortlet)layout.getLayoutType();

		for (Portlet portlet : layoutTypePortlet.getAllNonembeddedPortlets()) {
			if (portletId.equals(portlet.getPortletId()) ||
				portletId.equals(portlet.getRootPortletId())) {

				return true;
			}
		}

		return false;
	}

}