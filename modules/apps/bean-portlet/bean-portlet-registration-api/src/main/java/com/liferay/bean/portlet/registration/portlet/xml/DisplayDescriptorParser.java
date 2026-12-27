/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.bean.portlet.registration.portlet.xml;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.xml.Document;
import com.liferay.portal.kernel.xml.DocumentException;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.kernel.xml.UnsecureSAXReaderUtil;

import java.net.URL;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * @author Neil Griffin
 */
public class DisplayDescriptorParser {

	public static Map<String, Set<String>> parse(URL displayDescriptorURL)
		throws DocumentException {

		Map<String, Set<String>> displayCategoriesMap = new HashMap<>();

		Document document = UnsecureSAXReaderUtil.read(
			displayDescriptorURL, true);

		_collectDisplayCategories(
			displayCategoriesMap, document.getRootElement(), StringPool.BLANK);

		return displayCategoriesMap;
	}

	private static void _collectDisplayCategories(
		Map<String, Set<String>> displayCategoriesMap, Element element,
		String parentPath) {

		for (Element categoryElement : element.elements("category")) {
			String categoryPath =
				parentPath + categoryElement.attributeValue("name");

			for (Element portletElement : categoryElement.elements("portlet")) {
				Set<String> displayCategories =
					displayCategoriesMap.computeIfAbsent(
						portletElement.attributeValue("id"),
						portletId -> new LinkedHashSet<>());

				displayCategories.add(categoryPath);
			}

			_collectDisplayCategories(
				displayCategoriesMap, categoryElement,
				categoryPath + StringPool.DOUBLE_SLASH);
		}
	}

}