/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.cms.site.initializer.internal.object.label.key.provider;

import com.liferay.object.label.key.provider.ObjectDefinitionLabelKeyProvider;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.HashMapBuilder;

import java.util.Map;

import org.osgi.service.component.annotations.Component;

/**
 * @author Roberto Díaz
 */
@Component(service = ObjectDefinitionLabelKeyProvider.class)
public class CMSObjectDefinitionLabelKeyProvider
	implements ObjectDefinitionLabelKeyProvider {

	@Override
	public String getObjectDefinitionLabelKey(String externalReferenceCode) {
		return _labelKeys.getOrDefault(externalReferenceCode, StringPool.BLANK);
	}

	private static final Map<String, String> _labelKeys = HashMapBuilder.put(
		"L_BASIC_DOCUMENT", "basic-document"
	).put(
		"L_BASIC_WEB_CONTENT", "basic-web-content"
	).put(
		"L_BLOG", "blog"
	).put(
		"L_EXTERNAL_VIDEO", "external-video"
	).put(
		"L_KNOWLEDGE_BASE", "knowledge-base"
	).build();

}