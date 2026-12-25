/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.info.internal.item.filter;

import com.liferay.info.filter.InfoFilterProvider;
import com.liferay.info.filter.TagsInfoFilter;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.StringUtil;

import java.util.Map;

import org.osgi.service.component.annotations.Component;

/**
 * @author Pablo Molina
 */
@Component(service = InfoFilterProvider.class)
public class TagsInfoFilterProvider
	implements InfoFilterProvider<TagsInfoFilter> {

	@Override
	public TagsInfoFilter create(Map<String, String[]> values) {
		TagsInfoFilter tagsInfoFilter = new TagsInfoFilter();

		tagsInfoFilter.setTagNames(_getAssetTagNames(values));

		return tagsInfoFilter;
	}

	private String[][] _getAssetTagNames(Map<String, String[]> values) {
		return TransformUtil.transformToArray(
			values.entrySet(),
			entry -> {
				if (!StringUtil.startsWith(
						entry.getKey(),
						TagsInfoFilter.FILTER_TYPE_NAME +
							StringPool.UNDERLINE)) {

					return null;
				}

				return GetterUtil.getStringValues(entry.getValue());
			},
			String[].class);
	}

}