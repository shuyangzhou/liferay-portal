/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.content.page.editor.web.internal.editor.configuration;

import com.liferay.item.selector.ItemSelector;
import com.liferay.layout.content.page.editor.constants.ContentPageEditorPortletKeys;
import com.liferay.portal.kernel.editor.configuration.EditorConfigContributor;
import com.liferay.portal.kernel.feature.flag.FeatureFlagManagerUtil;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.portlet.RequestBackedPortletURLFactory;
import com.liferay.portal.kernel.theme.ThemeDisplay;

import jakarta.portlet.PortletURL;

import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Pavel Savinov
 */
@Component(
	property = {
		"editor.config.key=fragmentEntryLinkEditor",
		"jakarta.portlet.name=" + ContentPageEditorPortletKeys.CONTENT_PAGE_EDITOR_PORTLET
	},
	service = EditorConfigContributor.class
)
public class TextFragmentEntryLinkEditorConfigContributor
	extends BaseFragmentEntryLinkEditorConfigContributor {

	@Override
	public void populateConfigJSONObject(
		JSONObject jsonObject, Map<String, Object> inputEditorTaglibAttributes,
		ThemeDisplay themeDisplay,
		RequestBackedPortletURLFactory requestBackedPortletURLFactory) {

		super.populateConfigJSONObject(
			jsonObject, inputEditorTaglibAttributes, themeDisplay,
			requestBackedPortletURLFactory);

		if (!FeatureFlagManagerUtil.isEnabled(
				themeDisplay.getCompanyId(), "LPD-11235")) {

			jsonObject.put(
				"preset", "basic"
			).put(
				"removePlugins",
				new String[] {
					"Bold", "GeneralHtmlSupport", "Italic", "Image", "Link",
					"LinkItemSelector", "List", "Underline"
				}
			).put(
				"toolbar", new String[0]
			);
		}
		else {
			PortletURL imageSelectorURL = itemSelector.getItemSelectorURL(
				requestBackedPortletURLFactory, "_EDITOR_NAME_selectImage",
				getImageItemSelectorCriterion(), getURLItemSelectorCriterion());

			jsonObject.put(
				"allowedContent", ""
			).put(
				"disallowedContent", "br"
			).put(
				"documentBrowseLinkUrl",
				String.valueOf(
					itemSelector.getItemSelectorURL(
						requestBackedPortletURLFactory,
						"_EDITOR_NAME_selectItem",
						getFileItemSelectorCriterion(),
						getLayoutItemSelectorCriterion()))
			).put(
				"enterMode", 2
			).put(
				"extraPlugins", getExtraPluginsLists()
			).put(
				"filebrowserImageBrowseLinkUrl", imageSelectorURL.toString()
			).put(
				"filebrowserImageBrowseUrl", imageSelectorURL.toString()
			).put(
				"removePlugins", getRemovePluginsLists()
			).put(
				"skin", "moono-lisa"
			).put(
				"toolbars", jsonFactory.createJSONObject()
			);
		}
	}

	@Reference
	protected ItemSelector itemSelector;

	@Reference
	protected JSONFactory jsonFactory;

}