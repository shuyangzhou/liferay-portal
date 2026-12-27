/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.search.spi.model.result.contributor;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.search.Document;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.Summary;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.search.spi.model.result.contributor.ModelSummaryContributor;

import java.util.Locale;

/**
 * @author Alessio Antonio Rendina
 */
public class CPSpecificationOptionModelSummaryContributor
	implements ModelSummaryContributor {

	@Override
	public Summary getSummary(
		Document document, Locale locale, String snippet) {

		Summary summary = new Summary(
			_getValue(document, Field.TITLE, locale),
			_getValue(document, Field.DESCRIPTION, locale));

		summary.setMaxContentLength(200);

		return summary;
	}

	private String _getValue(
		Document document, String fieldName, Locale locale) {

		String snippetFieldName =
			Field.SNIPPET + StringPool.UNDERLINE + fieldName;

		String value = document.get(locale, snippetFieldName, fieldName);

		if (Validator.isNull(value)) {
			return document.get(snippetFieldName, fieldName);
		}

		return value;
	}

}