/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.content.marketing.platform.web.internal.fragment.renderer;

import com.liferay.content.marketing.platform.web.internal.util.ActionUtil;
import com.liferay.content.marketing.platform.web.internal.util.ObjectEntryUtil;
import com.liferay.fragment.renderer.FragmentRenderer;
import com.liferay.fragment.renderer.FragmentRendererContext;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.service.ObjectDefinitionLocalService;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Carolina Barbosa
 */
@Component(service = FragmentRenderer.class)
public class ProjectBreadcrumbComponentSectionFragmentRenderer
	extends BaseComponentSectionFragmentRenderer {

	@Override
	public String getCollectionKey() {
		return "project-breadcrumb";
	}

	@Override
	protected String getComponentName(HttpServletRequest httpServletRequest) {
		return "Breadcrumb";
	}

	@Override
	protected String getLabelKey() {
		return "project-breadcrumb";
	}

	@Override
	protected String getModuleName() {
		return "site-cms-site-initializer";
	}

	@Override
	protected Map<String, Object> getProps(
			FragmentRendererContext fragmentRendererContext,
			HttpServletRequest httpServletRequest)
		throws Exception {

		ObjectEntry objectEntry =
			ObjectEntryUtil.getLayoutDisplayPageObjectEntry(httpServletRequest);

		if (objectEntry == null) {
			return null;
		}

		ObjectDefinition objectDefinition =
			_objectDefinitionLocalService.fetchObjectDefinition(
				objectEntry.getObjectDefinitionId());
		String title = MapUtil.getString(objectEntry.getValues(), "title");

		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		return HashMapBuilder.<String, Object>put(
			"actionItems",
			() -> {
				JSONArray jsonArray = _jsonFactory.createJSONArray();

				if (objectEntryService.hasModelResourcePermission(
						objectEntry, ActionKeys.UPDATE)) {

					jsonArray.put(
						getEditActionItemJSONObject(
							ActionUtil.getBaseEditProjectURL(
								objectDefinition, themeDisplay),
							httpServletRequest, objectEntry, themeDisplay));
				}

				String viewProjectURL = ActionUtil.getBaseViewProjectURL(
					objectDefinition, themeDisplay);

				addSubscribeActionItem(
					httpServletRequest, jsonArray, "watch-project",
					"stop-watching-project", objectDefinition, objectEntry,
					viewProjectURL + objectEntry.getObjectEntryId(),
					themeDisplay, title);

				if (objectEntryService.hasModelResourcePermission(
						objectEntry, ActionKeys.DELETE)) {

					jsonArray.put(
						getDeleteActionItemJSONObject(
							LanguageUtil.format(
								httpServletRequest,
								"delete-project-confirmation-body", title),
							httpServletRequest, objectDefinition, objectEntry,
							themeDisplay, title));
				}

				if (jsonArray.length() == 0) {
					return null;
				}

				return jsonArray;
			}
		).put(
			"breadcrumbItems",
			JSONUtil.putAll(
				JSONUtil.put(
					"active", false
				).put(
					"href", ActionUtil.getProjectsURL(themeDisplay)
				).put(
					"label", LanguageUtil.get(httpServletRequest, "projects")
				),
				JSONUtil.put(
					"active", true
				).put(
					"href", StringPool.BLANK
				).put(
					"label", title
				))
		).put(
			"hideSpace", true
		).put(
			"size", "lg"
		).build();
	}

	@Reference
	private JSONFactory _jsonFactory;

	@Reference
	private ObjectDefinitionLocalService _objectDefinitionLocalService;

}