/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.calendar.internal.search.spi.model.result.contributor;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.search.Document;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.Summary;
import com.liferay.portal.kernel.util.HtmlParser;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.search.spi.model.result.contributor.ModelSummaryContributor;

import java.util.Locale;

/**
 * @author Michael C. Han
 */
public class CalendarBookingModelSummaryContributor
	implements ModelSummaryContributor {

	public CalendarBookingModelSummaryContributor(HtmlParser htmlParser) {
		_htmlParser = htmlParser;
	}

	@Override
	public Summary getSummary(
		Document document, Locale locale, String snippet) {

		Locale defaultLocale = LocaleUtil.fromLanguageId(
			document.get("defaultLanguageId"));

		Locale snippetLocale = locale;

		if (!_hasSnippet(document, locale) &&
			(document.getField(Field.getLocalizedName(locale, Field.TITLE)) ==
				null)) {

			snippetLocale = defaultLocale;
		}

		String prefix = Field.SNIPPET + StringPool.UNDERLINE;

		String title = document.get(
			snippetLocale, prefix + Field.TITLE, Field.TITLE);

		if (Validator.isNull(title) && !snippetLocale.equals(defaultLocale)) {
			title = document.get(
				defaultLocale, prefix + Field.TITLE, Field.TITLE);
		}

		String description = document.get(
			snippetLocale, prefix + Field.DESCRIPTION, Field.DESCRIPTION);

		if (Validator.isNull(description) &&
			!snippetLocale.equals(defaultLocale)) {

			description = document.get(
				defaultLocale, prefix + Field.DESCRIPTION, Field.DESCRIPTION);
		}

		description = _htmlParser.extractText(description);

		Summary summary = new Summary(snippetLocale, title, description);

		summary.setMaxContentLength(200);

		return summary;
	}

	private boolean _hasSnippet(Document document, Locale locale) {
		String prefix = Field.SNIPPET + StringPool.UNDERLINE;

		for (String name :
				new String[] {
					Field.ASSET_CATEGORY_TITLES, Field.CONTENT,
					Field.DESCRIPTION, Field.TITLE
				}) {

			Field field = document.getField(
				prefix + Field.getLocalizedName(locale, name));

			if (field != null) {
				return true;
			}
		}

		return false;
	}

	private final HtmlParser _htmlParser;

}